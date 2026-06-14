package com.example.splitchat.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.splitchat.model.DTO.WhatsAppWebhookDTO;
import com.example.splitchat.service.SplitChatService;

import jakarta.servlet.http.HttpServletResponse;


@RestController
@RequestMapping("/webhook")
public class WebhookController {
	
    private static final String VERIFY_TOKEN = "splitbot123";
    
    @Autowired
    private SplitChatService splitChatService;

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
    	
    	System.out.println("call started");
        if ("subscribe".equals(mode) && VERIFY_TOKEN.equals(token)) {
            return ResponseEntity.ok(challenge);
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Verification failed");
        }
    }

    @PostMapping
    public ResponseEntity<String> receiveMessage(@RequestBody WhatsAppWebhookDTO payload) {
    	System.out.println(payload);
    	splitChatService.reciveMessage(payload);
        return ResponseEntity.ok("EVENT_RECEIVED");
    }
    
	@GetMapping("/test")
    public String verifyWebhook()
	{
		System.out.println("test");
		return "working";
	}
	
	@GetMapping("/pay")
	public void redirectToUpi(@RequestParam Long splitId,
	                          HttpServletResponse response) throws IOException {
	    String upiLink = splitChatService.redirectToUpi(splitId);
	    response.sendRedirect(upiLink);
	}
}

