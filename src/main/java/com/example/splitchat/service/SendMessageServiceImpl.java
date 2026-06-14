package com.example.splitchat.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class SendMessageServiceImpl implements SendMessageService {

	@Value("${whatsapp.access.token}")
	private String accessToken;

	@Value("${whatsapp.phone.number.id}")
	private String phoneNumberId;

	@Autowired
	private WebClient webClient;

	@Override
	public void sendMessage(String to, String messageText) {
		String url = "https://graph.facebook.com/v22.0/" + phoneNumberId + "/messages";

		Map<String, Object> body = Map.of("messaging_product", "whatsapp", "to", to, "type", "text", "text",
				Map.of("body", messageText));

		webClient.post().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class)
				.doOnError(error -> System.out.println("WhatsApp API Error: " + error.getMessage())).block();

	}

	@Override
	public void sendConfirmEditButtonsForContacts(String to, String messageBody) {

		String url = "https://graph.facebook.com/v22.0/" + phoneNumberId + "/messages";

		Map<String, Object> body = Map.of("messaging_product", "whatsapp", "to", to, "type", "interactive",
				"interactive",
				Map.of("type", "button", "body", Map.of("text", messageBody), "action",
						Map.of("buttons", List.of(
								Map.of("type", "reply", "reply", Map.of("id", "CONFIRM_SPLIT", "title", "Confirm ✅")),
								Map.of("type", "reply", "reply", Map.of("id", "EDIT_SPLIT", "title", "Edit ✏️"))))));

		webClient.post().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class)
				.subscribe();
	}

	@Override
	public void sendConfirmEditButtonsForAmount(String to, Integer totalAmount, Integer perPersonAmount,
			Integer totalPeople) {

		String url = "https://graph.facebook.com/v22.0/" + phoneNumberId + "/messages";

		Map<String, Object> body = Map.of("messaging_product", "whatsapp", "to", to, "type", "interactive",
				"interactive", Map.of(
						"type", "button", "body", Map
								.of("text", "Total Amount: ₹"
										+ totalAmount + "\nPeople: " + totalPeople + "\nEach person pays: ₹"
										+ perPersonAmount + "\n\nConfirm split?"),
						"action",
						Map.of("buttons", List.of(
								Map.of("type", "reply", "reply",
										Map.of("id", "CONFIRM_FINAL_SPLIT", "title", "Confirm ✅")),
								Map.of("type", "reply", "reply", Map.of("id", "EDIT_AMOUNT", "title", "Edit ✏️"))))));

		webClient.post().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class)
				.subscribe();
	}

	@Override
	public void sendSplitCreatedMessageCreator(String to, Integer totalAmount, Integer perPersonAmount,
			Integer totalPeople) {

		String message = "✅ Split Created Successfully!\n\n" + "Total: ₹" + totalAmount + "\n" + "People: "
				+ totalPeople + "\n" + "Each person owes: ₹" + perPersonAmount + "\n\n"
				+ "📩 Notifications have been sent to all members.";

		sendMessage(to, message);
	}

	@Override
	public void sendConsentTemplate(String to, String creatorName, String creatorPhone) {

		String url = "https://graph.facebook.com/v22.0/" + phoneNumberId + "/messages";

		Map<String, Object> body = Map.of("messaging_product", "whatsapp", "to", to, "type", "template", "template",
				Map.of("name", "split_initial_consent", "language", Map.of("code", "en"), "components",
						List.of(Map.of("type", "body", "parameters",
								List.of(Map.of("type", "text", "text", creatorName),
										Map.of("type", "text", "text", creatorPhone))))));

		webClient.post().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class)
				.doOnSuccess(response -> System.out.println("Consent Template Sent: " + response))
				.doOnError(err -> System.out.println("WhatsApp Error: " + err.getMessage())).subscribe();
	}



	@Override
	public void sendSplitCreatedMessageMembers(
	        String to,
	        Long splitId,
	        String creatorName,
	        String creatorNumber,
	        String creatorUpiId,
	        Integer perPersonAmount,
	        String note) {

	    String transactionNote = (note != null && !note.trim().isEmpty())
	            ? note
	            : "Split Payment";

	    // Build UPI deep link
	    String upiLink = "upi://pay?pa=" + creatorUpiId
	            + "&am=" + perPersonAmount
	            + "&tn=" + transactionNote.replace(" ", "%20");

	    StringBuilder message = new StringBuilder();

	    message.append("💸 *Split Payment Request*\n\n")
	       .append("👤 From: ").append(creatorName).append("\n")
	       .append("💰 Amount: ₹").append(perPersonAmount).append("\n");

	if (note != null && !note.trim().isEmpty()) {
	    message.append("📝 Note: ").append(note).append("\n");
	}

	message.append("\n━━━━━━━━━━━━━━\n")
	       .append("💳 *Tap below to pay via UPI*\n\n")
	       .append(upiLink)
	       .append("\n━━━━━━━━━━━━━━\n\n")
	       .append("After completing payment,\n")
	       .append("tap *Mark as Paid* below.");

	    sendMessage(to, message.toString());

	    // Send mark paid button separately
	    sendMarkPaidButton(to,splitId);
	}
	
	private void sendMarkPaidButton(String to, Long splitId) {

	    String url = "https://graph.facebook.com/v22.0/"
	            + phoneNumberId + "/messages";

	    Map<String, Object> body = Map.of(
	            "messaging_product", "whatsapp",
	            "to", to,
	            "type", "interactive",
	            "interactive", Map.of(
	                    "type", "button",
	                    "body", Map.of(
	                            "text", "Have you completed the payment?"
	                    ),
	                    "action", Map.of(
	                            "buttons", List.of(
	                                    Map.of(
	                                            "type", "reply",
	                                            "reply", Map.of(
	                                                    "id", "MARK_PAID_" + splitId,
	                                                    "title", "Mark as Paid ✅"
	                                            )
	                                    )
	                            )
	                    )
	            )
	    );

	    webClient.post()
	            .uri(url)
	            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
	            .contentType(MediaType.APPLICATION_JSON)
	            .bodyValue(body)
	            .retrieve()
	            .bodyToMono(String.class)
	            .subscribe();
	}

	@Override
	public void sendAddNoteButton(String to) {

		String url = "https://graph.facebook.com/v22.0/" + phoneNumberId + "/messages";

		Map<String, Object> body = Map.of("messaging_product", "whatsapp", "to", to, "type", "interactive",
				"interactive",
				Map.of("type", "button", "body", Map.of("text", "📝 Would you like to add a note to this split?"),
						"action",
						Map.of("buttons", List.of(
								Map.of("type", "reply", "reply", Map.of("id", "ADD_NOTE", "title", "Add Note 📝")),
								Map.of("type", "reply", "reply", Map.of("id", "SKIP_NOTE", "title", "Skip ⏭"))))));

		webClient.post().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class)
				.subscribe();
	}

	@Override
	public void sendConfirmNoteButtons(String to, String note) {

		String url = "https://graph.facebook.com/v22.0/" + phoneNumberId + "/messages";

		Map<String, Object> body = Map.of("messaging_product", "whatsapp", "to", to, "type", "interactive",
				"interactive",
				Map.of("type", "button", "body", Map.of("text", "📝 Note:\n\"" + note + "\"\n\nConfirm this note?"),
						"action",
						Map.of("buttons", List.of(
								Map.of("type", "reply", "reply", Map.of("id", "CONFIRM_NOTE", "title", "Confirm ✅")),
								Map.of("type", "reply", "reply", Map.of("id", "EDIT_NOTE", "title", "Edit ✏️"))))));

		webClient.post().uri(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class)
				.subscribe();
	}
	
	@Override
	public void sendMainMenuButtons(String to, String name) {

	    String url = "https://graph.facebook.com/v22.0/"
	            + phoneNumberId + "/messages";

	    Map<String, Object> body = Map.of(
	            "messaging_product", "whatsapp",
	            "to", to,
	            "type", "interactive",
	            "interactive", Map.of(
	                    "type", "button",
	                    "body", Map.of(
	                            "text", "👋 Welcome back " + name + "!\n\nWhat would you like to do?"
	                    ),
	                    "action", Map.of(
	                            "buttons", List.of(
	                                    Map.of(
	                                            "type", "reply",
	                                            "reply", Map.of(
	                                                    "id", "START_SPLIT",
	                                                    "title", "Start Split 💸"
	                                            )
	                                    ),
	                                    Map.of(
	                                            "type", "reply",
	                                            "reply", Map.of(
	                                                    "id", "EDIT_UPI",
	                                                    "title", "Edit UPI 🏦"
	                                            )
	                                    ),
	                                    Map.of(
	                                            "type", "reply",
	                                            "reply", Map.of(
	                                                    "id", "EDIT_NAME",
	                                                    "title", "Edit Name ✏️"
	                                            )
	                                    )
	                            )
	                    )
	            )
	    );

	    webClient.post()
	            .uri(url)
	            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
	            .contentType(MediaType.APPLICATION_JSON)
	            .bodyValue(body)
	            .retrieve()
	            .bodyToMono(String.class)
	            .subscribe();
	}
	
	@Override
	public void sendPaymentAcknowledgementToCreator(
	        String creatorNumber,
	        String memberName,
	        Integer amount) {

	    String message = "💰 Payment Update\n\n"
	            + memberName
	            + " has marked ₹"
	            + amount
	            + " as paid.\n\n"
	            + "You can verify the payment in your UPI app.";

	    sendMessage(creatorNumber, message);
	}

}
