package com.example.splitchat.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.splitchat.enums.SplitState;
import com.example.splitchat.enums.SplitStatus;
import com.example.splitchat.model.DTO.WhatsAppWebhookDTO;
import com.example.splitchat.model.entity.SplitParticipant;
import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;

@Service
public class SplitChatServiceImpl implements SplitChatService {

	@Autowired
	public UserService userService;

	@Autowired
	public SplitService splitSessionService;
	
	@Autowired
	private SendMessageService messageService;
	
	@Autowired
	private ConsentService consentService;

	@Override
	public String reciveMessage(WhatsAppWebhookDTO payload) {

	    if (payload.getEntry() == null || payload.getEntry().isEmpty()) {
	        return "EVENT_RECEIVED";
	    }

	    var entry = payload.getEntry().get(0);

	    if (entry.getChanges() == null || entry.getChanges().isEmpty()) {
	        return "EVENT_RECEIVED";
	    }

	    var value = entry.getChanges().get(0).getValue();

	    if (value.getMessages() == null || value.getMessages().isEmpty()) {
	        System.out.println("Not a message event. Skipping...");
	        return "EVENT_RECEIVED";
	    }

	    var message = value.getMessages().get(0);
	    String type = message.getType();
		User user = userService.findOrCreateUser(value);
		
		// code for consent check /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
		
		String consentText = null;
		if (message.getButton() != null) {
			consentText = message.getButton().getText();

			if ("button".equals(type) && "Yes".equalsIgnoreCase(consentText)) {
				consentService.handleConsentButton(user, Boolean.TRUE);
				return "ok";
			}

			if ("button".equals(type) && "No".equalsIgnoreCase(consentText)) {
				consentService.handleConsentButton(user, Boolean.FALSE);
				return "ok";
			}
		}
		/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
		
		if ("text".equals(type)) {
			SplitSession session = splitSessionService.getOrCreateActiveSession(user);
			handleTextMessage(user, session, message.getText().getBody());
		} else if ("contacts".equals(type)) {
			SplitSession session = splitSessionService.getOrCreateActiveSession(user);
			handleContactsMessage(user, session, message);
		} else if("interactive".equals(message.getType()))
		{
			String buttonId = message.getInteractive()
                    .getButton_reply()
                    .getId();	
			System.out.println("Button iD:: " + buttonId);
			
			
			// handle the logic for the payment confirn by members
			if (buttonId != null && buttonId.startsWith("MARK_PAID_")) {

			    // Extract splitId from button
			    Long splitId = Long.parseLong(
			            buttonId.replace("MARK_PAID_", "")
			    );

			    // Fetch correct split session (NOT active session)
			    SplitSession splitSession =
			            splitSessionService.getSessionById(splitId);
			    
			    

			    // Mark participant paid
			    SplitParticipant participant = splitSessionService.markParticipantPaid(user, splitSession);

			    // Acknowledge member
			    messageService.sendMessage(
			            user.getPhoneNumber(),
			            "✅ Payment marked as completed. Thank you!"
			    );

			    // Notify creator
			    messageService.sendPaymentAcknowledgementToCreator(
			            splitSession.getCreator().getPhoneNumber(),
			            participant.getLocalName(),
			            splitSession.getPerPersonAmount()
			    );

			    return "ok";
			}
			
			SplitSession session = splitSessionService.getOrCreateActiveSession(user);
			handleInteractiveButoonsStates(user, session, buttonId);
		}
		return "ok";
	}

	private void handleTextMessage(User user, SplitSession session, String text) {

		switch (session.getState()) {

		case START:
			handleStartState(user, session, text);
			break;
		case MAIN_MENU:
			handleStartState(user, session, text);
			break;
		case AWAITING_NAME:
			saveUserName(user,session,text);
			break;
		case AWAITING_UPI:
		    saveUserUpi(user, session, text);
		    break;
		case AWAITING_CONTACTS:
			messageService.sendMessage(user.getPhoneNumber(), "Please send contact cards first.");
			break;
			
		case AWAITING_AMOUNT:
			handleAmountState(user, session, text);
			break;
		case AWAITING_NOTE_SEND:
			handleNoteSendingState(user,session,text);
			break;
		default:
			messageService.sendMessage(user.getPhoneNumber(), "Send HI to start new split.");
		}
	}

