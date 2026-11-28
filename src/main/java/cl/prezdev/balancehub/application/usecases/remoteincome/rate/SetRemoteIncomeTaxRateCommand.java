package cl.prezdev.balancehub.application.usecases.remoteincome.rate;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SetRemoteIncomeTaxRateCommand(String userId, LocalDate effectiveMonth, BigDecimal ratePercent) {}
