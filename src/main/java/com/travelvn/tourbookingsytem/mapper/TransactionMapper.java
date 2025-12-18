package com.travelvn.tourbookingsytem.mapper;

import com.travelvn.tourbookingsytem.event.dto.TransactionRequest;
import com.travelvn.tourbookingsytem.model.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface TransactionMapper {
    @Mappings({
            @Mapping(source = "booking.c.id", target = "customerId"),
            @Mapping(source = "booking.tourUnit.tourUnitId", target = "tourUnitId"),
            @Mapping(source = "booking.status", target = "paymentStatus", qualifiedByName = "mapStatus")
    })
    TransactionRequest toTransactionRequest(Booking booking);

    @Named("mapStatus")
    default String mapStatus(String status) {
        return switch (status){
            case "C" -> "Cancel";
            case "H" -> "Unknown";
            default -> "Paid";
        };
    }
}
