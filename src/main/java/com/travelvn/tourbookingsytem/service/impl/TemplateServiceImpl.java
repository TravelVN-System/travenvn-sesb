package com.travelvn.tourbookingsytem.service.impl;

import com.travelvn.tourbookingsytem.TourbookingsytemApplication;
import com.travelvn.tourbookingsytem.exception.AppException;
import com.travelvn.tourbookingsytem.exception.ErrorCode;
import com.travelvn.tourbookingsytem.model.Customer;
import com.travelvn.tourbookingsytem.model.TourGuide;
import com.travelvn.tourbookingsytem.model.TourUnit;
import com.travelvn.tourbookingsytem.repository.TourUnitRepository;
import com.travelvn.tourbookingsytem.service.TemplateService;
import com.travelvn.tourbookingsytem.util.excel.XLXUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TemplateServiceImpl implements TemplateService {
    private static final String TOURIST_GROUP_TEMPLATE_NAME = "/templates/BM01.xlsx";
    private final TourUnitRepository tourUnitRepository;

    @Override
    public ByteArrayOutputStream downloadTouristGroupTemplate(String tourUnitId) {
        TourUnit tourUnit = tourUnitRepository.findById(tourUnitId)
                .orElseThrow(() -> new AppException(ErrorCode.TOURUNIT_NOT_EXISTED));

        try (
                InputStream in = TourbookingsytemApplication.class.getResourceAsStream(TOURIST_GROUP_TEMPLATE_NAME);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ) {

            // Lấy dữ liệu cho excel
            LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("'ngày' dd 'tháng' MM 'năm' yyyy");
            String createdAt = today.format(formatter);

            formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String startedAt = tourUnit.getDepartureDate().format(formatter);
            String endAt = tourUnit.getReturnDate().format(formatter);

            List<Customer> customers = new LinkedList<>();
            tourUnit.getBookingSet().forEach(booking -> {
                customers.add(booking.getC());
                booking.getCompanionCustomerSet().forEach(companionCustomer -> customers.add(companionCustomer.getC()));
            });

            List<TourGuide> tourGuides = new LinkedList<>();
            tourUnit.getGuideSet().forEach(guide -> tourGuides.add(guide.getTourGuide()));

            // Đưa dữ liệu vào map cho excel
            Map<String, Object> map = new HashMap<>();
            map.put("createdAt", String.format("Hà Nội, %s", createdAt));
            map.put("destination", tourUnit.getTour().getPlacesToVisit());
            map.put("time", startedAt + " - " + endAt);
            map.put("customers", customers);
            map.put("tourGuides", tourGuides);

            XLXUtils.exportExcel(in, out, map);

            return out;
        } catch (IOException|RuntimeException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
