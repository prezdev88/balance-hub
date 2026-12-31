package cl.prezdev.balancehub.application.usecases.pending.completion;

import cl.prezdev.balancehub.application.exception.PendingNotFoundException;
import cl.prezdev.balancehub.application.ports.in.SetPendingCompletionInputPort;
import cl.prezdev.balancehub.application.ports.out.PendingRepository;

public class SetPendingCompletionUseCase implements SetPendingCompletionInputPort {

    private final PendingRepository repository;

    public SetPendingCompletionUseCase(PendingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("pendingRepository cannot be null");
        }
        this.repository = repository;
    }

    @Override
    public void execute(SetPendingCompletionCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("command cannot be null");
        }

        var pending = repository.findById(command.id())
            .orElseThrow(() -> new PendingNotFoundException("Pending with id " + command.id() + " not found"));

        pending.setCompleted(command.completed());
        repository.save(pending);
    }
}
