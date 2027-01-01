package com.microservices.hotelService.repository;

import com.microservices.hotelService.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

public  interface HotelRepository extends JpaRepository<Hotel,Long> {
}
