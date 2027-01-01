package com.microservices.mivroservices.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank @Size(max = 255) String user_name,
        @NotBlank @Email @Size(max = 255) String user_email) {
}
