package com.thokozanimahlangu.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.thokozanimahlangu.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService{

	private final UserRepository userRepository;
	
	/**
     * Loads user credentials and status from the database for Spring Security authentication
     */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// Look up the user by username; throw UsernameNotFoundException if missing
		var user = userRepository.findByUsername(username)
				.orElseThrow(() ->
					new UsernameNotFoundException(
							"User not found: " + username));
		// Convert the domain User entity into Spring Security's UserDetails representation
		return User
				.withUsername(user.getUsername())
				.password(user.getPassword())
				.disabled(!user.isEnabled())
				.authorities("USER")
				.build();
	}	
}
