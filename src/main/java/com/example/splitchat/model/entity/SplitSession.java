package com.example.splitchat.model.entity;

import com.example.splitchat.enums.SplitState;
import com.example.splitchat.enums.SplitStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "split_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SplitSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SplitState state;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SplitStatus status;

    private Integer totalAmount;
    
    private Integer perPersonAmount;
    
    private Integer totalSplitParticipant;

    @OneToMany(mappedBy = "splitSession", cascade = CascadeType.ALL)
    private List<SplitParticipant> participants;

    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private String note;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
