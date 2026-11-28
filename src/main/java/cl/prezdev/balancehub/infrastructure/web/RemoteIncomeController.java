package cl.prezdev.balancehub.infrastructure.web;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.prezdev.balancehub.application.ports.in.CreateRemoteIncomePaymentInputPort;
import cl.prezdev.balancehub.application.ports.in.GetRemoteIncomeOverviewInputPort;
import cl.prezdev.balancehub.application.ports.in.SetRemoteIncomeTaxRateInputPort;
import cl.prezdev.balancehub.application.usecases.remoteincome.create.CreateRemoteIncomePaymentCommand;
import cl.prezdev.balancehub.application.usecases.remoteincome.overview.GetRemoteIncomeOverviewCommand;
import cl.prezdev.balancehub.application.usecases.remoteincome.rate.SetRemoteIncomeTaxRateCommand;
import cl.prezdev.balancehub.domain.RemoteIncomePayment;
import cl.prezdev.balancehub.domain.RemoteIncomeTaxRate;
import cl.prezdev.balancehub.infrastructure.security.SecurityAccess;

@RestController
@RequestMapping("/api/remote-income")
@PreAuthorize("hasAuthority('ADMIN')")
public class RemoteIncomeController {
    private final GetRemoteIncomeOverviewInputPort overviewUseCase;
    private final CreateRemoteIncomePaymentInputPort createUseCase;
    private final SetRemoteIncomeTaxRateInputPort rateUseCase;

    public RemoteIncomeController(GetRemoteIncomeOverviewInputPort overviewUseCase,
        CreateRemoteIncomePaymentInputPort createUseCase, SetRemoteIncomeTaxRateInputPort rateUseCase) {
        this.overviewUseCase = overviewUseCase;
        this.createUseCase = createUseCase;
        this.rateUseCase = rateUseCase;
    }

    @GetMapping
    public OverviewResponse overview(Authentication authentication) {
        var result = overviewUseCase.execute(new GetRemoteIncomeOverviewCommand(
            SecurityAccess.requireUser(authentication).userId()));
        return new OverviewResponse(result.payments().stream().map(RemoteIncomeController::toResponse).toList(),
            result.taxRates().stream().map(RemoteIncomeController::toResponse).toList());
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> createPayment(Authentication authentication, @RequestBody CreatePaymentRequest request) {
        var payment = createUseCase.execute(new CreateRemoteIncomePaymentCommand(
            SecurityAccess.requireUser(authentication).userId(), request.receiptNumber(), request.paymentDate(),
            request.amountUsd(), request.exchangeRateClp(), request.amountClp()));
        return ResponseEntity.created(URI.create("/api/remote-income/payments/" + payment.getId()))
            .body(toResponse(payment));
    }

    @PutMapping("/tax-rates")
    public TaxRateResponse setTaxRate(Authentication authentication, @RequestBody TaxRateRequest request) {
        var rate = rateUseCase.execute(new SetRemoteIncomeTaxRateCommand(
            SecurityAccess.requireUser(authentication).userId(), request.effectiveMonth(), request.ratePercent()));
        return toResponse(rate);
    }

    private static PaymentResponse toResponse(RemoteIncomePayment payment) {
        return new PaymentResponse(payment.getId(), payment.getReceiptNumber(), payment.getPaymentDate(),
            payment.getAmountUsd(), payment.getExchangeRateClp(), payment.getAmountClp(), payment.getCreatedAt(),
            payment.getAppliedRatePercent(), payment.getTaxClp(), payment.getNetClp());
    }

    private static TaxRateResponse toResponse(RemoteIncomeTaxRate rate) {
        return new TaxRateResponse(rate.getEffectiveMonth(), rate.getRatePercent());
    }

    public record CreatePaymentRequest(String receiptNumber, LocalDate paymentDate, BigDecimal amountUsd,
        BigDecimal exchangeRateClp, BigDecimal amountClp) {}
    public record TaxRateRequest(LocalDate effectiveMonth, BigDecimal ratePercent) {}
    public record PaymentResponse(String id, String receiptNumber, LocalDate paymentDate, BigDecimal amountUsd,
        BigDecimal exchangeRateClp, BigDecimal amountClp, Instant createdAt, BigDecimal appliedRatePercent,
        BigDecimal taxClp, BigDecimal netClp) {}
    public record TaxRateResponse(LocalDate effectiveMonth, BigDecimal ratePercent) {}
    public record OverviewResponse(List<PaymentResponse> payments, List<TaxRateResponse> taxRates) {}
}
