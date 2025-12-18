package com.travelvn.tourbookingsytem.dto.request;

import jakarta.validation.constraints.NotBlank;

public record OAuthRequest(
        @NotBlank
        String code
) {}
