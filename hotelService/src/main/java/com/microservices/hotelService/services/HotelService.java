package com.microservices.hotelService.services;

import com.microservices.hotelService.dto.HotelRequest;
import com.microservices.hotelService.dto.HotelResponse;
import com.microservices.hotelService.dto.PageResponse;

import java.util.Collection;
import java.util.List;

public interface HotelService {

    HotelResponse getHotel(Long id);

    /** Hotels that exist among the given ids; unknown ids are left out. */
    List<HotelResponse> getHotels(Collection<Long> ids);

    PageResponse<HotelResponse> getAllHotels(int page, int size);

    HotelResponse createHotel(HotelRequest request);

    HotelResponse updateHotel(Long id, HotelRequest request);

    void deleteHotel(Long id);
}
