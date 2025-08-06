package com.tcs.parcel.service;

import com.tcs.parcel.dto.CustomerRegistrationDto;
import com.tcs.parcel.dto.LoginDto;
import com.tcs.parcel.dto.LoginResponseDto;
import com.tcs.parcel.entity.Role;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.UserRepository;
import com.tcs.parcel.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    public User registerCustomer(CustomerRegistrationDto registrationDto) {
        // Validate password match
        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setCustomerName(registrationDto.getCustomerName());
        user.setEmail(registrationDto.getEmail());
        user.setMobileNumber(registrationDto.getMobileNumber());
        user.setAddress(registrationDto.getAddress());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setPreferences(registrationDto.getPreferences());
        user.setRole(Role.CUSTOMER);

        // Generate unique customer ID
        String customerId = generateUniqueCustomerId();
        user.setCustomerId(customerId);

        return userRepository.save(user);
    }

    public LoginResponseDto login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getCustomerId(), loginDto.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenUtil.generateToken(userDetails);

        User user = userRepository.findByCustomerId(loginDto.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return new LoginResponseDto(token, user.getCustomerId(), user.getCustomerName(), user.getEmail());
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    private String generateUniqueCustomerId() {
        Random random = new Random();
        String customerId;
        do {
            // Generate a random number between 10000 and 99999
            customerId = "CUST" + String.format("%05d", random.nextInt(90000) + 10000);
        } while (userRepository.existsByCustomerId(customerId));

        return customerId;
    }
}
