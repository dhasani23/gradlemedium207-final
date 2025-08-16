package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Permission entity data access operations.
 * Provides methods to query permissions by various criteria such as name, 
 * resource, and action combinations.
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    /**
     * Find a permission by its unique name.
     * 
     * @param name The name of the permission
     * @return An Optional containing the permission if found, otherwise empty
     */
    Optional<Permission> findByName(String name);
    
    /**
     * Find all permissions associated with a specific resource.
     * This allows retrieving all possible actions for a given resource.
     * 
     * @param resource The resource identifier
     * @return List of permissions for the specified resource
     */
    List<Permission> findByResource(String resource);
    
    /**
     * Find a permission by its resource and action combination.
     * This allows precise permission checks for specific operations on resources.
     * 
     * @param resource The resource identifier
     * @param action The action to be performed on the resource
     * @return An Optional containing the permission if found, otherwise empty
     */
    Optional<Permission> findByResourceAndAction(String resource, String action);
    
    // TODO: Add method to find permissions by role ID when needed
    
    /**
     * Check if a permission with the given name exists.
     * 
     * @param name The name to check
     * @return true if the permission exists, false otherwise
     */
    boolean existsByName(String name);
    
    /**
     * Check if a permission with the given resource and action exists.
     * 
     * @param resource The resource identifier
     * @param action The action to check
     * @return true if the permission exists, false otherwise
     */
    boolean existsByResourceAndAction(String resource, String action);
}