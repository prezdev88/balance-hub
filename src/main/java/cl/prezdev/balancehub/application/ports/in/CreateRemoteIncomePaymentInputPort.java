package cl.prezdev.balancehub.application.ports.in;

import cl.prezdev.balancehub.application.usecases.remoteincome.create.CreateRemoteIncomePaymentCommand;
import cl.prezdev.balancehub.domain.RemoteIncomePayment;

public interface CreateRemoteIncomePaymentInputPort {
    RemoteIncomePayment execute(CreateRemoteIncomePaymentCommand command);
}
