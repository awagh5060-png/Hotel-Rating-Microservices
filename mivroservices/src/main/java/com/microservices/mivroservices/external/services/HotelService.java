package com.microservices.mivroservices.external.services;

import com.microservices.mivroservices.dto.HotelView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "HOTELSERVICE")
public interface HotelService {

    @GetMapping("/hotel/batch")
    List<HotelView> getHotels(@RequestParam("ids") List<Long> ids);
}
