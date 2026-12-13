
package com.twg.springbootpractise.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.GrantedAuthority;

import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                    new UsernameNotFoundException("User not found"));


List<GrantedAuthority> authorities = new ArrayList<>();

// Add the user's role
authorities.add(new SimpleGrantedAuthority(user.getRole()));

// Assign permissions based on role
if ("ROLE_ADMIN".equals(user.getRole())) {
    authorities.add(new SimpleGrantedAuthority("CREATE_EMPLOYEE"));
    authorities.add(new SimpleGrantedAuthority("UPDATE_EMPLOYEE"));
    authorities.add(new SimpleGrantedAuthority("DELETE_EMPLOYEE"));
    authorities.add(new SimpleGrantedAuthority("VIEW_EMPLOYEE"));
} else if ("ROLE_USER".equals(user.getRole())) {
    authorities.add(new SimpleGrantedAuthority("VIEW_EMPLOYEE"));
}

return org.springframework.security.core.userdetails.User
        .withUsername(user.getUsername())
        .password(user.getPassword())
        .authorities(authorities)
        .build();

    }
}
