package com.travelvn.tourbookingsytem.event.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransactionRequest {
    String bookingId;
    Integer customerId;
    String tourUnitId;
    Instant bookingDate;
    Byte babyNumber;
    Byte toddlerNumber;
    Byte childNumber;
    Byte adultNumber;
    Byte privateRoomNumber;
    BigDecimal totalAmount;
    //Paid / Cancel
    String paymentStatus = "Paid";
    Long orderCode;
    Long expiredAt;
    Instant cancelTime;
    Instant cancelProcessingTime;
    Integer processedById;
    BigDecimal cancelFee;
    Boolean logStatus = false;
}
