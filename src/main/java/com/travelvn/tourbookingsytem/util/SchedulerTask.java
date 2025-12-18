package com.travelvn.tourbookingsytem.util;

import com.travelvn.tourbookingsytem.service.AuthenticationService;
import com.travelvn.tourbookingsytem.service.BookingService;
import com.travelvn.tourbookingsytem.service.InvoiceService;
import com.travelvn.tourbookingsytem.util.async.TransactionAsync;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
@Slf4j
public class SchedulerTask {

    private final AuthenticationService authenticationService;
    private final BookingService bookingService;

    /**
     * Chạy tự động mỗi ngày lúc 00:00 (0h)
     * giây phút giờ ngày tháng thứ
     */
    @Scheduled(cron = "30 37 22 * * ?")
    public void runTask() {
        System.out.println("Thread đang chạy lúc: " + new Date());
        authenticationService.clearInvalidToken();
        bookingService.deleteInvalidBooking();
//        bookingService.updateBookingStatus();
    }

//    @Scheduled(initialDelay = 0, fixedRate = 1000000)
//    public void runTask2() , {
//        log.info("Size bookings: {}", bookingService.getBookingsForVerification().size());
//    }


//    private final TransactionAsync transactionAsync;
//    private final InvoiceService invoiceService;
//
//    @Scheduled(initialDelay = 0, fixedRate = 1000000)
//    public void runTask3(){
//        log.info("Async transaction ...");
//        invoiceService.testAsyncInvoiceMail();
////        transactionAsync.asyncTransactionData();
//        log.info("Async transaction end");
//    }

    // Test kafka
//    @Scheduled(initialDelay = 0, fixedRate = 1000000)
//    public void runTask3(){
//        log.info("Test booking ...");
//        bookingService.testBooking();
//        log.info("Test booking end");
//    }
}
