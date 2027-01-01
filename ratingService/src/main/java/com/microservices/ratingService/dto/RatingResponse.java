package com.microservices.ratingService.dto;

import com.microservices.ratingService.entity.Rating;

public record RatingResponse(Long ratingId, Long userId, Long hotelId, int rating) {

    public static RatingResponse from(Rating r) {
        return new RatingResponse(r.getRatingId(), r.getUserId(), r.getHotelId(), r.getRating());
    }
}
