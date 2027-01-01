package com.microservices.mivroservices.services;

import com.microservices.mivroservices.dto.*;
import com.microservices.mivroservices.entity.User;
import com.microservices.mivroservices.exception.ResourceNotFoundException;
import com.microservices.mivroservices.external.RemoteLookups;
import com.microservices.mivroservices.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServicesImplTest {

    @Mock UserRepository repository;
    @Mock RemoteLookups remote;
    @InjectMocks UserServicesImpl service;

    private final User user = new User(1L, "Asha", "asha@example.com");

    @Test
    void ratingWithMissingHotelIsKept() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(remote.ratingsOf(1L)).thenReturn(Optional.of(List.of(
                new RatingView(10L, 1L, 100L, 8, null), new RatingView(11L, 1L, 200L, 6, null))));
        when(remote.hotelsById(List.of(100L, 200L)))
                .thenReturn(Map.of(100L, new HotelView(100L, "Taj", "Pune", null)));

        UserResponse response = service.getUser(1L);

        assertThat(response.rating()).hasSize(2);
        assertThat(response.rating().get(0).hotel().hotel_name()).isEqualTo("Taj");
        assertThat(response.rating().get(1).hotel()).isNull();
    }

    @Test
    void ratingServiceDownStillReturnsTheUser() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(remote.ratingsOf(1L)).thenReturn(Optional.empty());

        UserResponse response = service.getUser(1L);

        assertThat(response.user_name()).isEqualTo("Asha");
        assertThat(response.ratingsAvailable()).isFalse();
        verify(remote, never()).hotelsById(any());
    }

    @Test
    void missingUserThrowsWithoutRemoteCalls() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUser(9L)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(remote);
    }
}
