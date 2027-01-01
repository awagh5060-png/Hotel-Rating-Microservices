package com.microservices.ratingService.services;

import com.microservices.ratingService.dto.PageResponse;
import com.microservices.ratingService.dto.RatingRequest;
import com.microservices.ratingService.dto.RatingResponse;

import java.util.List;

public interface RatingService {

    RatingResponse createRating(RatingRequest request);

    RatingResponse getRating(Long id);

    PageResponse<RatingResponse> getAllRatings(int page, int size);

    List<RatingResponse> getAllRatingsByUserId(Long userId);

    List<RatingResponse> getAllRatingsByHotel(Long hotelId);

    RatingResponse updateRating(Long id, RatingRequest request);

    void deleteRating(Long id);
}
