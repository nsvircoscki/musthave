package com.musthave.api.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private LocalDate birthDate;
    private String passwordHash;
    private String photoUrl;
    private LocalDateTime createdAt;

    protected User() {}

    public User(String username, LocalDate birthDate, String passwordHash) {
        this.username = username;
        this.birthDate = birthDate;
        this.passwordHash = passwordHash;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhotoUrl() { return photoUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public void updateProfile(String username, LocalDate birthDate) {
        this.username = username;
        this.birthDate = birthDate;
    }
}
