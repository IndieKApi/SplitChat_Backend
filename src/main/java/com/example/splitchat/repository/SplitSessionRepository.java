package com.example.splitchat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.splitchat.enums.SplitStatus;
import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;

@Repository
public interface SplitSessionRepository extends JpaRepository<SplitSession, Long> {

    Optional<SplitSession> findByCreatorAndStatus(User creator, SplitStatus status);

    List<SplitSession> findByCreator(User creator);
    
    Optional<SplitSession> findById(Long Id);

}
