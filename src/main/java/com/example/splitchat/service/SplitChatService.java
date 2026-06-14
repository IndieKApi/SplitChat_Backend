package com.example.splitchat.service;

import com.example.splitchat.model.DTO.WhatsAppWebhookDTO;

public interface SplitChatService {
	String reciveMessage(WhatsAppWebhookDTO webhook);

	String redirectToUpi(Long splitId);
}
