package edu.arizona.clms.service;

import edu.arizona.clms.model.InventoryItem;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.InventoryItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryItemRepository repo;
    private final ActivityLogService log;

    public InventoryService(InventoryItemRepository repo, ActivityLogService log) {
        this.repo = repo;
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
        return all().stream().filter(InventoryItem::isExpired).toList();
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
        log.log(by, "INVENTORY_ADDED", describe(saved) + ", qty " + saved.getQuantity() + " " + saved.getUnit());
        return saved;
    }

    /** SRS 6.4.4: new supply received from a distributor. */
    @Transactional
    public InventoryItem receive(Long id, int amount, UserAccount by) {
        if (amount <= 0) throw new IllegalArgumentException("Amount received must be greater than 0.");
        InventoryItem item = get(id);
        item.setQuantity(item.getQuantity() + amount);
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
        log.log(by, "INVENTORY_USED", describe(item) + " -" + amount + " -> " + item.getQuantity());
        return repo.save(item);
    }

    /** SRS 6.4.7: remove inventory and record the removal. */
    @Transactional
    public void remove(Long id, String reason, UserAccount by) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("A removal reason is required.");
        InventoryItem item = get(id);
        repo.delete(item);
        log.log(by, "INVENTORY_REMOVED", describe(item) + ", qty " + item.getQuantity() + ", reason: " + reason.trim());
    }

    private static String describe(InventoryItem i) {
        return i.getName() + " (lot " + i.getLotNumber() + ")";
    }
}
