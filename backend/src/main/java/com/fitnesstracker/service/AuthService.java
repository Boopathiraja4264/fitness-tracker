package com.fitnesstracker.service;

import com.fitnesstracker.dto.DTOs.*;
import com.fitnesstracker.entity.User;
import com.fitnesstracker.repository.UserRepository;
import com.fitnesstracker.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
public class AuthService implements UserDetailsService {
    @Autowired private UserRepository userRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private AuthenticationManager authManager;
    @Autowired private JwtUtil jwtUtil;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u = userRepo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Not found: " + email));
        return new org.springframework.security.core.userdetails.User(u.getEmail(), u.getPassword(), Collections.emptyList());
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepo.existsByEmail(req.getEmail())) throw new RuntimeException("Email already in use");
        User u = userRepo.save(User.builder().fullName(req.getFullName()).email(req.getEmail()).password(encoder.encode(req.getPassword())).build());
        String token = jwtUtil.generateToken(loadUserByUsername(u.getEmail()));
        return new AuthResponse(token, u.getEmail(), u.getFullName());
    }

    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        UserDetails ud = loadUserByUsername(req.getEmail());
        User u = userRepo.findByEmail(req.getEmail()).orElseThrow();
        return new AuthResponse(jwtUtil.generateToken(ud), u.getEmail(), u.getFullName());
    }

    public User getUser(String email) {
        return userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
