package com.example.steganography.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false , unique = true , length = 50)
    private String username;

    @Column(nullable = false , length = 255)
    private String password;

    @Column(nullable = false , length = 20)
    private String role = "ROLE_USER";

}

