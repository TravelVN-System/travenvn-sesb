package com.travelvn.tourbookingsytem.dto.request.lite;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CustomerProviderRequest(
        @NotNull(message = "INVALID_DOB")
        @JsonProperty("dob")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dateOfBirth,

        @NotNull(message = "INVALID_GENDER")
        @JsonProperty("gender")
        Boolean gender,

        @Size(min = 6, max = 20, message = "PASSWORD_INVALID")
        @NotBlank(message = "PASSWORD_REQUIRED")
        String password,

        String status
) {
    public CustomerProviderRequest {
        // Gán giá trị mặc định cho gender nếu không có
        if (gender == null) {
            gender = false;
        }
    }
}

