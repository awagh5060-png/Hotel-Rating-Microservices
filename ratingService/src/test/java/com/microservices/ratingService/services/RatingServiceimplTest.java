package com.microservices.ratingService.services;

import com.microservices.ratingService.dto.RatingRequest;
import com.microservices.ratingService.entity.Rating;
import com.microservices.ratingService.exception.ResourceNotFoundException;
import com.microservices.ratingService.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceimplTest {

    @Mock RatingRepository repository;
    @InjectMocks RatingServiceimpl service;

    @Test
    void updateChangesTheStoredRating() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Rating(1L, 2L, 3L, 4)));

        assertThat(service.updateRating(1L, new RatingRequest(2L, 3L, 9)).rating()).isEqualTo(9);
    }

    @Test
    void missingRatingThrows() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteRating(9L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
