package com.example.steganography.controller;

import com.example.steganography.models.User;
import com.example.steganography.repository.UserRepository;
import com.example.steganography.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping(path = "/auth")
public class AuthController {
    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Register new user
    @PostMapping("/register")
    public Map<String, String> register(@RequestBody User user){
        Map<String , String> response = new HashMap<>();

        if (userRepo.findByUsername(user.getUsername()).isPresent()){
            response.put("message" , "Username already exists !");
            return response;
        }

        //Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        //Set default role as USER
        if (user.getRole() == null || user.getRole().isEmpty()) user.setRole("ROLE_USER");

        //Saves User in db
        userRepo.save(user);
        response.put("message" ,"User Registered Successfully !!");
        return response;
    }

    //Login user and return JWT token
    @PostMapping("/login")
    public Map<String , String> login(@RequestBody User user){
        System.out.println("Login attempt for: " + user.getUsername());
        //Authenticate
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername() , user.getPassword())
        );

        //Genetate JWT
        String token = jwtUtil.generateToken(user.getUsername());

        Map<String , String> response = new HashMap<>();
        response.put("token" , token);
        return response;
    }


}
