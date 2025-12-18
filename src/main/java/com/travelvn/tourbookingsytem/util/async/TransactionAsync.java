package com.travelvn.tourbookingsytem.util.async;

import com.travelvn.tourbookingsytem.enums.BookingStatus;
import com.travelvn.tourbookingsytem.event.dto.TransactionRequest;
import com.travelvn.tourbookingsytem.mapper.TransactionMapper;
import com.travelvn.tourbookingsytem.model.Booking;
import com.travelvn.tourbookingsytem.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionAsync {
    private final KafkaTemplate<String, TransactionRequest> kafkaTemplate;
    private final KafkaTemplate<String, List<TransactionRequest>> kafkaTemplate2;
    private final TransactionMapper transactionMapper;
    private final BookingRepository bookingRepository;

    public void asyncTransactionData() {
//        transaction-successful
        bookingRepository.findAllByOrderByBookingIdAsc().stream().forEach(transaction -> {
            if (isSuccessfulTransaction(transaction)) {
                TransactionRequest transactionRequest = transactionMapper.toTransactionRequest(transaction);
                transactionRequest.setLogStatus(false);
                kafkaTemplate.send("transaction-successful", transactionRequest);
            }

            if(isCancelTransaction(transaction)){
                TransactionRequest transactionRequest = transactionMapper.toTransactionRequest(transaction);
                transactionRequest.setLogStatus(false);
                kafkaTemplate2.send("transaction-cancel", List.of(transactionRequest));
            }
        });
    }

    private boolean isSuccessfulTransaction(Booking booking) {
        String status = booking.getStatus();
        return BookingStatus.W.name().equalsIgnoreCase(status)
                || BookingStatus.P.name().equalsIgnoreCase(status)
                || BookingStatus.O.name().equalsIgnoreCase(status)
                || BookingStatus.D.name().equalsIgnoreCase(status);
    }

    private boolean isCancelTransaction(Booking booking) {
        String status = booking.getStatus();
        return BookingStatus.C.name().equalsIgnoreCase(status);
    }
}
