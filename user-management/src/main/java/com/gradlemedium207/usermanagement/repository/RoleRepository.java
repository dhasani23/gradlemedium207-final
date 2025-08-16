package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Role entity data access operations.
 * Provides methods for accessing and manipulating Role data, extending the Spring Data JPA
 * capabilities for common data operations.
 * 
 * This interface handles all Role-specific database queries and is part of the
 * persistence layer in the user management module.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Find a role by its name.
     * 
     * @param name the name of the role to find
     * @return an Optional containing the role if found, or empty if not found
     */
    Optional<Role> findByName(String name);
    
    /**
     * Find all roles that have a name contained in the provided list of names.
     * 
     * @param names a list of role names to search for
     * @return a list of matching Role entities
     */
    List<Role> findByNameIn(List<String> names);
    
    /**
     * Check if a role with the specified name exists.
     * 
     * @param name the name of the role to check
     * @return true if a role with the given name exists, false otherwise
     */
    Boolean existsByName(String name);
    
    // TODO: Add method to find roles with specific permissions
    
    // FIXME: Consider adding case-insensitive name search functionality
}