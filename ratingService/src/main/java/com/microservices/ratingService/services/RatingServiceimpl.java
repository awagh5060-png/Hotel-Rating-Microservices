package com.microservices.ratingService.services;

import com.microservices.ratingService.dto.PageResponse;
import com.microservices.ratingService.dto.RatingRequest;
import com.microservices.ratingService.dto.RatingResponse;
import com.microservices.ratingService.entity.Rating;
import com.microservices.ratingService.exception.ResourceNotFoundException;
import com.microservices.ratingService.repository.RatingRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RatingServiceimpl implements RatingService {

    private final RatingRepository ratingRepository;

    public RatingServiceimpl(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    @Override
    public RatingResponse createRating(RatingRequest request) {
        return RatingResponse.from(ratingRepository.save(apply(new Rating(), request)));
    }

    @Override
    public RatingResponse getRating(Long id) {
        return RatingResponse.from(find(id));
    }

    @Override
    public PageResponse<RatingResponse> getAllRatings(int page, int size) {
        return PageResponse.of(ratingRepository.findAll(PageRequest.of(page, size, Sort.by("ratingId"))),
                RatingResponse::from);
    }

    @Override
    public List<RatingResponse> getAllRatingsByUserId(Long userId) {
        return ratingRepository.findByUserId(userId).stream().map(RatingResponse::from).toList();
    }

    @Override
    public List<RatingResponse> getAllRatingsByHotel(Long hotelId) {
        return ratingRepository.findByHotelId(hotelId).stream().map(RatingResponse::from).toList();
    }

    @Override
    @Transactional
    public RatingResponse updateRating(Long id, RatingRequest request) {
        return RatingResponse.from(apply(find(id), request));
    }

    @Override
    @Transactional
    public void deleteRating(Long id) {
        ratingRepository.delete(find(id));
    }

    private Rating find(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found with id " + id));
    }

    private static Rating apply(Rating rating, RatingRequest request) {
        rating.setUserId(request.userId());
        rating.setHotelId(request.hotelId());
        rating.setRating(request.rating());
        return rating;
    }
}
