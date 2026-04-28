package com.ewallet.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "bank_accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String bankName;

    @Column(nullable = false)
    private String accountNumber;

    @Column(nullable = false)
    private Double balance;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDate linkedDate;

    @PrePersist
    public void prePersist() {
        this.linkedDate = LocalDate.now();
        if (this.status == null) this.status = "ACTIVE";
        if (this.balance == null) this.balance = 10000.0;
    }
}
