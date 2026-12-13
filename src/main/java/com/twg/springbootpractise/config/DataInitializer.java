
package com.twg.springbootpractise.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner createUser(UserRepository userRepository, PasswordEncoder passwordEncoder ) {
    	 
    	return args ->{
    		
    		if(userRepository.findByUsername("admin").isEmpty()) {
    			User admin=new User();
    			admin.setUsername("admin");
    			admin.setPassword(passwordEncoder.encode("Admin@123"));
    			admin.setRole("ROLE_ADMIN");
    			userRepository.save(admin);
    			
    		}
    		
    		if(userRepository.findByUsername("user").isEmpty()) {
    			User user=new User();
    			user.setUsername("user");
    			user.setPassword(passwordEncoder.encode("User@123"));
    			user.setRole("ROLE_USER");
    			userRepository.save(user);
    		}
    	};
    }
}
