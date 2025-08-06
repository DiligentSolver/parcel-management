package com.tcs.parcel.config;

import com.tcs.parcel.entity.Role;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create officer users if they don't exist
        createOfficerIfNotExists("OFF00001", "System Officer", "officer@parcel.com",
                "+911234567890", "Head Office", "Officer@123");

        createOfficerIfNotExists("OFF00002", "Admin Officer", "admin@parcel.com",
                "+919876543210", "TCS Mumbai", "Admin@456");
    }

    private void createOfficerIfNotExists(String customerId, String name, String email,
            String mobile, String address, String password) {
        if (!userRepository.existsByCustomerId(customerId)) {
            User officer = new User();
            officer.setCustomerId(customerId);
            officer.setCustomerName(name);
            officer.setEmail(email);
            officer.setMobileNumber(mobile);
            officer.setAddress(address);
            officer.setPassword(passwordEncoder.encode(password));
            officer.setRole(Role.OFFICER);
            officer.setPreferences("System preferences");

            userRepository.save(officer);
            System.out.println("Created officer: " + name + " with customerId: " + customerId);
        }
    }
}