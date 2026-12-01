package com.thokozanimahlangu.services;

import com.thokozanimahlangu.entities.User;
import com.thokozanimahlangu.models.RegistrationDTO;

/**
 * Service interface for registering users.
 */
public interface UserService {

	User registerUser(RegistrationDTO registrationDTO);
}