
package com.twg.springbootpractise.config;

import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DataInitializer dataInitializer;

    // Test 1: Both users do not exist
    @Test
    void testCreateAdminAndUser() throws Exception {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.empty());

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("Admin@123"))
                .thenReturn("encodedAdmin");

        when(passwordEncoder.encode("User@123"))
                .thenReturn("encodedUser");

        CommandLineRunner runner =
                dataInitializer.createUser(userRepository, passwordEncoder);

        runner.run();

        verify(userRepository, times(1)).save(
                argThat(u -> u.getUsername().equals("admin")
                        && u.getRole().equals("ROLE_ADMIN")
                        && u.getPassword().equals("encodedAdmin"))
        );

        verify(userRepository, times(1)).save(
                argThat(u -> u.getUsername().equals("user")
                        && u.getRole().equals("ROLE_USER")
                        && u.getPassword().equals("encodedUser"))
        );
    }

    // Test 2: Both users already exist
    @Test
    void testUsersAlreadyExist() throws Exception {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(new User()));

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(new User()));

        CommandLineRunner runner =
                dataInitializer.createUser(userRepository, passwordEncoder);

        runner.run();

        verify(userRepository, never()).save(any(User.class));

        verify(passwordEncoder, never()).encode(anyString());
    }

    // Test 3: Admin does not exist, user already exists
    @Test
    void testCreateAdminWhenUserAlreadyExists() throws Exception {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.empty());

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(new User()));

        when(passwordEncoder.encode("Admin@123"))
                .thenReturn("encodedAdmin");

        CommandLineRunner runner =
                dataInitializer.createUser(userRepository, passwordEncoder);

        runner.run();

        verify(userRepository).save(
                argThat(u -> u.getUsername().equals("admin"))
        );

        verify(userRepository, never()).save(
                argThat(u -> u.getUsername().equals("user"))
        );
    }

    // Test 4: Admin exists, user does not exist
    @Test
    void testCreateUserWhenAdminAlreadyExists() throws Exception {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(new User()));

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("User@123"))
                .thenReturn("encodedUser");

        CommandLineRunner runner =
                dataInitializer.createUser(userRepository, passwordEncoder);

        runner.run();

        verify(userRepository, never()).save(
                argThat(u -> u.getUsername().equals("admin"))
        );

        verify(userRepository).save(
                argThat(u -> u.getUsername().equals("user"))
        );
    }
}
