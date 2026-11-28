package cl.prezdev.balancehub.application.ports.in;

import cl.prezdev.balancehub.application.usecases.remoteincome.overview.GetRemoteIncomeOverviewCommand;
import cl.prezdev.balancehub.application.usecases.remoteincome.overview.GetRemoteIncomeOverviewResult;

public interface GetRemoteIncomeOverviewInputPort {
    GetRemoteIncomeOverviewResult execute(GetRemoteIncomeOverviewCommand command);
}
