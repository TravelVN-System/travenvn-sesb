package com.travelvn.tourbookingsytem.service.impl;

import com.travelvn.tourbookingsytem.TourbookingsytemApplication;
import com.travelvn.tourbookingsytem.dto.response.InvoiceEntry;
import com.travelvn.tourbookingsytem.enums.ServiceType;
import com.travelvn.tourbookingsytem.event.dto.MailEvent;
import com.travelvn.tourbookingsytem.exception.AppException;
import com.travelvn.tourbookingsytem.exception.ErrorCode;
import com.travelvn.tourbookingsytem.mapper.MailEventMapper;
import com.travelvn.tourbookingsytem.model.*;
import com.travelvn.tourbookingsytem.repository.BookingRepository;
import com.travelvn.tourbookingsytem.repository.UserAccountRepository;
import com.travelvn.tourbookingsytem.service.InvoiceService;
import com.travelvn.tourbookingsytem.util.Decryption;
import com.travelvn.tourbookingsytem.util.crypto.DigitalSigneriText;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceServiceImpl implements InvoiceService {

    private final DigitalSigneriText digitalSigneriText;
    private final BookingRepository bookingRepository;
    private final UserAccountRepository userAccountRepository;

    private final ApplicationEventPublisher publisher;
    private final MailEventMapper mailEventMapper;

    @Override
    public byte[] getInvoice(String bookingId) {
        // Lấy thông tin của khách hàng và tour
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        UserAccount account = userAccountRepository.findById(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOKING_ORDER_CODE_NOT_EXISTED));

        Customer customer = booking.getC();

        // Kiểm tra xem hóa đơn có đúng của khách hàng này không
        if(customer.getId() != account.getC().getId()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        return exportInvoice(booking, customer);

//        try {
//            InputStream reportStream = TourbookingsytemApplication.class.getResourceAsStream("/templates/invoice.jrxml");
//
//            Map<String, Object> parameters = new HashMap<>();
//            parameters.put("bookingId", bookingId);
//            parameters.put("fullName", customer.getFullName());
//            parameters.put("cPhone", customer.getPhoneNumber());
//            parameters.put("cAddress", customer.getAddress());
//            parameters.put("cEmail", customer.getUserAccount().getEmail());
//
//            String logoPath = TourbookingsytemApplication.class.getResource("/templates/tour_logo_nobg.png").toString();
//            parameters.put("logoPath", logoPath);
//
//            TourUnit tourUnit = booking.getTourUnit();
//            BigDecimal vatValue = BigDecimal.valueOf(1.08);
//
//            BigDecimal adultBeforeVat = tourUnit.getAdultTourPrice();
//            BigDecimal childBeforeVat = tourUnit.getChildTourPrice();
//            BigDecimal toddlerBeforeVat = tourUnit.getToddlerTourPrice();
//            BigDecimal babyBeforeVat = tourUnit.getBabyTourPrice();
//            BigDecimal privateRoomBeforeVat = tourUnit.getPrivateRoomPrice();
//
//            Discount discount = tourUnit.getDiscount();
//            if(discount.getDiscountUnit().equalsIgnoreCase("%")){
//                BigDecimal ratio = BigDecimal.valueOf(100).subtract(discount.getDiscountValue()).divide(BigDecimal.valueOf(100));
//                adultBeforeVat = adultBeforeVat.multiply(ratio);
//                childBeforeVat = childBeforeVat.multiply(ratio);
//                toddlerBeforeVat = toddlerBeforeVat.multiply(ratio);
//                privateRoomBeforeVat = privateRoomBeforeVat.multiply(ratio);
//            } else {
//                adultBeforeVat = adultBeforeVat.subtract(discount.getDiscountValue());
//                childBeforeVat = childBeforeVat.subtract(discount.getDiscountValue());
//                toddlerBeforeVat = toddlerBeforeVat.subtract(discount.getDiscountValue());
//                privateRoomBeforeVat = privateRoomBeforeVat.subtract(discount.getDiscountValue());
//            }
//            adultBeforeVat = adultBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
//            childBeforeVat = childBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
//            toddlerBeforeVat = toddlerBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
//            babyBeforeVat = babyBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
//            privateRoomBeforeVat = privateRoomBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
//
//            List<InvoiceEntry> data = new ArrayList<>();
//            data.add(InvoiceEntry.builder()
//                    .serviceType(ServiceType.ADULT_TICKET.getServiceTypeName())
//                    .unit(ServiceType.ADULT_TICKET.getUnit())
//                    .quant((short) booking.getAdultNumber())
//                    .price(adultBeforeVat)
//                    .build());
//            if (booking.getChildNumber() > 0) {
//                data.add(InvoiceEntry.builder()
//                        .serviceType(ServiceType.CHILD_TICKET.getServiceTypeName())
//                        .unit(ServiceType.CHILD_TICKET.getUnit())
//                        .quant((short) booking.getChildNumber())
//                        .price(childBeforeVat)
//                        .build());
//            }
//
//            if(booking.getToddlerNumber() > 0){
//                data.add(InvoiceEntry.builder()
//                        .serviceType(ServiceType.TODDLER_TICKET.getServiceTypeName())
//                        .unit(ServiceType.TODDLER_TICKET.getUnit())
//                        .quant((short) booking.getToddlerNumber())
//                        .price(toddlerBeforeVat)
//                        .build());
//            }
//
//            if(booking.getBabyNumber() > 0){
//                data.add(InvoiceEntry.builder()
//                        .serviceType(ServiceType.BABY_TICKET.getServiceTypeName())
//                        .unit(ServiceType.BABY_TICKET.getUnit())
//                        .quant((short) booking.getBabyNumber())
//                        .price(babyBeforeVat)
//                        .build());
//            }
//
//            if(booking.getPrivateRoomNumber() > 0){
//                data.add(InvoiceEntry.builder()
//                        .serviceType(ServiceType.PRIVATE_ROOM.getServiceTypeName())
//                        .unit(ServiceType.PRIVATE_ROOM.getUnit())
//                        .quant((short) booking.getPrivateRoomNumber())
//                        .price(privateRoomBeforeVat)
//                        .build());
//            }
//
//            BigDecimal vatMoney = booking.getTotalAmount()
//                    .subtract(adultBeforeVat.multiply(BigDecimal.valueOf(booking.getAdultNumber())))
//                    .subtract(childBeforeVat.multiply(BigDecimal.valueOf(booking.getChildNumber())))
//                    .subtract(toddlerBeforeVat.multiply(BigDecimal.valueOf(booking.getToddlerNumber())))
//                    .subtract(babyBeforeVat.multiply(BigDecimal.valueOf(booking.getBabyNumber())))
//                    .subtract(privateRoomBeforeVat.multiply(BigDecimal.valueOf(booking.getPrivateRoomNumber())));
//
//            parameters.put("vat", BigDecimal.valueOf(8));
//            parameters.put("vatMoney", vatMoney);
//            parameters.put("finalTotalMoney", booking.getTotalAmount());
//            parameters.put("stringMoney", Decryption.readNumber(booking.getTotalAmount()));
//
////			System.setProperty("jasperreports.debug", "true");
//
//            System.setProperty(
//                    "net.sf.jasperreports.extension.registry.factory.simple.font.families",
//                    "net.sf.jasperreports.engine.fonts.SimpleFontExtensionsRegistryFactory"
//            );
//
//            System.setProperty(
//                    "net.sf.jasperreports.extension.simple.font.families.times",
//                    TourbookingsytemApplication.class.getResource("/fonts/times-fonts.xml").toString()
//            );
//
//            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
//            parameters.put("billData", dataSource);
//
//            JasperReport report = JasperCompileManager.compileReport(reportStream);
//            JasperPrint print = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//
////            JasperExportManager.exportReportToPdfFile(print, "C:\\Users\\TUF\\Desktop\\Data\\invoice.pdf");
//
//            // Jasper xuất ra mảng byte[]
//            ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
//            JasperExportManager.exportReportToPdfStream(print, pdfOutputStream);
//            byte[] pdfBytes = pdfOutputStream.toByteArray();
//
//            return digitalSigneriText.signPDFFile(pdfBytes, 350.0f, 200.0f, "", "", 1);
//        } catch (Exception e) {
//            e.printStackTrace();
//            log.error("Export invoice pdf error");
//            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
//        }
    }

    @Override
    public byte[] getInvoiceToMail(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(ErrorCode.BOOKING_ORDER_CODE_NOT_EXISTED));

        Customer customer = booking.getC();
        return exportInvoice(booking, customer);
    }

    public byte[] exportInvoice(Booking booking, Customer customer){
        try {
            InputStream reportStream = TourbookingsytemApplication.class.getResourceAsStream("/templates/invoice.jrxml");
//            InputStream reportStream = TourbookingsytemApplication.class
//                    .getResourceAsStream("/templates/invoice.jasper");

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("bookingId", booking.getBookingId());
            parameters.put("fullName", customer.getFullName());
            parameters.put("cPhone", customer.getPhoneNumber() == null ? "" : customer.getPhoneNumber());
            parameters.put("cAddress", customer.getAddress());
            parameters.put("cEmail", customer.getUserAccount().getEmail());
            parameters.put("tourName", booking.getTourUnit().getTour().getTourName());

            String logoPath = TourbookingsytemApplication.class.getResource("/templates/tour_logo_nobg.png").toString();
            parameters.put("logoPath", logoPath);

            TourUnit tourUnit = booking.getTourUnit();
            BigDecimal vatValue = BigDecimal.valueOf(1.08);

            BigDecimal adultBeforeVat = tourUnit.getAdultTourPrice();
            BigDecimal childBeforeVat = tourUnit.getChildTourPrice();
            BigDecimal toddlerBeforeVat = tourUnit.getToddlerTourPrice();
            BigDecimal babyBeforeVat = tourUnit.getBabyTourPrice();
            BigDecimal privateRoomBeforeVat = tourUnit.getPrivateRoomPrice();

            Discount discount = tourUnit.getDiscount();
            if(discount.getDiscountUnit().equalsIgnoreCase("%")){
                BigDecimal ratio = BigDecimal.valueOf(100).subtract(discount.getDiscountValue()).divide(BigDecimal.valueOf(100));
                adultBeforeVat = adultBeforeVat.multiply(ratio);
                childBeforeVat = childBeforeVat.multiply(ratio);
                toddlerBeforeVat = toddlerBeforeVat.multiply(ratio);
                //privateRoomBeforeVat = privateRoomBeforeVat.multiply(ratio);
            } else {
                adultBeforeVat = adultBeforeVat.subtract(discount.getDiscountValue());
                childBeforeVat = childBeforeVat.subtract(discount.getDiscountValue());
                toddlerBeforeVat = toddlerBeforeVat.subtract(discount.getDiscountValue());
                //privateRoomBeforeVat = privateRoomBeforeVat.subtract(discount.getDiscountValue());
            }
            adultBeforeVat = adultBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
            childBeforeVat = childBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
            toddlerBeforeVat = toddlerBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
            babyBeforeVat = babyBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);
            privateRoomBeforeVat = privateRoomBeforeVat.divide(vatValue, 3, RoundingMode.HALF_UP).setScale(0, RoundingMode.HALF_UP);

            List<InvoiceEntry> data = new ArrayList<>();
            data.add(InvoiceEntry.builder()
                    .serviceType(ServiceType.ADULT_TICKET.getServiceTypeName())
                    .unit(ServiceType.ADULT_TICKET.getUnit())
                    .quant((short) booking.getAdultNumber())
                    .price(adultBeforeVat)
                    .build());
            if (booking.getChildNumber() > 0) {
                data.add(InvoiceEntry.builder()
                        .serviceType(ServiceType.CHILD_TICKET.getServiceTypeName())
                        .unit(ServiceType.CHILD_TICKET.getUnit())
                        .quant((short) booking.getChildNumber())
                        .price(childBeforeVat)
                        .build());
            }

            if(booking.getToddlerNumber() > 0){
                data.add(InvoiceEntry.builder()
                        .serviceType(ServiceType.TODDLER_TICKET.getServiceTypeName())
                        .unit(ServiceType.TODDLER_TICKET.getUnit())
                        .quant((short) booking.getToddlerNumber())
                        .price(toddlerBeforeVat)
                        .build());
            }

            if(booking.getBabyNumber() > 0){
                data.add(InvoiceEntry.builder()
                        .serviceType(ServiceType.BABY_TICKET.getServiceTypeName())
                        .unit(ServiceType.BABY_TICKET.getUnit())
                        .quant((short) booking.getBabyNumber())
                        .price(babyBeforeVat)
                        .build());
            }

            if(booking.getPrivateRoomNumber() > 0){
                data.add(InvoiceEntry.builder()
                        .serviceType(ServiceType.PRIVATE_ROOM.getServiceTypeName())
                        .unit(ServiceType.PRIVATE_ROOM.getUnit())
                        .quant((short) booking.getPrivateRoomNumber())
                        .price(privateRoomBeforeVat)
                        .build());
            }

            BigDecimal vatMoney = booking.getTotalAmount()
                    .subtract(adultBeforeVat.multiply(BigDecimal.valueOf(booking.getAdultNumber())))
                    .subtract(childBeforeVat.multiply(BigDecimal.valueOf(booking.getChildNumber())))
                    .subtract(toddlerBeforeVat.multiply(BigDecimal.valueOf(booking.getToddlerNumber())))
                    .subtract(babyBeforeVat.multiply(BigDecimal.valueOf(booking.getBabyNumber())))
                    .subtract(privateRoomBeforeVat.multiply(BigDecimal.valueOf(booking.getPrivateRoomNumber())));

            parameters.put("vat", BigDecimal.valueOf(8));
            parameters.put("vatMoney", vatMoney);
            parameters.put("finalTotalMoney", booking.getTotalAmount());
            parameters.put("stringMoney", Decryption.readNumber(booking.getTotalAmount()));

//			System.setProperty("jasperreports.debug", "true");

            System.setProperty(
                    "net.sf.jasperreports.extension.registry.factory.simple.font.families",
                    "net.sf.jasperreports.engine.fonts.SimpleFontExtensionsRegistryFactory"
            );

            System.setProperty(
                    "net.sf.jasperreports.extension.simple.font.families.times",
                    TourbookingsytemApplication.class.getResource("/fonts/times-fonts.xml").toString()
            );

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
            parameters.put("billData", dataSource);

            JasperReport report = JasperCompileManager.compileReport(reportStream);
            JasperPrint print = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());

//            JasperExportManager.exportReportToPdfFile(print, "C:\\Users\\TUF\\Desktop\\Data\\invoice.pdf");

            // Jasper xuất ra mảng byte[]
            ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
            JasperExportManager.exportReportToPdfStream(print, pdfOutputStream);
            byte[] pdfBytes = pdfOutputStream.toByteArray();

            return digitalSigneriText.signPDFFile(pdfBytes, 350.0f, 200.0f, "", "", 1);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Export invoice pdf error");
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    @Override
    public void testAsyncInvoiceMail() {
        try{
            Booking booking = bookingRepository.findById("41bdXBr1RX")
                    .orElseThrow(() -> new AppException(ErrorCode.BOOKING_NOT_EXISTED));
//            MailEvent mailEvent = mailEventMapper.toMailEvent(booking);
//            mailEvent.setFileBytes(getInvoice("41bdXBr1RX"));
            publisher.publishEvent(mailEventMapper.toMailEvent(booking));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
