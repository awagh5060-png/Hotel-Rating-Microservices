package com.microservices.ratingService.controller;

import com.microservices.ratingService.dto.PageResponse;
import com.microservices.ratingService.dto.RatingRequest;
import com.microservices.ratingService.dto.RatingResponse;
import com.microservices.ratingService.services.RatingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/rating")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<RatingResponse> addRating(@Valid @RequestBody RatingRequest request) {
        RatingResponse created = ratingService.createRating(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").build(created.ratingId())).body(created);
    }

    @GetMapping
    public PageResponse<RatingResponse> getAllRatings(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ratingService.getAllRatings(page, size);
    }

    @GetMapping("/{id}")
    public RatingResponse getRating(@PathVariable Long id) {
        return ratingService.getRating(id);
    }

    @GetMapping("/user/{userId}")
    public List<RatingResponse> getRatingsByUserId(@PathVariable Long userId) {
        return ratingService.getAllRatingsByUserId(userId);
    }

    @GetMapping("/hotel/{hotelId}")
    public List<RatingResponse> getRatingByHotelId(@PathVariable Long hotelId) {
        return ratingService.getAllRatingsByHotel(hotelId);
    }

    @PutMapping("/{id}")
    public RatingResponse updateRating(@PathVariable Long id, @Valid @RequestBody RatingRequest request) {
        return ratingService.updateRating(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
    }
}
