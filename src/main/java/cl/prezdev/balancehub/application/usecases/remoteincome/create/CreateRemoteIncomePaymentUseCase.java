package cl.prezdev.balancehub.application.usecases.remoteincome.create;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

import cl.prezdev.balancehub.application.ports.in.CreateRemoteIncomePaymentInputPort;
import cl.prezdev.balancehub.application.ports.out.RemoteIncomeRepository;
import cl.prezdev.balancehub.domain.RemoteIncomePayment;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;

public class CreateRemoteIncomePaymentUseCase implements CreateRemoteIncomePaymentInputPort {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Santiago");
    private final RemoteIncomeRepository repository;

    public CreateRemoteIncomePaymentUseCase(RemoteIncomeRepository repository) {
        if (repository == null) throw new IllegalArgumentException("repository cannot be null");
        this.repository = repository;
    }

    @Override
    public RemoteIncomePayment execute(CreateRemoteIncomePaymentCommand command) {
        if (command == null) throw new IllegalArgumentException("command cannot be null");
        LocalDate date = command.paymentDate() == null ? LocalDate.now(BUSINESS_ZONE) : command.paymentDate();
        LocalDate currentMonth = LocalDate.now(BUSINESS_ZONE).withDayOfMonth(1);
        BigDecimal rate = repository.findLatestRate(command.userId(), currentMonth)
            .map(RemoteIncomeTaxRate::getRatePercent).orElse(new BigDecimal("15.25"));
        RemoteIncomePayment payment = new RemoteIncomePayment(command.userId(), command.receiptNumber(), date,
            command.amountUsd(), command.exchangeRateClp(), command.amountClp(), rate);
        repository.savePayment(payment);
        return payment;
    }
}
