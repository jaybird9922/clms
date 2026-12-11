/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.OrderStatus;
import edu.arizona.clms.model.PaymentMethod;
import edu.arizona.clms.model.Sale;
import edu.arizona.clms.model.TestOrder;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.SaleRepository;
import edu.arizona.clms.repository.TestOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Point of sale (SRS 6.6.1 - 6.6.4). */
@Service
public class SaleService {

    private final SaleRepository repo;
    private final TestOrderRepository orders;
    private final ActivityLogService log;

    public SaleService(SaleRepository repo, TestOrderRepository orders, ActivityLogService log) {
        this.repo = repo;
        this.orders = orders;
        this.log = log;
    }

    /** Tests that have a sample taken and are not paid yet. */
    public List<TestOrder> unpaid() {
        return orders.findBySaleIsNullAndStatusNotOrderByReportDateAsc(OrderStatus.PENDING).stream()
                .filter(o -> !o.getPatient().isRemoved()).toList();
    }

    public Sale get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Receipt not found"));
    }

    public List<TestOrder> itemsOf(Sale sale) {
        return orders.findBySale_Id(sale.getId());
    }

    @Transactional
    public Sale charge(List<Long> orderIds, PaymentMethod method, BigDecimal tendered,
                       String signatureImage, boolean signedOnPaper, UserAccount cashier) {
        if (orderIds == null || orderIds.isEmpty()) throw new IllegalArgumentException("Select at least one test to charge.");
        if (method == null) throw new IllegalArgumentException("Choose a payment method.");
        List<TestOrder> items = orders.findAllById(orderIds);
        if (items.size() != orderIds.size()) throw new IllegalArgumentException("One of the selected tests no longer exists.");
        for (TestOrder o : items) {
            if (o.isPaid()) throw new IllegalArgumentException(o.getReportCode() + " is already paid.");
            if (o.getStatus() == OrderStatus.PENDING) throw new IllegalArgumentException(o.getReportCode() + " has no sample taken yet.");
        }
        if (items.stream().map(o -> o.getPatient().getId()).distinct().count() > 1) {
            throw new IllegalArgumentException("Charge one patient at a time so each receipt covers one customer's purchase.");
        }
        boolean drew = signatureImage != null && signatureImage.startsWith("data:image/png;base64,") && signatureImage.length() > 200;
        if (!drew && !signedOnPaper) {
            throw new IllegalArgumentException("Get the customer's signature before charging.");
        }
        BigDecimal total = items.stream().map(o -> o.getTestType().getPrice()).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (method == PaymentMethod.CASH && (tendered == null || tendered.compareTo(total) < 0)) {
            throw new IllegalArgumentException("Cash received must be at least $" + total.setScale(2) + ".");
        }
        Sale s = new Sale();
        s.setCashier(cashier);
        s.setPatient(items.get(0).getPatient());
        s.setTotal(total);
        s.setMethod(method);
        s.setAmountTendered(method == PaymentMethod.CASH ? tendered : total);
        s.setSignatureImage(drew ? signatureImage : null);
        s.setSignedOnPaper(!drew);
        Sale saved = repo.save(s);
        for (TestOrder o : items) {
            o.setSale(saved);
            orders.save(o);
        }
        log.log(cashier, "PURCHASE", saved.getReceiptCode() + " $" + total.setScale(2) + " " + method.getDisplayName()
                + " for " + s.getPatient().getFullName() + " ("
                + String.join(", ", items.stream().map(TestOrder::getReportCode).toList()) + ")");
        return saved;
    }
}
