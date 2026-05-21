package com.Hotel.UserService.services;

import com.Hotel.UserService.entities.Hotel;
import com.Hotel.UserService.entities.Rating;
import com.Hotel.UserService.entities.User;
import com.Hotel.UserService.exceptions.ResourceNotFoundException;
import com.Hotel.UserService.externalServices.HotelService;
import com.Hotel.UserService.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepo;
    private final RestTemplate restTemplate;
    private final HotelService hotelService;
//    private final Logger logger;

    @Override
    public User saveUser(User user) {
        return userRepo.save(user);
    }

    @Override
    public List<User> getAllUser() {
        List<User> users=userRepo.findAll();;

        users.forEach(user -> {
            Rating[] ratings=restTemplate.getForObject("http://RATINGSERVICE/ratings/getRatingByUserId/"+user.getUserId(),Rating[].class);
           List<Rating> ratingList= Arrays.stream(ratings).map(rating->{
//                Hotel hotel=restTemplate.getForObject("http://HOTELSERVICE/hotels/getHotel/"+rating.getHotelId(),Hotel.class);
               Hotel hotel=hotelService.getHotel(rating.getHotelId());
                rating.setHotel(hotel);

                return rating;
            }).collect(Collectors.toList());
            user.setRatings(ratingList);
        });


        return users;
    }

    @Override
    public User getUser(String userId) {
         User user=userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found with id "+userId));
        Rating[] ratings=restTemplate.getForObject("http://RATINGSERVICE/ratings/getRatingByUserId/"+user.getUserId(),Rating[].class);
        List<Rating> ratingList= Arrays.stream(ratings).map(rating->{
               ResponseEntity<Hotel> forEntity=restTemplate.getForEntity("http://HOTELSERVICE/hotels/getHotel/"+rating.getHotelId(),Hotel.class);
               Hotel hotel=forEntity.getBody();
//               logger.info("response status code: {}"+forEntity.getStatusCode());
               rating.setHotel(hotel);
               return rating;
        }
        ).collect(Collectors.toList());
        user.setRatings(ratingList);
         return user;
    }


}


