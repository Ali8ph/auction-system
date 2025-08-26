package com.ali.auction.controller;

import com.ali.auction.model.User;
import com.ali.auction.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Create new user
    @PostMapping
    public User createUser(@RequestBody User user) {
        return userRepository.save(user);
    }

    // List all users
    @GetMapping
    public List<User> getUsers() {
        return userRepository.findAll();
    }
}