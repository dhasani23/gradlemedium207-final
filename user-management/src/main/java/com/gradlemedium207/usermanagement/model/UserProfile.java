package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * User profile entity containing detailed user profile information and preferences.
 * This entity extends the core user information with additional profile details
 * such as contact information, address, date of birth, and user preferences stored as JSON.
 */
@Entity
@Table(name = "user_profiles")
public class UserProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "address")
    private String address;

    @Column(name = "city")
    private String city;

    @Column(name = "country")
    private String country;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    /**
     * User preferences stored as a JSON string.
     * This allows for flexible storage of user preferences without requiring schema changes.
     */
    @Column(name = "preferences", columnDefinition = "TEXT")
    private String preferences;

    /**
     * Default constructor required by JPA
     */
    public UserProfile() {
        // Required by JPA
    }

    /**
     * Constructor with user association
     * 
     * @param user the user associated with this profile
     */
    public UserProfile(User user) {
        this.user = user;
    }

    /**
     * Get the profile's ID
     * 
     * @return the profile ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Set the profile's ID
     * 
     * @param id the ID to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Get the associated user
     * 
     * @return the associated user entity
     */
    public User getUser() {
        return user;
    }

    /**
     * Set the associated user
     * 
     * @param user the user to associate with this profile
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Get the phone number
     * 
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Set the phone number
     * 
     * @param phoneNumber the phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Get the address
     * 
     * @return the address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Set the address
     * 
     * @param address the address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Get the city
     * 
     * @return the city
     */
    public String getCity() {
        return city;
    }

    /**
     * Set the city
     * 
     * @param city the city to set
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Get the country
     * 
     * @return the country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Set the country
     * 
     * @param country the country to set
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Get the date of birth
     * 
     * @return the date of birth
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /**
     * Set the date of birth
     * 
     * @param dateOfBirth the date of birth to set
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    /**
     * Get the profile picture URL
     * 
     * @return the profile picture URL
     */
    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    /**
     * Set the profile picture URL
     * 
     * @param profilePictureUrl the profile picture URL to set
     */
    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    /**
     * Get the user preferences as JSON string
     * 
     * @return the user preferences JSON
     */
    public String getPreferences() {
        return preferences;
    }

    /**
     * Set the user preferences as JSON string
     * 
     * @param preferences the preferences JSON to set
     */
    public void setPreferences(String preferences) {
        this.preferences = preferences;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        UserProfile that = (UserProfile) o;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        // Use a constant value for entity with null id
        return getId() == null ? 31 : getId().hashCode();
    }

    @Override
    public String toString() {
        return "UserProfile{" +
                "id=" + getId() +
                ", userId=" + (user != null ? user.getId() : null) +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                '}';
    }
}