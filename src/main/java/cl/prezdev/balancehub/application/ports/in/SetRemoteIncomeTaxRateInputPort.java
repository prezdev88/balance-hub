package cl.prezdev.balancehub.application.ports.in;

import cl.prezdev.balancehub.application.usecases.remoteincome.rate.SetRemoteIncomeTaxRateCommand;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;

public interface SetRemoteIncomeTaxRateInputPort {
    RemoteIncomeTaxRate execute(SetRemoteIncomeTaxRateCommand command);
}
