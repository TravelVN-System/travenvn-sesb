package com.travelvn.tourbookingsytem.mapper;

import com.travelvn.tourbookingsytem.event.dto.MailEvent;
import com.travelvn.tourbookingsytem.model.Booking;
import com.travelvn.tourbookingsytem.model.Discount;
import com.travelvn.tourbookingsytem.model.TourUnit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Mapper(componentModel = "spring")
public interface MailEventMapper {
    @Mappings({
            @Mapping(target = "customerName", expression = "java(booking.getC().getFullName())"),
            @Mapping(target = "email", source = "booking.c.userAccount.email"),
            @Mapping(target = "tourName", source = "booking.tourUnit.tour.tourName"),
            @Mapping(target = "departureDate", source = "booking.tourUnit.departureDate"),
            @Mapping(target = "adultTourPrice", source = "booking.tourUnit", qualifiedByName = "mapAdultTourPrice"),
            @Mapping(target = "childTourPrice", source = "booking.tourUnit", qualifiedByName = "mapChildTourPrice"),
            @Mapping(target = "toddlerTourPrice", source = "booking.tourUnit", qualifiedByName = "mapToddlerTourPrice"),
            @Mapping(target = "babyTourPrice", source = "booking.tourUnit.babyTourPrice"),
            @Mapping(target = "privateRoomPrice", source = "booking.tourUnit.privateRoomPrice")
    })
    MailEvent toMailEvent(Booking booking);

    default BigDecimal applyDiscount(BigDecimal basePrice, Discount discount) {
        if (discount == null) return basePrice;

        if ("%".equalsIgnoreCase(discount.getDiscountUnit())) {
            return basePrice
                    .multiply(BigDecimal.ONE.subtract(
                            discount.getDiscountValue()
                                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    ))
                    .setScale(0, RoundingMode.HALF_UP);
        }

        return basePrice.subtract(discount.getDiscountValue());
    }

    @Named("mapAdultTourPrice")
    default BigDecimal mapAdultTourPrice(TourUnit tu) {
        return applyDiscount(tu.getAdultTourPrice(), tu.getDiscount());
    }

    @Named("mapChildTourPrice")
    default BigDecimal mapChildTourPrice(TourUnit tu) {
        return applyDiscount(tu.getChildTourPrice(), tu.getDiscount());
    }

    @Named("mapToddlerTourPrice")
    default BigDecimal mapToddlerTourPrice(TourUnit tu) {
        return applyDiscount(tu.getToddlerTourPrice(), tu.getDiscount());
    }

}
