package com.foodapp.userservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.foodapp.userservice.dto.LoginRequest;
import com.foodapp.userservice.dto.RegisterRequest;
import com.foodapp.userservice.entity.User;
import com.foodapp.userservice.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
private final JwtService jwtService;
    public Long register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(encoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(request.role());
        return userRepository.save(user).getId();
    }
    
    
    public String login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return jwtService.createToken(user);
    }
}