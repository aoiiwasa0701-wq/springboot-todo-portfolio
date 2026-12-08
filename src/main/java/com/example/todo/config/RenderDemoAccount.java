package com.example.todo.config;

import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Profile("render")
public class RenderDemoAccount implements UserDetailsService {
    private static final String USERNAME = "rose-demo";
    private final String password = UUID.randomUUID().toString();
    private final UserDetails user = User.withUsername(USERNAME)
            .password("{bcrypt}" + new BCryptPasswordEncoder().encode(password)).roles("USER").build();

    @Override
    public UserDetails loadUserByUsername(String username) {
        if (!USERNAME.equals(username)) {
            throw new UsernameNotFoundException("Demo user not found");
        }
        return user;
    }

    public String getUsername() {
        return USERNAME;
    }

    public String getPassword() {
        return password;
    }
}
