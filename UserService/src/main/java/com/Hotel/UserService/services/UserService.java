package com.Hotel.UserService.services;

import com.Hotel.UserService.entities.User;

import java.util.List;

public interface UserService {
    User saveUser(User user);

    List<User> getAllUser();

    User getUser(String userId);
}
