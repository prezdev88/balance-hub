package cl.prezdev.balancehub.infrastructure.persistence.jpa.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "remote_income_tax_rates")
public class RemoteIncomeTaxRateJpaEntity {
    @Id @Column(name = "id", nullable = false, length = 64) private String id;
    @Column(name = "user_id", nullable = false, length = 64) private String userId;
    @Column(name = "effective_month", nullable = false) private LocalDate effectiveMonth;
    @Column(name = "rate_percent", nullable = false, precision = 5, scale = 2) private BigDecimal ratePercent;

    protected RemoteIncomeTaxRateJpaEntity() {}

    public RemoteIncomeTaxRateJpaEntity(String id, String userId, LocalDate effectiveMonth, BigDecimal ratePercent) {
        this.id = id; this.userId = userId; this.effectiveMonth = effectiveMonth; this.ratePercent = ratePercent;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public LocalDate getEffectiveMonth() { return effectiveMonth; }
    public BigDecimal getRatePercent() { return ratePercent; }
}
