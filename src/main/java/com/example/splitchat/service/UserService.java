package com.example.splitchat.service;

import com.example.splitchat.model.DTO.WhatsAppWebhookDTO.Value;
import com.example.splitchat.model.entity.User;

public interface UserService {
	User findOrCreateUser(Value phone);
	
	User createUserUsingPhoneNo(String phoneNo);
	
	User createUser(User user);

	User patchUserDetails(User user);
}
