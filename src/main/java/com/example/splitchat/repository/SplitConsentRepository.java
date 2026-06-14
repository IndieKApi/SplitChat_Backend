package com.example.splitchat.repository;

import com.example.splitchat.enums.ConsentStatus;
import com.example.splitchat.model.entity.SplitConsent;
import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SplitConsentRepository extends JpaRepository<SplitConsent, Long> {

    
    Optional<SplitConsent> findByParticipantAndStatus(
            User participant,
            ConsentStatus status
    );

    
    boolean existsByParticipantAndStatus(
            User participant,
            ConsentStatus status
    );

   
    Optional<SplitConsent> findBySplitSessionAndParticipant(
            SplitSession splitSession,
            User participant
    );

    
    List<SplitConsent> findBySplitSession(
            SplitSession splitSession
    );

  
    long countBySplitSessionAndStatus(
            SplitSession splitSession,
            ConsentStatus status
    );

}
