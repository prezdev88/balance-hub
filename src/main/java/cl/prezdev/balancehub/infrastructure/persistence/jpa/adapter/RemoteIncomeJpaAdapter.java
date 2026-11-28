package cl.prezdev.balancehub.infrastructure.persistence.jpa.adapter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import cl.prezdev.balancehub.application.ports.out.RemoteIncomeRepository;
import cl.prezdev.balancehub.domain.RemoteIncomePayment;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;
import cl.prezdev.balancehub.infrastructure.persistence.jpa.entity.RemoteIncomePaymentJpaEntity;
import cl.prezdev.balancehub.infrastructure.persistence.jpa.entity.RemoteIncomeTaxRateJpaEntity;
import cl.prezdev.balancehub.infrastructure.persistence.jpa.repository.RemoteIncomePaymentJpaRepository;
import cl.prezdev.balancehub.infrastructure.persistence.jpa.repository.RemoteIncomeTaxRateJpaRepository;

@Repository
public class RemoteIncomeJpaAdapter implements RemoteIncomeRepository {
    private final RemoteIncomePaymentJpaRepository payments;
    private final RemoteIncomeTaxRateJpaRepository rates;

    public RemoteIncomeJpaAdapter(RemoteIncomePaymentJpaRepository payments, RemoteIncomeTaxRateJpaRepository rates) {
        this.payments = payments;
        this.rates = rates;
    }

    @Override
    public void savePayment(RemoteIncomePayment payment) {
        payments.save(new RemoteIncomePaymentJpaEntity(payment.getId(), payment.getUserId(), payment.getReceiptNumber(),
            payment.getPaymentDate(), payment.getAmountUsd(), payment.getExchangeRateClp(), payment.getAmountClp(),
            payment.getCreatedAt(), payment.getAppliedRatePercent(), payment.getTaxClp()));
    }

    @Override
    public List<RemoteIncomePayment> findPaymentsByUserId(String userId) {
        return payments.findByUserIdOrderByPaymentDateDescCreatedAtDescIdDesc(userId).stream()
            .map(entity -> new RemoteIncomePayment(entity.getId(), entity.getUserId(), entity.getReceiptNumber(),
                entity.getPaymentDate(), entity.getAmountUsd(), entity.getExchangeRateClp(), entity.getAmountClp(),
                entity.getCreatedAt(), entity.getAppliedRatePercent(), entity.getTaxClp()))
            .toList();
    }

    @Override
    public List<RemoteIncomeTaxRate> findRatesByUserId(String userId) {
        return rates.findByUserIdOrderByEffectiveMonthAsc(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<RemoteIncomeTaxRate> findLatestRate(String userId, LocalDate month) {
        return rates.findFirstByUserIdAndEffectiveMonthLessThanEqualOrderByEffectiveMonthDesc(userId, month)
            .map(this::toDomain);
    }

    @Override
    public RemoteIncomeTaxRate saveRate(RemoteIncomeTaxRate rate) {
        String id = rates.findByUserIdAndEffectiveMonth(rate.getUserId(), rate.getEffectiveMonth())
            .map(RemoteIncomeTaxRateJpaEntity::getId).orElse(rate.getId());
        var saved = rates.save(new RemoteIncomeTaxRateJpaEntity(id, rate.getUserId(),
            rate.getEffectiveMonth(), rate.getRatePercent()));
        return toDomain(saved);
    }

    private RemoteIncomeTaxRate toDomain(RemoteIncomeTaxRateJpaEntity entity) {
        return new RemoteIncomeTaxRate(entity.getId(), entity.getUserId(), entity.getEffectiveMonth(), entity.getRatePercent());
    }
}
