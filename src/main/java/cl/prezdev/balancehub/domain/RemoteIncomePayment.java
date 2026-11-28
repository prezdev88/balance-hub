package cl.prezdev.balancehub.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import cl.prezdev.balancehub.domain.exception.InvalidRemoteIncomeException;

public class RemoteIncomePayment {
    private final String id;
    private final String userId;
    private final String receiptNumber;
    private final LocalDate paymentDate;
    private final BigDecimal amountUsd;
    private final BigDecimal exchangeRateClp;
    private final BigDecimal amountClp;
    private final Instant createdAt;
    private final BigDecimal appliedRatePercent;
    private final BigDecimal taxClp;

    public RemoteIncomePayment(String userId, String receiptNumber, LocalDate paymentDate,
        BigDecimal amountUsd, BigDecimal exchangeRateClp, BigDecimal amountClp, BigDecimal appliedRatePercent) {
        this(UUID.randomUUID().toString(), userId, receiptNumber, paymentDate, amountUsd,
            exchangeRateClp, amountClp, Instant.now(), appliedRatePercent,
            calculateTax(amountClp, appliedRatePercent));
    }

    public RemoteIncomePayment(String id, String userId, String receiptNumber, LocalDate paymentDate,
        BigDecimal amountUsd, BigDecimal exchangeRateClp, BigDecimal amountClp, Instant createdAt,
        BigDecimal appliedRatePercent, BigDecimal taxClp) {
        if (id == null || id.isBlank() || userId == null || userId.isBlank() || createdAt == null || paymentDate == null) {
            throw new InvalidRemoteIncomeException("ID, usuario y fechas son obligatorios.");
        }
        if (receiptNumber == null || receiptNumber.length() > 100 || !receiptNumber.matches("[0-9]+")) {
            throw new InvalidRemoteIncomeException("El número de boleta debe contener solo dígitos.");
        }
        requirePositive(amountUsd, 4, "Monto USD");
        requirePositive(exchangeRateClp, 4, "Precio del dólar");
        requirePositive(amountClp, 0, "Monto CLP");
        RemoteIncomeTaxRate.validateRate(appliedRatePercent);
        if (taxClp == null || taxClp.scale() > 0 || taxClp.compareTo(BigDecimal.ZERO) < 0 || taxClp.compareTo(amountClp) > 0) {
            throw new InvalidRemoteIncomeException("Impuesto CLP inválido.");
        }
        this.id = id;
        this.userId = userId;
        this.receiptNumber = receiptNumber;
        this.paymentDate = paymentDate;
        this.amountUsd = amountUsd;
        this.exchangeRateClp = exchangeRateClp;
        this.amountClp = amountClp;
        this.createdAt = createdAt;
        this.appliedRatePercent = appliedRatePercent;
        this.taxClp = taxClp;
    }

    private static BigDecimal calculateTax(BigDecimal amount, BigDecimal rate) {
        requirePositive(amount, 0, "Monto CLP");
        RemoteIncomeTaxRate.validateRate(rate);
        return amount.multiply(rate).divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP);
    }

    private static void requirePositive(BigDecimal value, int scale, String label) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0 || value.scale() > scale
            || value.precision() - value.scale() > 20 - scale) {
            throw new InvalidRemoteIncomeException(label + " debe ser positivo y tener hasta " + scale + " decimales.");
        }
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
    public BigDecimal getNetClp() { return amountClp.subtract(taxClp); }
}
