package com.example.kopling_be.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OtpRequestRequest(
        @NotBlank @Email @Size(max = 150) String email
) {
}
