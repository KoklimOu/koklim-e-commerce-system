package kh.gov.mptc.koklim.ecommerce.payment.domain.usecase;

import kh.gov.mptc.koklim.ecommerce.payment.domain.PaymentDomainService;
import kh.gov.mptc.koklim.ecommerce.payment.domain.dto.CreatePaymentCommand;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.CreditEntry;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.CreditHistory;
import kh.gov.mptc.koklim.ecommerce.payment.domain.entity.Payment;
import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentCancelledEvent;
import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentCompletedEvent;
import kh.gov.mptc.koklim.ecommerce.payment.domain.event.PaymentEvent;
import kh.gov.mptc.koklim.ecommerce.payment.domain.exception.PaymentDomainException;
import kh.gov.mptc.koklim.ecommerce.payment.domain.mapper.PaymentDomainMapper;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.input.message.PaymentRequestMessageListener;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.message.publisher.PaymentCancelledMessagePublisher;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.message.publisher.PaymentCompletedMessagePublisher;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.repository.CreditEntryRepository;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.repository.CreditHistoryRepository;
import kh.gov.mptc.koklim.ecommerce.payment.domain.ports.output.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentUseCase implements PaymentRequestMessageListener {

    private final PaymentDomainService paymentDomainService;
    private final PaymentDomainMapper paymentDomainMapper;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentCompletedMessagePublisher paymentCompletedMessagePublisher;
    private final PaymentCancelledMessagePublisher paymentCancelledMessagePublisher;

    @Override
    public void completePayment(CreatePaymentCommand createPaymentCommand) {
        log.info("Start completePayment use case with orderId: {}", createPaymentCommand.orderId());

        Payment payment = paymentDomainMapper.createPaymentCommandToPayment(createPaymentCommand);

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        creditHistories.forEach(creditHistory -> log.info("Credit {} history: {}",
                creditHistory.getTransactionType(),
                creditHistory.getAmount().getAmount()));

        List<String> failureMessages = new ArrayList<>();
        PaymentEvent paymentEvent = paymentDomainService.validateAndInitiatePayment(payment, creditEntry,
                creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        paymentCompletedMessagePublisher.publish((PaymentCompletedEvent) paymentEvent);
    }


    @Override
    public void cancelPayment(CreatePaymentCommand cancelPaymentCommand) {
        log.info("Start cancelPayment use case with orderId: {}", cancelPaymentCommand.orderId());

        Payment payment = paymentRepository.findByOrderId(cancelPaymentCommand.orderId())
                .orElseThrow(() -> new PaymentDomainException("Payment not found for orderId: " + cancelPaymentCommand.orderId()));

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        List<String> failureMessages = new ArrayList<>();

        PaymentEvent paymentEvent = paymentDomainService.validateAndCancelPayment(payment, creditEntry, creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        paymentCancelledMessagePublisher.publish((PaymentCancelledEvent) paymentEvent);
    }

}
