/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.InventoryItem;
import edu.arizona.clms.model.InventoryTransaction;
import edu.arizona.clms.model.Machine;
import edu.arizona.clms.model.OrderStatus;
import edu.arizona.clms.model.PurchaseOrder;
import edu.arizona.clms.model.Sale;
import edu.arizona.clms.model.TestOrder;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.MachineRepository;
import edu.arizona.clms.repository.PurchaseOrderRepository;
import edu.arizona.clms.repository.SaleRepository;
import edu.arizona.clms.repository.TestOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** SRS 6.5.2 - 6.5.4. Every report covers a chosen period (from and to, inclusive). */
@Service
public class ReportService {

    public record Financial(BigDecimal revenue, int transactions, BigDecimal averageSale,
                            Map<String, BigDecimal> byMethod, Map<String, Long> testsSold,
                            BigDecimal supplyOrders, List<Sale> sales) {
    }

    public record InventoryRow(InventoryItem item, int added, int received, int used, int removed) {
    }

    public record MachineRow(Machine machine, int testsRun, String averageTurnaround) {
    }

    public record Operational(String averageTurnaround, int resultsReceived, long validated,
                              long inProgress, List<MachineRow> machines) {
    }

    private final SaleRepository sales;
    private final PurchaseOrderRepository purchaseOrders;
    private final TestOrderRepository orders;
    private final MachineRepository machines;
    private final InventoryService inventory;
    private final ActivityLogService log;

    public ReportService(SaleRepository sales, PurchaseOrderRepository purchaseOrders, TestOrderRepository orders,
                         MachineRepository machines, InventoryService inventory, ActivityLogService log) {
        this.sales = sales;
        this.purchaseOrders = purchaseOrders;
        this.orders = orders;
        this.machines = machines;
        this.inventory = inventory;
        this.log = log;
    }

    private static LocalDateTime start(LocalDate d) { return d.atStartOfDay(); }

    private static LocalDateTime end(LocalDate d) { return d.plusDays(1).atStartOfDay().minusNanos(1); }

    public Financial financial(LocalDate from, LocalDate to, UserAccount by) {
        List<Sale> list = sales.findByCreatedAtBetweenOrderByCreatedAtAsc(start(from), end(to));
        BigDecimal revenue = list.stream().map(Sale::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> byMethod = new LinkedHashMap<>();
        Map<String, Long> testsSold = new LinkedHashMap<>();
        for (Sale s : list) {
            byMethod.merge(s.getMethod().getDisplayName(), s.getTotal(), BigDecimal::add);
            for (TestOrder o : orders.findBySale_Id(s.getId())) {
                testsSold.merge(o.getTestType().getName(), 1L, Long::sum);
            }
        }
        BigDecimal supply = purchaseOrders.findByOrderedAtBetween(start(from), end(to)).stream()
                .map(PurchaseOrder::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = list.isEmpty() ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);
        log.log(by, "REPORT_GENERATED", "Financial " + from + " to " + to);
        return new Financial(revenue, list.size(), avg, byMethod, testsSold, supply, list);
    }

    public List<InventoryRow> inventory(LocalDate from, LocalDate to, UserAccount by) {
        List<InventoryTransaction> tx = inventory.transactionsBetween(start(from), end(to));
        List<InventoryRow> rows = new ArrayList<>();
        for (InventoryItem item : inventory.all()) {
            int[] sums = new int[4];
            for (InventoryTransaction t : tx) {
                if (!t.getItem().getId().equals(item.getId())) continue;
                sums[t.getType().ordinal()] += t.getQuantity();
            }
            rows.add(new InventoryRow(item, sums[0], sums[1], sums[2], sums[3]));
        }
        log.log(by, "REPORT_GENERATED", "Inventory " + from + " to " + to);
        return rows;
    }

    public Operational operational(LocalDate from, LocalDate to, UserAccount by) {
        List<TestOrder> done = orders.findByResultsReceivedAtBetween(start(from), end(to)).stream()
                .filter(o -> o.getCollectedAt() != null).toList();
        List<MachineRow> rows = new ArrayList<>();
        for (Machine m : machines.findAllByOrderByNameAsc()) {
            List<TestOrder> mine = done.stream().filter(o -> o.getMachine() != null && o.getMachine().getId().equals(m.getId())).toList();
            rows.add(new MachineRow(m, mine.size(), hours(mine)));
        }
        log.log(by, "REPORT_GENERATED", "Operational " + from + " to " + to);
        return new Operational(hours(done), done.size(), orders.countByStatus(OrderStatus.VALIDATED),
                orders.countByStatus(OrderStatus.COLLECTED), rows);
    }

    /** Average collection-to-result time, e.g. "4.2 h". */
    private static String hours(List<TestOrder> list) {
        OptionalDouble avg = list.stream()
                .mapToDouble(o -> Duration.between(o.getCollectedAt(), o.getResultsReceivedAt()).toMinutes() / 60.0)
                .average();
        return avg.isPresent() ? String.format("%.1f h", avg.getAsDouble()) : "-";
    }

    public List<Machine> machines() {
        return machines.findAllByOrderByNameAsc();
    }

    @Transactional
    public void logMaintenance(Long machineId, UserAccount by) {
        Machine m = machines.findById(machineId).orElseThrow(() -> new NotFoundException("Machine not found"));
        m.setLastMaintenance(LocalDate.now());
        machines.save(m);
        log.log(by, "MACHINE_MAINTENANCE", m.getCode() + " " + m.getName());
    }
}
