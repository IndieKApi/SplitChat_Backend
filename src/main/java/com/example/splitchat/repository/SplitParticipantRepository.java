package com.example.splitchat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.splitchat.enums.PaymentStatus;
import com.example.splitchat.model.entity.SplitParticipant;
import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;

public interface SplitParticipantRepository extends JpaRepository<SplitParticipant, Long> {

    List<SplitParticipant> findBySplitSession(SplitSession splitSession);

    Optional<SplitParticipant> findBySplitSessionAndMember(SplitSession splitSession, User member);

    long countBySplitSessionAndPaymentStatus(SplitSession splitSession, PaymentStatus status);
    
    Optional<Integer> countBySplitSession(SplitSession session);

}
