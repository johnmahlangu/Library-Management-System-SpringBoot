package com.thokozanimahlangu.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.thokozanimahlangu.entities.User;

/**
 * Repository interface for User entity.
 * Provides automated query execution for finding username and determine whether it exists.
 */
public interface UserRepository extends JpaRepository<User, UUID> {

	Optional<User> findByUsername(String username);
	
	boolean existsByUsername(String username);
}
