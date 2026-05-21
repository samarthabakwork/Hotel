package com.Hotel.RatingService.repositories;

import com.Hotel.RatingService.entities.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating,Integer> {

    List<Rating> findByUserId(String userId);
    List<Rating> findByHotelId(String hotelId);
}
