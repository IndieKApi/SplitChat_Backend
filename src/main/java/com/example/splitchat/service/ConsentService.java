package com.example.splitchat.service;

import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;

public interface ConsentService {

	Boolean isPendingConsentReply(User user);

	void handleConsentButton(User user, Boolean buttonId);

	void initiateConsentFlow(SplitSession session);

}
