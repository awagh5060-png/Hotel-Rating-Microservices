package com.microservices.hotelService.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HotelRequest(
        @NotBlank @Size(max = 255) String hotel_name,
        @NotBlank @Size(max = 255) String hotel_address,
        @Size(max = 255) String about) {
}
