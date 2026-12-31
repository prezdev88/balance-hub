package cl.prezdev.balancehub.application.ports.in;

import cl.prezdev.balancehub.application.usecases.pending.completion.SetPendingCompletionCommand;

public interface SetPendingCompletionInputPort {
    void execute(SetPendingCompletionCommand command);
}