	private void handleStartState(User user, SplitSession session, String text) {

		if ("hi".equalsIgnoreCase(text)) {

			// here before calling set contact we can check if you want to set your name,
			// after we can add check to add upi id or something else
			if (Objects.isNull(user.getName())) {
				session.setState(SplitState.AWAITING_NAME);
	            splitSessionService.storeSplitSesssion(session);
	            messageService.sendMessage(
	    			    user.getPhoneNumber(),
	    			    "Hi from SplitChat 👋\r\n" +
	    			    "\r\n" +
	    			    "Before we continue, please tell us your full name so others can identify you in split requests."
	    			);
	            return;
			} 
			
			if (user.getUpiId() == null) {

	            session.setState(SplitState.AWAITING_UPI);
	            splitSessionService.storeSplitSesssion(session);

	            messageService.sendMessage(
	            	    user.getPhoneNumber(),
	            	    "🏦 Please enter your UPI ID so others can send payments directly to you.\n\n"
	            	    + "We only use it to generate secure UPI payment links.\n\n"
	            	    + "Example: user@upi"
	            	);
	            return;
	        }
			
			session.setState(SplitState.MAIN_MENU);
	        splitSessionService.storeSplitSesssion(session);

	        messageService.sendMainMenuButtons(user.getPhoneNumber(), user.getName());

		} else {
			messageService.sendMessage(user.getPhoneNumber(), "Send HI to begin.");
		}
	}
	

	private void saveUserName(User user, SplitSession session, String msg) {
		user.setName(msg);
		userService.patchUserDetails(user);
		session.setState(SplitState.AWAITING_UPI);
		splitSessionService.storeSplitSesssion(session);
		 messageService.sendMessage(
         	    user.getPhoneNumber(),
         	    "🏦 Please enter your UPI ID so others can send payments directly to you.\n\n"
         	    + "We only use it to generate secure UPI payment links.\n\n"
         	    + "Example: user@upi"
         	);
	}
	
	private void saveUserUpi(User user, SplitSession session, String upi) {

	    if (!upi.contains("@")) {
	        messageService.sendMessage(
	            user.getPhoneNumber(),
	            "❌ Invalid UPI ID.\nExample: kapil@upi"
	        );
	        return;
	    }

	    user.setUpiId(upi);
	    userService.patchUserDetails(user);

	    session.setState(SplitState.MAIN_MENU);
	    splitSessionService.storeSplitSesssion(session);

	    messageService.sendMainMenuButtons(user.getPhoneNumber(), user.getName());
	}

	private void handleContactsMessage(User user, SplitSession session, WhatsAppWebhookDTO.Message message) {
		
		System.out.println("Handling Contacts");
		
		if (session.getState() != SplitState.AWAITING_CONTACTS) {
			messageService.sendMessage(user.getPhoneNumber(), "Send HI to start new split.");
			return;
		}

		var contacts = message.getContacts();
		
		if(contacts.size() > 5) {
			messageService.sendMessage(user.getPhoneNumber(), "⚠️ You can add a maximum of 5 split members (excluding yourself). \r\nThis limit helps us prevent spam and keep splits manageable.");
			return;
		}
		
		System.out.println("Contacts:: " + contacts);

		List<User> splitMembers = new ArrayList<>();
		
		for (var contact : contacts) {
		
			if(contact.getPhones() != null && !contact.getPhones().isEmpty())
			{
				String waId = contact.getPhones().get(0).getWa_id();
				String LocalName = contact.getName().getFormatted_name();
				User userObj = new User();
				userObj.setPhoneNumber(waId);
				userObj.setName(LocalName);
				splitMembers.add(userObj);
			}
		}
		
		splitMembers.stream().forEach(x -> System.out.println(x.getPhoneNumber()));
		System.out.println("Members List :: " + splitMembers.toString());
		
		//Send Contact List to Split Cretor Before Contact Confirm
		StringBuilder contactListMessage = new StringBuilder();
		contactListMessage.append("👥 Members Added:\n\n");

		for (int i = 0; i < splitMembers.size(); i++) {
		    User member = splitMembers.get(i);
		    contactListMessage.append(i + 1)
		            .append(". ")
		            .append(member.getName())
		            .append(" (")
		            .append(member.getPhoneNumber())
		            .append(")\n");
		}

		splitSessionService.addParticipants(session,splitMembers);
		session.setState(SplitState.AWAITING_CONTACTS_CONFIRM);
		splitSessionService.storeSplitSesssion(session);
		messageService.sendConfirmEditButtonsForContacts(user.getPhoneNumber(),contactListMessage.toString());
	}

