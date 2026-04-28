package com.ewallet.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long walletId;

    @Column(nullable = false)
    private Long userId;

    // e.g. TOPUP, SEND, RECEIVE, RECHARGE, BILL
    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime time;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String reference;

    private String description;

    // For transfers: counterpart user
    private Long counterpartUserId;
    private String counterpartName;

    @PrePersist
    public void prePersist() {
        this.date = LocalDate.now();
        this.time = LocalTime.now().withNano(0);
        if (this.status == null) this.status = "SUCCESS";
        if (this.reference == null) this.reference = "TXN" + System.currentTimeMillis();
    }
}
