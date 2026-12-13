package com.cartpulse.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)     private Long id;
    @Column(name = "full_name", nullable = false, length = 120)     private String fullName;
    @Column(nullable = false, unique = true, length = 160)     private String email;
    @JsonIgnore @Column(name = "password_hash", nullable = false)     private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)     private Role role = Role.CUSTOMER;
    @Column(name = "is_active", nullable = false)     private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)     private LocalDateTime createdAt = LocalDateTime.now();
    public User(String fullName, String email, String passwordHash, Role role) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}
