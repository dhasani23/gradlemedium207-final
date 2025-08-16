package com.gradlemedium207.usermanagement.dto;

import com.gradlemedium207.common.BaseDTO;

import java.time.LocalDate;

/**
 * Data transfer object for user profile information.
 * Contains detailed profile data separate from core user authentication data.
 */
public class UserProfileDTO extends BaseDTO {

    private Long id;
    private Long userId;
    private String phoneNumber;
    private String address;
    private String city;
    private String country;
    private LocalDate dateOfBirth;
    private String profilePictureUrl;

    /**
     * Default constructor
     */
    public UserProfileDTO() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Get profile ID
     *
     * @return Profile ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set profile ID
     *
     * @param id Profile ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get user ID
     *
     * @return Associated user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Set user ID
     *
     * @param userId Associated user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Get phone number
     *
     * @return Phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Set phone number
     *
     * @param phoneNumber Phone number
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Get address
     *
     * @return Address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Set address
     *
     * @param address Address
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Get city
     *
     * @return City
     */
    public String getCity() {
        return city;
    }

    /**
     * Set city
     *
     * @param city City
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Get country
     *
     * @return Country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Set country
     *
     * @param country Country
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Get date of birth
     *
     * @return Date of birth
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /**
     * Set date of birth
     *
     * @param dateOfBirth Date of birth
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    /**
     * Get profile picture URL
     *
     * @return Profile picture URL
     */
    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    /**
     * Set profile picture URL
     *
     * @param profilePictureUrl Profile picture URL
     */
    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }
    
    /**
     * Checks if profile has complete address information
     * 
     * @return true if address, city, and country are all provided
     */
    public boolean hasCompleteAddress() {
        return address != null && !address.isEmpty() 
               && city != null && !city.isEmpty() 
               && country != null && !country.isEmpty();
    }
    
    /**
     * Returns a formatted address string
     * 
     * @return Formatted address or empty string if incomplete
     */
    public String getFormattedAddress() {
        if (!hasCompleteAddress()) {
            return "";
        }
        return address + ", " + city + ", " + country;
    }
    
    /**
     * Returns the age of the user based on date of birth
     * 
     * @return Age in years, or null if date of birth is not set
     */
    public Integer getAge() {
        // TODO: Implement age calculation based on dateOfBirth and current date
        if (dateOfBirth == null) {
            return null;
        }
        
        // FIXME: Handle edge cases like leap years and birthdays
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    @Override
    public String toString() {
        return "UserProfileDTO{" +
                "id=" + id +
                ", userId=" + userId +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", profilePictureUrl='" + profilePictureUrl + '\'' +
                '}';
    }
}