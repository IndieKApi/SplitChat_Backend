package com.example.splitchat.service;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.splitchat.model.DTO.WhatsAppWebhookDTO.Value;
import com.example.splitchat.model.entity.User;
import com.example.splitchat.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public User findOrCreateUser(Value value) {

		String phone = value.getMessages().get(0).getFrom();
	    return userRepository.findByPhoneNumber(phone)
	            .orElseGet(() -> createNewUser(value));
	}

	public User createNewUser(Value value) {
		User user = new User();
		String phone = value.getMessages().get(0).getFrom();
//		String name = value.getContacts().get(0).getProfile().getName();
//		System.out.println(name);
		user.setPhoneNumber(phone);
//		user.setName(name);
		userRepository.save(user);

		return user;
	}

	@Override
	public User createUserUsingPhoneNo(String phoneNo) {
		User user = new User();
		user.setPhoneNumber(phoneNo);
		return userRepository.save(user);
	}
	
	@Override
	public User createUser(User user)
	{
		String phone = user.getPhoneNumber();
	    return userRepository.findByPhoneNumber(phone)
	            .orElseGet(() -> createUserUsingPhoneNo(phone));
	}
	
	@Override
	public User patchUserDetails(User user)
	{
		return userRepository.save(user);
	}

}
