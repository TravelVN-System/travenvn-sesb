package com.travelvn.tourbookingsytem.event.listener;

import com.travelvn.tourbookingsytem.event.dto.MailEvent;
import com.travelvn.tourbookingsytem.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaMailEventHandler {
    private final KafkaTemplate<String, MailEvent> kafkaTemplate;
    private final InvoiceService invoiceService;

    @Async("kafkaExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
//    @EventListener
    public void handleOrderCreatedEvent(MailEvent event) {
        log.info(Thread.currentThread().getName() + " - Sending to Kafka: " + event.getBookingId());
        event.setFileBytes(invoiceService.getInvoiceToMail(event.getBookingId()));
        kafkaTemplate.send("mail-topic", event);
    }
}
