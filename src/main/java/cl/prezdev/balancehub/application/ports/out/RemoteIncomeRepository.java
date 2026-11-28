package cl.prezdev.balancehub.application.ports.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import cl.prezdev.balancehub.domain.RemoteIncomePayment;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;

public interface RemoteIncomeRepository {
    void savePayment(RemoteIncomePayment payment);
    List<RemoteIncomePayment> findPaymentsByUserId(String userId);
    List<RemoteIncomeTaxRate> findRatesByUserId(String userId);
    Optional<RemoteIncomeTaxRate> findLatestRate(String userId, LocalDate month);
    RemoteIncomeTaxRate saveRate(RemoteIncomeTaxRate rate);
}
