package cl.prezdev.balancehub.application.usecases.remoteincome.overview;

import java.util.List;
import cl.prezdev.balancehub.domain.RemoteIncomePayment;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;

public record GetRemoteIncomeOverviewResult(List<RemoteIncomePayment> payments, List<RemoteIncomeTaxRate> taxRates) {}
