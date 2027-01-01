package com.microservices.mivroservices.dto;

/** A rating as returned by the rating service; hotel is null when its details are unavailable. */
public record RatingView(Long ratingId, Long userId, Long hotelId, int rating, HotelView hotel) {

    public RatingView withHotel(HotelView details) {
        return new RatingView(ratingId, userId, hotelId, rating, details);
    }
}
