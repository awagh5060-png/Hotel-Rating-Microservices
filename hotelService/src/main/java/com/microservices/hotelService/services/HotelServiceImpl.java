package com.microservices.hotelService.services;

import com.microservices.hotelService.dto.HotelRequest;
import com.microservices.hotelService.dto.HotelResponse;
import com.microservices.hotelService.dto.PageResponse;
import com.microservices.hotelService.entity.Hotel;
import com.microservices.hotelService.exception.ResourceNotFoundException;
import com.microservices.hotelService.repository.HotelRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;

    public HotelServiceImpl(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    @Override
    public HotelResponse getHotel(Long id) {
        return HotelResponse.from(find(id));
    }

    @Override
    public List<HotelResponse> getHotels(Collection<Long> ids) {
        return hotelRepository.findAllById(ids).stream().map(HotelResponse::from).toList();
    }

    @Override
    public PageResponse<HotelResponse> getAllHotels(int page, int size) {
        return PageResponse.of(hotelRepository.findAll(PageRequest.of(page, size, Sort.by("id"))),
                HotelResponse::from);
    }

    @Override
    public HotelResponse createHotel(HotelRequest request) {
        return HotelResponse.from(hotelRepository.save(apply(new Hotel(), request)));
    }

    @Override
    @Transactional
    public HotelResponse updateHotel(Long id, HotelRequest request) {
        return HotelResponse.from(apply(find(id), request));
    }

    @Override
    @Transactional
    public void deleteHotel(Long id) {
        hotelRepository.delete(find(id));
    }

    private Hotel find(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id " + id));
    }

    private static Hotel apply(Hotel hotel, HotelRequest request) {
        hotel.setHotel_name(request.hotel_name());
        hotel.setHotel_address(request.hotel_address());
        hotel.setAbout(request.about());
        return hotel;
    }
}
