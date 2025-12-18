package com.travelvn.tourbookingsytem.util.booking;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
public class TourCancellationFormatter {
    private static final Map<Long, Double> penaltyRules = new LinkedHashMap<>();

    static {
        penaltyRules.put(21L, 0.0);   // >20 ngày -> 0%
        penaltyRules.put(12L, 0.35);  // 12-20 ngày -> 35%
        penaltyRules.put(8L, 0.50);   // 8-11 ngày -> 50%
        penaltyRules.put(5L, 0.70);   // 5-7 ngày -> 70%
        penaltyRules.put(2L, 0.90);   // 2-4 ngày -> 90%
        penaltyRules.put(1L, 1.0);    // 1 ngày -> 100%
        penaltyRules.put(0L, 1.0);    // 0 ngày hoặc muộn hơn -> 100%
    }

    public static BigDecimal calculateCancelFee(LocalDate departureDate, Instant cancelTime, BigDecimal totalAmount) {
        // Tính chênh lệch ngày cho tiền phạt
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate cancelDate = cancelTime.atZone(zoneId).toLocalDate();

        long daysBetween = ChronoUnit.DAYS.between(cancelDate, departureDate);

        log.info("Chênh lệch ngày: {}", daysBetween);

        // Tính phí hủy
        Double penaltyFraction = penaltyRules.entrySet().stream()
                .filter(e -> daysBetween >= e.getKey())
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(1.0); // default 100%

        log.info("Tỷ lệ phạt: {}", penaltyFraction);
//        log.info("Giá phạt: {}", totalAmount.multiply(BigDecimal.valueOf(penaltyFraction)));

        return totalAmount.multiply(BigDecimal.valueOf(penaltyFraction));
    }
}
