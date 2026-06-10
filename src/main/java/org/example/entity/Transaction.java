package org.example.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long fromWalletId;
    private Long toWalletId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private String transactionId;

    private LocalDateTime createdAt;

    public Transaction() {
        this.createdAt = LocalDateTime.now();
        this.status = TransactionStatus.INITIATED;
    }

    public void setFromWalletId(Long fromWalletId) { this.fromWalletId = fromWalletId; }
    public void setToWalletId(Long toWalletId) { this.toWalletId = toWalletId; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getTransactionId() { return transactionId; }
}