	private void handleInteractiveButoonsStates(User user, SplitSession session, String buttonId) {
		switch (session.getState()) {
		case MAIN_MENU:
			handleMainMenuButtons(user,session,buttonId);
		case AWAITING_CONTACTS_CONFIRM:
			handleContactsAwaitingConfirmationState(user, session, buttonId);
			break;
		case AWAITING_AMOUNT_CONFIRM:
			handleAmountAwaitingConfirmationState(user,session,buttonId);
			break;
		case AWAITING_NOTE:
			handleNoteAwaitingState(user, session, buttonId);
			break;
		case AWAITING_NOTE_CONFIRM:
			handleNoteConfirmationState(user,session,buttonId);
			break;
		default:
			break;
		}
		
	}

	private void handleMainMenuButtons(User user, SplitSession session, String buttonId)
	{

		if ("START_SPLIT".equals(buttonId)) {

		    session.setState(SplitState.AWAITING_CONTACTS);
		    splitSessionService.storeSplitSesssion(session);

		    messageService.sendMessage(user.getPhoneNumber(),
					"Please send contact cards to add members (max 5).\n\n" + "How to send contact:\n"
							+ "1️⃣ Tap the attachment (📎) icon\n" + "2️⃣ Select 'Contact'\n"
							+ "3️⃣ Choose your friend and send\n\n" + "You can send multiple contacts at once.");

		} else if ("EDIT_UPI".equals(buttonId)) {

		    session.setState(SplitState.AWAITING_UPI);
		    splitSessionService.storeSplitSesssion(session);

		    messageService.sendMessage(user.getPhoneNumber(),
		        "🏦 Enter your new UPI ID.");

		} else if ("EDIT_NAME".equals(buttonId)) {

		    session.setState(SplitState.AWAITING_NAME);
		    splitSessionService.storeSplitSesssion(session);

		    messageService.sendMessage(user.getPhoneNumber(),
		        "✏️ Enter your new name.");
		} else {
			messageService.sendMessage(user.getPhoneNumber(), "Please Enter a valid Response and Wait for 5 mins to clear your active sessions");
		}
	}

	private void handleContactsAwaitingConfirmationState(User user, SplitSession session, String buttonId) {

		if ("CONFIRM_SPLIT".equals(buttonId)) {
			session.setState(SplitState.AWAITING_AMOUNT);
			splitSessionService.storeSplitSesssion(session);
			messageService.sendMessage(user.getPhoneNumber(), "Please Enter split amount");
		} else if("EDIT_SPLIT".equals(buttonId)){
			session.setState(SplitState.AWAITING_CONTACTS);
			splitSessionService.storeSplitSesssion(session);
			messageService.sendMessage(user.getPhoneNumber(), "Send contact cards to add members.");
		}
	}
	
	private void handleAmountState(User user, SplitSession session, String amount)
	{	
		
		  Integer totalAmount;
		  try {
		        totalAmount = Integer.parseInt(amount);
		    } catch (NumberFormatException e) {
		        messageService.sendMessage(
		                user.getPhoneNumber(),
		                "Please enter a valid numeric amount."
		        );
		        return;
		    }
		  if (totalAmount <= 0) {
		        messageService.sendMessage(
		                user.getPhoneNumber(),
		                "Amount must be greater than 0."
		        );
		        return;
		    }
		  
		  int participantCount =
				  splitSessionService.countParticipantBySession(session) + 1;
		  
		  int perPersonAmount = totalAmount/participantCount;
		  
		  session.setTotalAmount(totalAmount);
		  session.setPerPersonAmount(perPersonAmount);
		  session.setTotalSplitParticipant(participantCount);
		  session.setState(SplitState.AWAITING_AMOUNT_CONFIRM);
		  splitSessionService.storeSplitSesssion(session);
		  messageService.sendConfirmEditButtonsForAmount(user.getPhoneNumber(), totalAmount, perPersonAmount, participantCount);
	}
	
