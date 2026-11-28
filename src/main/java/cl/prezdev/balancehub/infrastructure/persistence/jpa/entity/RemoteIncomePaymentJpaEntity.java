package cl.prezdev.balancehub.infrastructure.persistence.jpa.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "remote_income_payments")
public class RemoteIncomePaymentJpaEntity {
    @Id @Column(name = "id", nullable = false, length = 64) private String id;
    @Column(name = "user_id", nullable = false, length = 64) private String userId;
    @Column(name = "receipt_number", nullable = false, length = 100) private String receiptNumber;
    @Column(name = "payment_date", nullable = false) private LocalDate paymentDate;
    @Column(name = "amount_usd", nullable = false, precision = 20, scale = 4) private BigDecimal amountUsd;
    @Column(name = "exchange_rate_clp", nullable = false, precision = 20, scale = 4) private BigDecimal exchangeRateClp;
    @Column(name = "amount_clp", nullable = false, precision = 20, scale = 0) private BigDecimal amountClp;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "applied_rate_percent", nullable = false, precision = 5, scale = 2) private BigDecimal appliedRatePercent;
    @Column(name = "tax_clp", nullable = false, precision = 20, scale = 0) private BigDecimal taxClp;

    protected RemoteIncomePaymentJpaEntity() {}

    public RemoteIncomePaymentJpaEntity(String id, String userId, String receiptNumber, LocalDate paymentDate,
        BigDecimal amountUsd, BigDecimal exchangeRateClp, BigDecimal amountClp, Instant createdAt,
        BigDecimal appliedRatePercent, BigDecimal taxClp) {
        this.id = id; this.userId = userId; this.receiptNumber = receiptNumber; this.paymentDate = paymentDate;
        this.amountUsd = amountUsd; this.exchangeRateClp = exchangeRateClp; this.amountClp = amountClp;
        this.createdAt = createdAt; this.appliedRatePercent = appliedRatePercent; this.taxClp = taxClp;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getReceiptNumber() { return receiptNumber; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public BigDecimal getAmountUsd() { return amountUsd; }
    public BigDecimal getExchangeRateClp() { return exchangeRateClp; }
    public BigDecimal getAmountClp() { return amountClp; }
    public Instant getCreatedAt() { return createdAt; }
    public BigDecimal getAppliedRatePercent() { return appliedRatePercent; }
    public BigDecimal getTaxClp() { return taxClp; }
}
