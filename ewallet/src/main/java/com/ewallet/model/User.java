package com.ewallet.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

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

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String pin;

    @Column(nullable = false)
    private String role; // USER or ADMIN

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDate createdDate;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDate.now();
        if (this.status == null) this.status = "ACTIVE";
        if (this.role == null) this.role = "USER";
    }
}
