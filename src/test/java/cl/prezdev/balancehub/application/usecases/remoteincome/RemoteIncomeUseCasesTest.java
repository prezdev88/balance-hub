package cl.prezdev.balancehub.application.usecases.remoteincome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import cl.prezdev.balancehub.application.ports.out.RemoteIncomeRepository;
import cl.prezdev.balancehub.application.usecases.remoteincome.create.CreateRemoteIncomePaymentCommand;
import cl.prezdev.balancehub.application.usecases.remoteincome.create.CreateRemoteIncomePaymentUseCase;
import cl.prezdev.balancehub.application.usecases.remoteincome.overview.GetRemoteIncomeOverviewCommand;
import cl.prezdev.balancehub.application.usecases.remoteincome.overview.GetRemoteIncomeOverviewUseCase;
import cl.prezdev.balancehub.application.usecases.remoteincome.rate.SetRemoteIncomeTaxRateCommand;
import cl.prezdev.balancehub.application.usecases.remoteincome.rate.SetRemoteIncomeTaxRateUseCase;
import cl.prezdev.balancehub.domain.RemoteIncomePayment;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;
import cl.prezdev.balancehub.domain.exception.InvalidRemoteIncomeException;

class RemoteIncomeUseCasesTest {
    private final InMemoryRepository repository = new InMemoryRepository();
    private final CreateRemoteIncomePaymentUseCase create = new CreateRemoteIncomePaymentUseCase(repository);
    private final SetRemoteIncomeTaxRateUseCase setRate = new SetRemoteIncomeTaxRateUseCase(repository);
    private final GetRemoteIncomeOverviewUseCase overview = new GetRemoteIncomeOverviewUseCase(repository);

    @Test
    void changingRateOnlyAffectsLaterPayments() {
        var first = create.execute(paymentCommand("user-1", "001", new BigDecimal("1000")));
        var month = LocalDate.now(ZoneId.of("America/Santiago")).withDayOfMonth(1);
        setRate.execute(new SetRemoteIncomeTaxRateCommand("user-1", month, new BigDecimal("20.00")));
        var second = create.execute(paymentCommand("user-1", "002", new BigDecimal("1000")));

        assertEquals(new BigDecimal("15.25"), first.getAppliedRatePercent());
        assertEquals(new BigDecimal("153"), first.getTaxClp());
        assertEquals(new BigDecimal("20.00"), second.getAppliedRatePercent());
        assertEquals(new BigDecimal("200"), second.getTaxClp());
        assertEquals(new BigDecimal("153"), overview.execute(new GetRemoteIncomeOverviewCommand("user-1"))
            .payments().get(0).getTaxClp());
    }

    @Test
    void usersSeeOnlyTheirOwnPaymentsAndRates() {
        create.execute(paymentCommand("user-1", "001", BigDecimal.TEN));
        create.execute(paymentCommand("user-2", "002", BigDecimal.TEN));
        var result = overview.execute(new GetRemoteIncomeOverviewCommand("user-1"));
        assertEquals(1, result.payments().size());
        assertEquals("001", result.payments().get(0).getReceiptNumber());
    }

    @Test
    void rejectsNonNumericReceiptBeforeSaving() {
        assertThrows(InvalidRemoteIncomeException.class, () -> create.execute(
            paymentCommand("user-1", "12A", BigDecimal.TEN)));
        assertEquals(0, repository.payments.size());
    }

    @Test
    void preservesManualClpAmountAndLeadingZerosForRetroactivePayment() {
        var month = LocalDate.now(ZoneId.of("America/Santiago")).withDayOfMonth(1);
        setRate.execute(new SetRemoteIncomeTaxRateCommand("user-1", month, new BigDecimal("20.00")));
        var payment = create.execute(new CreateRemoteIncomePaymentCommand("user-1", "0007",
            month.minusMonths(2), new BigDecimal("5.00"), new BigDecimal("900.00"), new BigDecimal("4700")));

        assertEquals("0007", payment.getReceiptNumber());
        assertEquals(new BigDecimal("4700"), payment.getAmountClp());
        assertEquals(new BigDecimal("20.00"), payment.getAppliedRatePercent());
        assertEquals(new BigDecimal("940"), payment.getTaxClp());
    }

    private static CreateRemoteIncomePaymentCommand paymentCommand(String userId, String receipt, BigDecimal clp) {
        return new CreateRemoteIncomePaymentCommand(userId, receipt, LocalDate.now(),
            BigDecimal.ONE, BigDecimal.ONE, clp);
    }

    private static class InMemoryRepository implements RemoteIncomeRepository {
        final List<RemoteIncomePayment> payments = new ArrayList<>();
        final List<RemoteIncomeTaxRate> rates = new ArrayList<>();

        @Override public void savePayment(RemoteIncomePayment payment) { payments.add(payment); }
        @Override public List<RemoteIncomePayment> findPaymentsByUserId(String userId) {
            return payments.stream().filter(payment -> payment.getUserId().equals(userId)).toList();
        }
        @Override public List<RemoteIncomeTaxRate> findRatesByUserId(String userId) {
            return rates.stream().filter(rate -> rate.getUserId().equals(userId)).toList();
        }
        @Override public Optional<RemoteIncomeTaxRate> findLatestRate(String userId, LocalDate month) {
            return rates.stream().filter(rate -> rate.getUserId().equals(userId) &&
                !rate.getEffectiveMonth().isAfter(month)).reduce((first, second) -> second);
        }
        @Override public RemoteIncomeTaxRate saveRate(RemoteIncomeTaxRate rate) {
            rates.removeIf(existing -> existing.getUserId().equals(rate.getUserId()) &&
                existing.getEffectiveMonth().equals(rate.getEffectiveMonth()));
            rates.add(rate);
            return rate;
        }
    }
}
