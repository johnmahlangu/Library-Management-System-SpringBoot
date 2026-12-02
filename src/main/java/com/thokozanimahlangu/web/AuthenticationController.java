package com.thokozanimahlangu.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.thokozanimahlangu.models.RegistrationDTO;
import com.thokozanimahlangu.services.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthenticationController {

	private final UserService userService;
	
	@GetMapping("/login")
	public String login() {
		return "login";
	}
	
	@GetMapping("/register")
	public String register(Model model) {
		
		model.addAttribute("registrationDTO", new RegistrationDTO());
		
		return "register";
	}
	
	@PostMapping("/register")
	public String registerUser(
			@Valid @ModelAttribute("registrationDTO")
			RegistrationDTO registrationDTO, BindingResult result,
			RedirectAttributes redirectAttributes) {
		
		if (!registrationDTO.getPassword().equals(registrationDTO.getConfirmPassword())) {
			result.rejectValue(
					"confirmPassword",
					"password.mismatch",
					"Passwords do not match"
					);
		}
		if (result.hasErrors()) {
			return "register";
		}
		try {
			userService.registerUser(registrationDTO);
			
			redirectAttributes.addFlashAttribute("successMessage", "Registration successful. You can now log in."
			);
			return "redirect:/login";
		} 
		catch (IllegalArgumentException ex) {
			
			result.rejectValue(
					"username",
					"username.exists",
					ex.getMessage()
			);
			return "register";
		}
	}
} 
