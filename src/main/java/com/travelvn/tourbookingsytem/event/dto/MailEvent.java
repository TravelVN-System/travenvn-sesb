package com.travelvn.tourbookingsytem.event.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Getter
@Setter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
//extends ApplicationEvent
public class MailEvent{
    String bookingId;
    String customerName;
    String email;
    String tourName;
    LocalDate departureDate;
    BigDecimal totalAmount;
    Byte babyNumber;
    Byte toddlerNumber;
    Byte childNumber;
    Byte adultNumber;
    Byte privateRoomNumber;
    BigDecimal adultTourPrice;
    BigDecimal childTourPrice;
    BigDecimal toddlerTourPrice;
    BigDecimal babyTourPrice;
    BigDecimal privateRoomPrice;
    byte[] fileBytes;

//    public MailEvent(Object source, String bookingId, String customerName, String email, String tourName, LocalDate departureDate, BigDecimal totalAmount, Byte babyNumber, Byte toddlerNumber, Byte childNumber, Byte adultNumber, Byte privateRoomNumber, BigDecimal adultTourPrice, BigDecimal childTourPrice, BigDecimal toddlerTourPrice, BigDecimal babyTourPrice, BigDecimal privateRoomPrice, byte[] fileBytes) {
//        super(source);
//        this.bookingId = bookingId;
//        this.customerName = customerName;
//        this.email = email;
//        this.tourName = tourName;
//        this.departureDate = departureDate;
//        this.totalAmount = totalAmount;
//        this.babyNumber = babyNumber;
//        this.toddlerNumber = toddlerNumber;
//        this.childNumber = childNumber;
//        this.adultNumber = adultNumber;
//        this.privateRoomNumber = privateRoomNumber;
//        this.adultTourPrice = adultTourPrice;
//        this.childTourPrice = childTourPrice;
//        this.toddlerTourPrice = toddlerTourPrice;
//        this.babyTourPrice = babyTourPrice;
//        this.privateRoomPrice = privateRoomPrice;
//        this.fileBytes = fileBytes;
//    }
}
