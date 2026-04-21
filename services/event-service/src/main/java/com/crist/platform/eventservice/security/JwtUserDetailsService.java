package com.crist.platform.eventservice.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JwtUserDetailsService {

    public UserDetails createUserDetails(String email, String role) {
        return new User(
                email,
                "",
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }
}