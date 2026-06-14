package com.example.splitchat.service;

import java.util.List;

import com.example.splitchat.model.entity.SplitParticipant;
import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;

public interface SplitService {
	SplitSession getOrCreateActiveSession(User user);
	SplitSession createNewSession(User user);
	SplitSession storeSplitSesssion(SplitSession session);
	void addParticipants(SplitSession session, List<User> splitMembers);
	int countParticipantBySession(SplitSession session);
	SplitParticipant markParticipantPaid(User user, SplitSession session);
	SplitSession getSessionById(Long id);
}
