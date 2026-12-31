package cl.prezdev.balancehub.application.usecases.pending.completion;

public record SetPendingCompletionCommand(String id, boolean completed) {}
