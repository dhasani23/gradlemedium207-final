package com.gradlemedium207.common.util;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for JSON serialization and deserialization operations 
 * with error handling and type conversion support.
 * <p>
 * This class provides methods to convert objects to JSON strings and vice versa,
 * validate JSON strings, format JSON for readability, and extract values using path notation.
 * </p>
 */
public class JsonUtils {
    
    private static final Logger LOGGER = Logger.getLogger(JsonUtils.class.getName());
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // Static initialization block for configuring the ObjectMapper
    static {
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    }
    
    /**
     * Private constructor to prevent instantiation of utility class
     */
    private JsonUtils() {
        throw new AssertionError("JsonUtils is a utility class and should not be instantiated");
    }
    
    /**
     * Converts an object to a JSON string
     *
     * @param object the object to convert to JSON
     * @return the JSON string representation of the object, or null if conversion fails
     */
    public static String toJson(Object object) {
        if (object == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            LOGGER.log(Level.SEVERE, "Error converting object to JSON", e);
            return null;
        }
    }
    
    /**
     * Converts a JSON string to an object of the specified class
     *
     * @param <T> the type parameter
     * @param json the JSON string to convert
     * @param clazz the class of the object to convert to
     * @return the object converted from the JSON string, or null if conversion fails
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.isEmpty() || clazz == null) {
            return null;
        }
        
        try {
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error converting JSON to object", e);
            return null;
        }
    }
    
    /**
     * Converts a JSON string to a list of objects of the specified class
     *
     * @param <T> the type parameter
     * @param json the JSON string to convert
     * @param clazz the class of the objects in the list
     * @return a list of objects converted from the JSON string, or an empty list if conversion fails
     */
    public static <T> List<T> fromJsonList(String json, Class<T> clazz) {
        if (json == null || json.isEmpty() || clazz == null) {
            return Collections.emptyList();
        }
        
        try {
            // Using TypeReference to handle generic List<T> type
            return objectMapper.readValue(json, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error converting JSON to list of objects", e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Validates if a string is valid JSON format
     *
     * @param json the JSON string to validate
     * @return true if the string is valid JSON, false otherwise
     */
    public static boolean isValidJson(String json) {
        if (json == null || json.isEmpty()) {
            return false;
        }
        
        try {
            objectMapper.readTree(json);
            return true;
        } catch (JsonParseException e) {
            return false;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error validating JSON", e);
            return false;
        }
    }
    
    /**
     * Formats JSON string for pretty printing
     *
     * @param json the JSON string to format
     * @return the formatted JSON string, or the original string if formatting fails
     */
    public static String prettyPrint(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        
        try {
            Object jsonObject = objectMapper.readValue(json, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error formatting JSON, returning original", e);
            return json;
        }
    }
    
    /**
     * Extracts a value from JSON using dot notation path
     * <p>
     * Example: getValue("{\"user\":{\"name\":\"John\",\"age\":30}}", "user.name") returns "John"
     * </p>
     *
     * @param json the JSON string to extract from
     * @param path the path using dot notation to the desired value
     * @return the extracted value, or null if the path doesn't exist or extraction fails
     */
    public static Object getValue(String json, String path) {
        if (json == null || json.isEmpty() || path == null || path.isEmpty()) {
            return null;
        }
        
        try {
            JsonNode rootNode = objectMapper.readTree(json);
            String[] pathElements = path.split("\\.");
            
            JsonNode currentNode = rootNode;
            for (String element : pathElements) {
                if (currentNode == null) {
                    return null;
                }
                currentNode = currentNode.get(element);
            }
            
            if (currentNode == null) {
                return null;
            }
            
            if (currentNode.isValueNode()) {
                if (currentNode.isTextual()) {
                    return currentNode.asText();
                } else if (currentNode.isNumber()) {
                    return currentNode.numberValue();
                } else if (currentNode.isBoolean()) {
                    return currentNode.asBoolean();
                } else if (currentNode.isNull()) {
                    return null;
                }
            }
            
            // For objects and arrays, return the JSON string representation
            return currentNode.toString();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error extracting value from JSON", e);
            return null;
        }
    }
    
    /**
     * Merges multiple JSON strings into a single JSON object
     * 
     * @param jsonStrings the JSON strings to merge
     * @return the merged JSON string, or null if merging fails
     */
    public static String mergeJson(String... jsonStrings) {
        if (jsonStrings == null || jsonStrings.length == 0) {
            return null;
        }
        
        try {
            JsonNode result = objectMapper.createObjectNode();
            
            for (String json : jsonStrings) {
                if (json != null && !json.isEmpty()) {
                    JsonNode node = objectMapper.readTree(json);
                    mergeNodes(result, node);
                }
            }
            
            return objectMapper.writeValueAsString(result);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error merging JSON strings", e);
            return null;
        }
    }
    
    /**
     * Helper method to merge JsonNodes recursively
     * 
     * @param target the target node to merge into
     * @param source the source node to merge from
     */
    private static void mergeNodes(JsonNode target, JsonNode source) {
        if (!target.isObject() || !source.isObject()) {
            // FIXME: Handle merging of arrays and other node types
            return;
        }
        
        source.fields().forEachRemaining(sourceField -> {
            String fieldName = sourceField.getKey();
            JsonNode sourceValue = sourceField.getValue();
            JsonNode targetValue = target.get(fieldName);
            
            // If target doesn't have the field or it's not an object, just add/replace it
            if (targetValue == null || !targetValue.isObject() || !sourceValue.isObject()) {
                ((com.fasterxml.jackson.databind.node.ObjectNode) target).set(fieldName, sourceValue.deepCopy());
            } else {
                // If both are objects, recursively merge them
                mergeNodes(targetValue, sourceValue);
            }
        });
    }
    
    /**
     * Converts a JSON array to a list of strings
     * 
     * @param jsonArray the JSON array string
     * @return a list of strings, or an empty list if conversion fails
     */
    public static List<String> jsonArrayToStringList(String jsonArray) {
        if (jsonArray == null || jsonArray.isEmpty()) {
            return Collections.emptyList();
        }
        
        try {
            return objectMapper.readValue(jsonArray, new TypeReference<List<String>>() {});
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error converting JSON array to string list", e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Updates a specific field in a JSON object
     * 
     * @param json the original JSON string
     * @param path the path to the field using dot notation
     * @param value the new value to set
     * @return the updated JSON string, or the original string if update fails
     * 
     * @throws IllegalArgumentException if the path is invalid or doesn't exist
     * 
     * TODO: Implement more robust path traversal to handle arrays with indices
     */
    public static String updateField(String json, String path, Object value) {
        if (json == null || json.isEmpty() || path == null || path.isEmpty()) {
            return json;
        }
        
        try {
            JsonNode rootNode = objectMapper.readTree(json);
            String[] pathElements = path.split("\\.");
            
            if (pathElements.length == 0) {
                return json;
            }
            
            com.fasterxml.jackson.databind.node.ObjectNode currentNode = 
                    (com.fasterxml.jackson.databind.node.ObjectNode) rootNode;
            
            // Navigate to the parent node
            for (int i = 0; i < pathElements.length - 1; i++) {
                String element = pathElements[i];
                JsonNode nextNode = currentNode.get(element);
                
                if (nextNode == null || !nextNode.isObject()) {
                    throw new IllegalArgumentException("Invalid path: " + path);
                }
                
                currentNode = (com.fasterxml.jackson.databind.node.ObjectNode) nextNode;
            }
            
            // Set the value at the final path element
            String lastElement = pathElements[pathElements.length - 1];
            JsonNode valueNode = objectMapper.valueToTree(value);
            currentNode.set(lastElement, valueNode);
            
            return objectMapper.writeValueAsString(rootNode);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error updating field in JSON", e);
            return json;
        }
    }
}