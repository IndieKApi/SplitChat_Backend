package com.example.splitchat.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.splitchat.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "split_participants")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SplitParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "split_id", nullable = false)
    private SplitSession splitSession;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private User member;
    
    @Column(name = "local_name")
    private String localName;
    
    @Column
    private BigDecimal amountOwed;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus; // PENDING / PAID

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
