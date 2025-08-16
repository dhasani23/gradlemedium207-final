package com.gradlemedium207.common.exception;

/**
 * Exception thrown when a requested resource is not found in the system.
 * This exception is typically used in service layer to indicate that a 
 * requested entity or resource could not be located in the data store.
 * 
 * The exception captures details about the resource type and identifier
 * to provide more context about which resource was not found.
 */
public class ResourceNotFoundException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Type of resource that was not found (e.g., "User", "Product", "Order")
     */
    private String resourceType;
    
    /**
     * Identifier of the resource that was not found (e.g., UUID, database ID, or natural key)
     */
    private String resourceId;

    /**
     * Constructs a ResourceNotFoundException with resource type and ID.
     * Creates a formatted error message based on the resource information.
     *
     * @param resourceType type of resource that was not found
     * @param resourceId identifier of the resource that was not found
     */
    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(String.format("%s with id '%s' not found", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        setErrorCode("RESOURCE_NOT_FOUND");
        setUserMessage(String.format("The requested %s could not be found", resourceType.toLowerCase()));
    }

    /**
     * Constructs a ResourceNotFoundException with a custom error message.
     * This constructor can be used when more specific error information needs to be provided.
     *
     * @param message detailed error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
        setErrorCode("RESOURCE_NOT_FOUND");
        
        // TODO: Consider parsing the message to extract resource type and ID if provided in a standard format
    }

    /**
     * Gets the resource type that was not found.
     *
     * @return the resource type
     */
    public String getResourceType() {
        return resourceType;
    }

    /**
     * Gets the identifier of the resource that was not found.
     *
     * @return the resource identifier
     */
    public String getResourceId() {
        return resourceId;
    }
}