package com.example.splitchat.service;

public interface SendMessageService {
	void sendMessage(String to, String messageText);

	void sendConfirmEditButtonsForContacts(String to, String msgBody);

	void sendConfirmEditButtonsForAmount(String to, Integer totalAmount, Integer perPersonAmount, Integer totalPeople);

	void sendSplitCreatedMessageCreator(String to, Integer totalAmount, Integer perPersonAmount, Integer totalPeople);

	public void sendSplitCreatedMessageMembers(String to,Long splitId, String creatorName, String creatorNumber, String creatorUpiId,
			Integer perPersonAmount, String note);

	void sendConsentTemplate(String to, String creatorName, String creatorNo);

	void sendAddNoteButton(String to);

	void sendConfirmNoteButtons(String to, String note);

	public void sendMainMenuButtons(String to, String name);

	void sendPaymentAcknowledgementToCreator(String creatorNumber, String memberName, Integer amount);

}
