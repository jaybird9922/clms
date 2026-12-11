/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.InventoryItem;
import edu.arizona.clms.model.InventoryTransaction;
import edu.arizona.clms.model.InventoryTxType;
import edu.arizona.clms.model.Machine;
import edu.arizona.clms.model.PurchaseOrder;
import edu.arizona.clms.model.TestType;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.InventoryItemRepository;
import edu.arizona.clms.repository.InventoryTransactionRepository;
import edu.arizona.clms.repository.PurchaseOrderRepository;
import edu.arizona.clms.repository.TestTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class InventoryService {

    private final InventoryItemRepository repo;
    private final InventoryTransactionRepository transactions;
    private final PurchaseOrderRepository purchaseOrders;
    private final TestTypeRepository testTypes;
    private final ActivityLogService log;

    public InventoryService(InventoryItemRepository repo, InventoryTransactionRepository transactions,
                            PurchaseOrderRepository purchaseOrders, TestTypeRepository testTypes,
                            ActivityLogService log) {
        this.repo = repo;
        this.transactions = transactions;
        this.purchaseOrders = purchaseOrders;
        this.testTypes = testTypes;
        this.log = log;
    }

    public List<InventoryItem> all() {
        return repo.findAllByOrderByNameAscExpirationDateAsc();
    }

    public InventoryItem get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Inventory item not found"));
    }

    /** SRS 6.4.2: items below 20% of full stock. */
    public List<InventoryItem> lowStock() {
        return all().stream().filter(InventoryItem::isLowStock).toList();
    }

    /** SRS 6.4.6: items expiring within 30 days. */
    public List<InventoryItem> expiringSoon() {
        return all().stream().filter(InventoryItem::isExpiringSoon).toList();
    }

    /** SRS 6.3.7: expired items must not be used. */
    public List<InventoryItem> expired() {
        return all().stream().filter(InventoryItem::isExpired).filter(i -> i.getQuantity() > 0).toList();
    }

    /** Machines whose tests use this item, for the low-stock notice (SRS 6.4.2). */
    public String machinesUsing(InventoryItem item) {
        Set<String> names = new LinkedHashSet<>();
        for (TestType t : testTypes.findByReagent_IdOrConsumable_Id(item.getId(), item.getId())) {
            Machine m = t.getMachine();
            if (m != null) names.add(m.getName());
        }
        if (names.isEmpty() && item.getMachine() != null && !item.getMachine().isBlank()) names.add(item.getMachine());
        return String.join(", ", names);
    }

    /** SRS 6.3.3: availability check before collecting a sample. */
    public List<InventoryItem> availability(String name) {
        if (name == null || name.isBlank()) return all();
        return repo.findByNameContainingIgnoreCaseOrderByExpirationDateAsc(name.trim());
    }

    @Transactional
    public InventoryItem add(InventoryItem item, UserAccount by) {
        item.setId(null);
        InventoryItem saved = repo.save(item);
        record(saved, InventoryTxType.ADDED, saved.getQuantity(), by, "New item");
        log.log(by, "INVENTORY_ADDED", describe(saved) + ", qty " + saved.getQuantity() + " " + saved.getUnit());
        return saved;
    }

    /** SRS 6.4.4: supply received from a distributor without a purchase order. */
    @Transactional
    public InventoryItem receive(Long id, int amount, UserAccount by) {
        if (amount <= 0) throw new IllegalArgumentException("Amount received must be greater than 0.");
        InventoryItem item = get(id);
        item.setQuantity(item.getQuantity() + amount);
        record(item, InventoryTxType.RECEIVED, amount, by, "Received");
        log.log(by, "INVENTORY_RECEIVED", describe(item) + " +" + amount + " -> " + item.getQuantity());
        return repo.save(item);
    }

    /** SRS 6.4.5: manager records usage. Blocks use of expired stock (6.3.7). */
    @Transactional
    public InventoryItem use(Long id, int amount, UserAccount by) {
        if (amount <= 0) throw new IllegalArgumentException("Amount used must be greater than 0.");
        InventoryItem item = get(id);
        if (item.isExpired()) {
            throw new IllegalStateException(item.getName() + " (lot " + item.getLotNumber()
                    + ") is expired and cannot be used.");
        }
        if (amount > item.getQuantity()) {
            throw new IllegalArgumentException("Only " + item.getQuantity() + " " + item.getUnit() + " in stock.");
        }
        item.setQuantity(item.getQuantity() - amount);
        record(item, InventoryTxType.USED, amount, by, "Recorded by manager");
        log.log(by, "INVENTORY_USED", describe(item) + " -" + amount + " -> " + item.getQuantity());
        return repo.save(item);
    }

    /** SRS 6.4.1: one test uses one reagent unit and its collection consumable. */
    @Transactional
    public void consumeForTest(TestType test, String sampleId, UserAccount collector) {
        for (InventoryItem item : new InventoryItem[]{test.getReagent(), test.getConsumable()}) {
            if (item == null) continue;
            InventoryItem fresh = get(item.getId());
            fresh.setQuantity(Math.max(0, fresh.getQuantity() - 1));
            repo.save(fresh);
            record(fresh, InventoryTxType.USED, 1, collector, "Sample " + sampleId);
            log.log(collector, "INVENTORY_USED", describe(fresh) + " -1 for sample " + sampleId + " -> " + fresh.getQuantity());
        }
    }

    /** SRS 6.4.7: remove stock (expired or other reason) and record it. The lot stays listed at its new quantity. */
    @Transactional
    public void remove(Long id, Integer amount, String reason, UserAccount by) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("A removal reason is required.");
        InventoryItem item = get(id);
        int qty = amount == null ? item.getQuantity() : amount;
        if (qty <= 0 || qty > item.getQuantity()) {
            throw new IllegalArgumentException("Enter a quantity between 1 and " + item.getQuantity() + ".");
        }
        item.setQuantity(item.getQuantity() - qty);
        repo.save(item);
        record(item, InventoryTxType.REMOVED, qty, by, reason.trim());
        log.log(by, "INVENTORY_REMOVED", describe(item) + ", qty " + qty + ", reason: " + reason.trim());
    }

    // ---------- purchase orders (SRS 6.4.3, 6.4.4) ----------

    public List<PurchaseOrder> purchaseOrders() {
        return purchaseOrders.findAllByOrderByOrderedAtDesc();
    }

    @Transactional
    public PurchaseOrder placeOrder(Long itemId, int quantity, UserAccount by) {
        if (quantity <= 0) throw new IllegalArgumentException("Order quantity must be greater than 0.");
        InventoryItem item = get(itemId);
        PurchaseOrder po = new PurchaseOrder();
        po.setItem(item);
        po.setQuantity(quantity);
        po.setUnitCost(item.getUnitCost());
        po.setOrderedBy(by);
        PurchaseOrder saved = purchaseOrders.save(po);
        log.log(by, "PURCHASE_ORDER_PLACED", saved.getPoCode() + " " + item.getName() + " x" + quantity);
        return saved;
    }

    @Transactional
    public PurchaseOrder receiveOrder(Long poId, String newLot, LocalDate newExpiry, UserAccount by) {
        PurchaseOrder po = purchaseOrders.findById(poId).orElseThrow(() -> new NotFoundException("Purchase order not found"));
        if (po.isReceived()) throw new IllegalStateException(po.getPoCode() + " was already received.");
        InventoryItem item = get(po.getItem().getId());
        boolean newLotArrived = newLot != null && !newLot.isBlank() && !Objects.equals(newLot.trim(), item.getLotNumber());
        if (item.isExpired() || newLotArrived) {
            // old stock is replaced by the new lot; any expired leftovers should already be removed
            if (item.getQuantity() > 0 && item.isExpired()) {
                record(item, InventoryTxType.REMOVED, item.getQuantity(), by, "Expired lot replaced by " + po.getPoCode());
            }
            item.setQuantity(item.isExpired() ? po.getQuantity() : item.getQuantity() + po.getQuantity());
        } else {
            item.setQuantity(item.getQuantity() + po.getQuantity());
        }
        if (newLotArrived) item.setLotNumber(newLot.trim());
        if (newExpiry != null) item.setExpirationDate(newExpiry);
        if (item.getQuantity() > item.getFullStockLevel()) item.setFullStockLevel(item.getQuantity());
        repo.save(item);
        po.setReceivedAt(LocalDateTime.now());
        po.setReceivedBy(by);
        record(item, InventoryTxType.RECEIVED, po.getQuantity(), by, po.getPoCode());
        log.log(by, "SUPPLY_RECEIVED", po.getPoCode() + " " + describe(item) + " +" + po.getQuantity() + " -> " + item.getQuantity());
        return purchaseOrders.save(po);
    }

    public List<InventoryTransaction> transactionsBetween(LocalDateTime from, LocalDateTime to) {
        return transactions.findByOccurredAtBetween(from, to);
    }

    private void record(InventoryItem item, InventoryTxType type, int qty, UserAccount by, String note) {
        transactions.save(new InventoryTransaction(item, type, qty, by == null ? "system" : by.getUsername(), note));
    }

    private static String describe(InventoryItem i) {
        return i.getName() + " (lot " + i.getLotNumber() + ")";
    }
}
