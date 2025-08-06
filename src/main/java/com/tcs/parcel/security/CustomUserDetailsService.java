package com.tcs.parcel.security;

import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

        @Autowired
        private UserRepository userRepository;

        @Override
        public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                // Try to find user by customerId first, then by email
                User user = userRepository.findByCustomerId(username)
                                .orElseGet(() -> userRepository.findByEmail(username)
                                                .orElseThrow(() -> new UsernameNotFoundException(
                                                                "User not found with customerId or email: "
                                                                                + username)));

                return new org.springframework.security.core.userdetails.User(
                                user.getEmail(), // Use email as principal name for authentication context
                                user.getPassword(),
                                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        }
}