	private void handleAmountAwaitingConfirmationState(User user, SplitSession session, String buttonId)
	{
		if ("CONFIRM_FINAL_SPLIT".equals(buttonId)) {			
			session.setState(SplitState.AWAITING_NOTE);
			splitSessionService.storeSplitSesssion(session);
			messageService.sendAddNoteButton(user.getPhoneNumber());
			
		} else if("EDIT_AMOUNT".equals(buttonId)){
			session.setState(SplitState.AWAITING_AMOUNT);
			splitSessionService.storeSplitSesssion(session);
			messageService.sendMessage(user.getPhoneNumber(), "Please Enter split amount");
		}
	}
	
	
	
private void handleNoteSendingState(User user, SplitSession session, String text) {
		session.setNote(text);
		session.setState(SplitState.AWAITING_NOTE_CONFIRM);
		splitSessionService.storeSplitSesssion(session);
		messageService.sendConfirmNoteButtons(user.getPhoneNumber(), text);
	}
	
	
	private void handleNoteAwaitingState(User user, SplitSession session, String buttonId) {
		
		if("ADD_NOTE".equals(buttonId))
		{	
			session.setState(SplitState.AWAITING_NOTE_SEND);
			splitSessionService.storeSplitSesssion(session);
			messageService.sendMessage(
				    user.getPhoneNumber(),
				    "📝 Great! Please type the note for this split.\n\n"
				    + "Example:\n"
				    + "• Dinner at BBQ Nation\n"
				    + "• Goa Trip Expenses\n"
				    + "• Office Lunch\n\n"
				    + "Keep it short and clear."
				);
		} else {
			session.setState(SplitState.COMPLETED);
			session.setStatus(SplitStatus.COMPLETED);
			splitSessionService.storeSplitSesssion(session);
			consentService.initiateConsentFlow(session);
			messageService.sendSplitCreatedMessageCreator(user.getPhoneNumber(), session.getTotalAmount(), session.getPerPersonAmount(), session.getTotalSplitParticipant());
		}
		
	}
	
	private void handleNoteConfirmationState(User user, SplitSession session, String buttonId) {
		
		if("CONFIRM_NOTE".equals(buttonId))
		{	
			session.setState(SplitState.COMPLETED);
			session.setStatus(SplitStatus.COMPLETED);
			splitSessionService.storeSplitSesssion(session);
			consentService.initiateConsentFlow(session);
			messageService.sendSplitCreatedMessageCreator(user.getPhoneNumber(), session.getTotalAmount(), session.getPerPersonAmount(), session.getTotalSplitParticipant());
		} else {
			session.setState(SplitState.AWAITING_NOTE_CONFIRM);
			splitSessionService.storeSplitSesssion(session);
			messageService.sendMessage(
				    user.getPhoneNumber(),
				    "📝 Great! Please Retype the note for this split.\n\n"
				    + "Example:\n"
				    + "• Dinner at BBQ Nation\n"
				    + "• Goa Trip Expenses\n"
				    + "• Office Lunch\n\n"
				    + "Keep it short and clear."
				);
		}
		
	}
	
	@Override
	public String redirectToUpi(Long splitId)
	{
	    SplitSession session = splitSessionService.getSessionById(splitId);
	    
	    String note = session.getNote();
	    String transactionNote = (note != null && !note.trim().isEmpty())
	            ? note
	            : "Split Payment";
	    
	    String upiLink = "upi://pay?pa="
	            + session.getCreator().getUpiId()
	            + "&am=" + session.getPerPersonAmount()
	            + "&cu=INR"
	            + "&tn=" + transactionNote.replace(" ", "%20");
	    return upiLink;

	}

}
