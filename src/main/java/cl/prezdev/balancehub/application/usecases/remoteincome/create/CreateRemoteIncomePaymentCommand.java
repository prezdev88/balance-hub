package cl.prezdev.balancehub.application.usecases.remoteincome.create;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRemoteIncomePaymentCommand(String userId, String receiptNumber, LocalDate paymentDate,
    BigDecimal amountUsd, BigDecimal exchangeRateClp, BigDecimal amountClp) {}
