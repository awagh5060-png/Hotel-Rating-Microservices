package com.microservices.mivroservices.external.services;

import com.microservices.mivroservices.dto.RatingView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "RATINGSERVICE")
public interface RatingService {

    @GetMapping("/rating/user/{userId}")
    List<RatingView> getAllRating(@PathVariable("userId") Long userId);
}
