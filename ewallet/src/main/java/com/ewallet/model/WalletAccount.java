package com.ewallet.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "wallet_accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Double balance;

    @Column(nullable = false)
    private String currency;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDate createdDate;

    private LocalDate updatedDate;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDate.now();
        if (this.balance == null) this.balance = 0.0;
        if (this.currency == null) this.currency = "INR";
        if (this.status == null) this.status = "ACTIVE";
    }
}
