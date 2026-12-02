package com.thokozanimahlangu.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.thokozanimahlangu.entities.User;
import com.thokozanimahlangu.models.RegistrationDTO;
import com.thokozanimahlangu.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Service layer handling new user registration and credential persistence.
 */
@Service
@RequiredArgsConstructor
public class UserServiceJPA implements UserService{

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	// Validates username's uniqueness, hashes the password, and persists new user credentials.
	public User registerUser(RegistrationDTO registrationDTO) {		
		
		if (userRepository.existsByUsername(registrationDTO.getUsername())) {
			throw new IllegalArgumentException("Username already exists");
		}		
		User user = User.builder()
				.username(registrationDTO.getUsername())	
				.password(passwordEncoder.encode(registrationDTO.getPassword()))
				.enabled(true)
				.build();
				
		return userRepository.save(user);
	}
}
