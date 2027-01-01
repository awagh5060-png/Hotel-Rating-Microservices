package com.microservices.ratingService.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RatingRequest(
        @NotNull @Positive Long userId,
        @NotNull @Positive Long hotelId,
        @NotNull @Min(1) @Max(10) Integer rating) {
}
