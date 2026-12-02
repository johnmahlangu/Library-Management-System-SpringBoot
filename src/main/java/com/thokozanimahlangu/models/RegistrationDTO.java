package com.thokozanimahlangu.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
/**
 * Data Transfer Object (DTO) for capturing and validating user registration form input.
 */
@Getter
@Setter
public class RegistrationDTO {

	@NotBlank(message = "Username is required")
	@Size(min = 3, max = 50,
			message = "Username must be between 3 and 50 characters")
	private String username;
	
	@NotBlank(message = "Password is required")
	@Size(min = 3, max = 100,
			message = "Password must contain at least be 3 characters")
	private String password;
	
	@NotBlank(message = "Please confirm your password")
	private String confirmPassword;	
}
