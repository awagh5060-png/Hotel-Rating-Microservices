package com.microservices.hotelService.dto;

import com.microservices.hotelService.entity.Hotel;

public record HotelResponse(Long hotel_id, String hotel_name, String hotel_address, String about) {

    public static HotelResponse from(Hotel h) {
        return new HotelResponse(h.getId(), h.getHotel_name(), h.getHotel_address(), h.getAbout());
    }
}
