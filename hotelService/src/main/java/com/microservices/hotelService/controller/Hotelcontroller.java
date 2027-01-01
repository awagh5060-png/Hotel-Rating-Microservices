package com.microservices.hotelService.controller;

import com.microservices.hotelService.dto.HotelRequest;
import com.microservices.hotelService.dto.HotelResponse;
import com.microservices.hotelService.dto.PageResponse;
import com.microservices.hotelService.services.HotelService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/hotel")
public class Hotelcontroller {

    private final HotelService hotelService;

    public Hotelcontroller(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @PostMapping
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody HotelRequest request) {
        HotelResponse created = hotelService.createHotel(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").build(created.hotel_id())).body(created);
    }

    @GetMapping
    public PageResponse<HotelResponse> getAllHotels(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return hotelService.getAllHotels(page, size);
    }

    @GetMapping("/batch")
    public List<HotelResponse> getHotels(@RequestParam @Size(max = 100) List<Long> ids) {
        return hotelService.getHotels(ids);
    }

    @GetMapping("/{id}")
    public HotelResponse getHotelById(@PathVariable Long id) {
        return hotelService.getHotel(id);
    }

    @PutMapping("/{id}")
    public HotelResponse updateHotel(@PathVariable Long id, @Valid @RequestBody HotelRequest request) {
        return hotelService.updateHotel(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
    }
}
