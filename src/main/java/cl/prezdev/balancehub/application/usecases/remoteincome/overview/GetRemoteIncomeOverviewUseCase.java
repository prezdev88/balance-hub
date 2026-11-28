package cl.prezdev.balancehub.application.usecases.remoteincome.overview;

import cl.prezdev.balancehub.application.ports.in.GetRemoteIncomeOverviewInputPort;
import cl.prezdev.balancehub.application.ports.out.RemoteIncomeRepository;

public class GetRemoteIncomeOverviewUseCase implements GetRemoteIncomeOverviewInputPort {
    private final RemoteIncomeRepository repository;

    public GetRemoteIncomeOverviewUseCase(RemoteIncomeRepository repository) {
        if (repository == null) throw new IllegalArgumentException("repository cannot be null");
        this.repository = repository;
    }

    @Override
    public GetRemoteIncomeOverviewResult execute(GetRemoteIncomeOverviewCommand command) {
        if (command == null || command.userId() == null || command.userId().isBlank()) {
            throw new IllegalArgumentException("userId cannot be blank");
        }
        return new GetRemoteIncomeOverviewResult(repository.findPaymentsByUserId(command.userId()),
            repository.findRatesByUserId(command.userId()));
    }
}
