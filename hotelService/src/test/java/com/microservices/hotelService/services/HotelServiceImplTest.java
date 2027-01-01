package com.microservices.hotelService.services;

import com.microservices.hotelService.dto.HotelRequest;
import com.microservices.hotelService.entity.Hotel;
import com.microservices.hotelService.exception.ResourceNotFoundException;
import com.microservices.hotelService.repository.HotelRepository;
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
class HotelServiceImplTest {

    @Mock HotelRepository repository;
    @InjectMocks HotelServiceImpl service;

    @Test
    void updateChangesTheStoredHotel() {
        Hotel stored = new Hotel(1L, "old", "old", "old");
        when(repository.findById(1L)).thenReturn(Optional.of(stored));

        assertThat(service.updateHotel(1L, new HotelRequest("new", "addr", null)).hotel_name()).isEqualTo("new");
        assertThat(stored.getHotel_address()).isEqualTo("addr");
    }

    @Test
    void missingHotelThrows() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getHotel(9L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
