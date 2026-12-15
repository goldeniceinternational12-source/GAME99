package com.game99.api;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 80)
    public String name;

    @Column(nullable = false, unique = true, length = 190)
    public String email;

    @Column(unique = true, length = 20)
    public String phoneNumber;

    @Column(nullable = false)
    public String passwordHash;

    @Column(nullable = false)
    public String role = "PLAYER";

    @Column(nullable = false)
    public long demoPoints = 100;

    @Column(nullable = false)
    public long gamesPlayed = 0;

    public User() {}
}
