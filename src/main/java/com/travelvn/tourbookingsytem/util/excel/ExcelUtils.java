package com.travelvn.tourbookingsytem.util.excel;

import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ExcelUtils {
    // ${fun:gender(c.gender)}
    public String gender(boolean isMale){
        return isMale ? "Nam" : "Nữ";
    }

    //${fun:formatDate(c.dateOfBirth)}
    public String formatDate(LocalDate date){
        return DateTimeFormatter.ofPattern("dd/MM/yyyy").format(date);
    }

    // ${fun:formatNationality(c.gender)}
    public String formatNationality(String nationality){
        return !StringUtils.hasText(nationality) ? "Việt Nam" : nationality;
    }
}
