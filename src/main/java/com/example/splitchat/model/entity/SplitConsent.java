package com.example.splitchat.model.entity;

import java.time.LocalDateTime;

import com.example.splitchat.enums.ConsentStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Entity
@Table(name = "split_consents", uniqueConstraints = @UniqueConstraint(columnNames = { "split_session_id",
		"participant_id" }))
@Data
public class SplitConsent {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "split_session_id", nullable = false)
	private SplitSession splitSession;

	@ManyToOne
	@JoinColumn(name = "participant_id", nullable = false)
	private User participant;

	@Enumerated(EnumType.STRING)
	private ConsentStatus status = ConsentStatus.PENDING;

	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
