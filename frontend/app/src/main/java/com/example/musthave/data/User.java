package com.example.musthave.data;

public class User {
    public final long id;
    public final String username;
    public final String birthDate;
    public final String photoPath;

    public User(long id, String username, String birthDate, String photoPath) {
        this.id = id;
        this.username = username;
        this.birthDate = birthDate;
        this.photoPath = photoPath;
    }
}
