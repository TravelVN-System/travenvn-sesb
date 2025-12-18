package com.travelvn.tourbookingsytem.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ServiceType {
    ADULT_TICKET("Vé tour du lịch người lớn", "vé"),
    CHILD_TICKET("Vé tour du lịch trẻ em", "vé"),
    TODDLER_TICKET("Vé tour du lịch trẻ nhỏ", "vé"),
    BABY_TICKET("Vé tour du lịch em bé", "vé"),
    PRIVATE_ROOM("Phòng đơn", "phòng");
    private String serviceTypeName;
    private String unit;
}
