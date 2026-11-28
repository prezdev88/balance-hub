package cl.prezdev.balancehub.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import cl.prezdev.balancehub.domain.exception.InvalidRemoteIncomeException;

public class RemoteIncomeTaxRate {
    private final String id;
    private final String userId;
    private final LocalDate effectiveMonth;
    private final BigDecimal ratePercent;

    public RemoteIncomeTaxRate(String userId, LocalDate effectiveMonth, BigDecimal ratePercent) {
        this(UUID.randomUUID().toString(), userId, effectiveMonth, ratePercent);
    }

    public RemoteIncomeTaxRate(String id, String userId, LocalDate effectiveMonth, BigDecimal ratePercent) {
        if (id == null || id.isBlank() || userId == null || userId.isBlank() || effectiveMonth == null
            || effectiveMonth.getDayOfMonth() != 1) {
            throw new InvalidRemoteIncomeException("Usuario y primer día del mes son obligatorios.");
        }
        validateRate(ratePercent);
        this.id = id;
        this.userId = userId;
        this.effectiveMonth = effectiveMonth;
        this.ratePercent = ratePercent;
    }

    public static void validateRate(BigDecimal rate) {
        if (rate == null || rate.scale() > 2 || rate.compareTo(BigDecimal.ZERO) < 0
            || rate.compareTo(new BigDecimal("100")) > 0) {
            throw new InvalidRemoteIncomeException("La tasa debe estar entre 0 y 100, con hasta dos decimales.");
        }
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public LocalDate getEffectiveMonth() { return effectiveMonth; }
    public BigDecimal getRatePercent() { return ratePercent; }
}
