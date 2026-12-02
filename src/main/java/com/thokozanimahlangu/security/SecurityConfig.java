package com.thokozanimahlangu.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.thokozanimahlangu.services.CustomUserDetailsService;

import lombok.RequiredArgsConstructor;

/**
 * Spring Security configuration for form-based authentication.
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

	private final CustomUserDetailsService userDetailsService;
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		
		provider.setPasswordEncoder(passwordEncoder());
		
		return provider;
	}
	
	@Bean 
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		
		http
			.authenticationProvider(authenticationProvider())
			.authorizeHttpRequests(auth -> auth
					.requestMatchers(
							"/login",
							"/register",
							"/css/**"
							).permitAll()
					.anyRequest().authenticated()
					)			
			.formLogin(form -> form
					.loginPage("/login")
					.loginProcessingUrl("/login")
					.defaultSuccessUrl("/", true)
					.failureUrl("/login?error")
					.permitAll()
					)			
			.logout(logout -> logout
					.logoutUrl("/logout")
					.logoutSuccessUrl("/logout?logout")
					.invalidateHttpSession(true)
					.deleteCookies("JSESSIONID")
					.permitAll()
			);
		return http.build();
	}
}
