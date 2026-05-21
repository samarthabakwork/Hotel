package com.Hotel.UserService.controllers;

import com.Hotel.UserService.entities.User;
import com.Hotel.UserService.services.UserService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/createUser")
    public ResponseEntity<User> createUser(@RequestBody User user){
        String randomUserId= UUID.randomUUID().toString();
        user.setUserId(randomUserId);
        User savedUser=userService.saveUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    int retryCount=1;
    @GetMapping("/getSingleUser/{userId}")
//    @CircuitBreaker(name="ratingHotelBreaker",fallbackMethod = "ratingHotelFallback")
//    @Retry(name="ratingHotelService",fallbackMethod="ratingHotelFallback")
    @RateLimiter(name="userRateLimiter",fallbackMethod = "ratingHotelFallback")
    public ResponseEntity<User> getSingleUser(@PathVariable String userId){
        log.info("Retry Count: {}",retryCount);
        retryCount++;
        User user=userService.getUser(userId);
        return ResponseEntity.ok(user);
    }

    public ResponseEntity<User> ratingHotelFallback(String userId,Exception ex){
        log.info("Fallback is executed because service is down : {}",ex.getMessage());
    User user=   User.builder()
                .email("dummy@gmail.com")
                .name("dummy")
                .about("This user is created dummy because some service is down")
                .userId("121")
                .build();
        return new ResponseEntity<>(user,HttpStatus.OK);

    }

    @GetMapping("/getAllUsers")
    public ResponseEntity<List<User>> getAllUsers(){
        List<User> users=userService.getAllUser();
        return ResponseEntity.ok(users);
    }
}
