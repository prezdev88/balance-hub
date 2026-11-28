package cl.prezdev.balancehub.application.usecases.remoteincome.rate;

import java.time.LocalDate;
import java.time.ZoneId;

import cl.prezdev.balancehub.application.ports.in.SetRemoteIncomeTaxRateInputPort;
import cl.prezdev.balancehub.application.ports.out.RemoteIncomeRepository;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;

public class SetRemoteIncomeTaxRateUseCase implements SetRemoteIncomeTaxRateInputPort {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Santiago");
    private final RemoteIncomeRepository repository;

    public SetRemoteIncomeTaxRateUseCase(RemoteIncomeRepository repository) {
        if (repository == null) throw new IllegalArgumentException("repository cannot be null");
        this.repository = repository;
    }

    @Override
    public RemoteIncomeTaxRate execute(SetRemoteIncomeTaxRateCommand command) {
        if (command == null || command.effectiveMonth() == null ||
            !command.effectiveMonth().equals(LocalDate.now(BUSINESS_ZONE).withDayOfMonth(1))) {
            throw new IllegalArgumentException("La tasa solo puede cambiarse para el mes actual.");
        }
        RemoteIncomeTaxRate rate = new RemoteIncomeTaxRate(command.userId(), command.effectiveMonth(), command.ratePercent());
        return repository.saveRate(rate);
    }
}
