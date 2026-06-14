package com.example.splitchat.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.splitchat.enums.ConsentStatus;
import com.example.splitchat.model.entity.SplitConsent;
import com.example.splitchat.model.entity.SplitParticipant;
import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;
import com.example.splitchat.repository.SplitConsentRepository;
import com.example.splitchat.repository.SplitParticipantRepository;

import jakarta.transaction.Transactional;

@Service
public class ConsentServiceImpl implements ConsentService{
	
	@Autowired
	private SplitConsentRepository splitConsentRepository;

	@Autowired
    private SplitParticipantRepository participantRepository;

	@Autowired
	private SendMessageService messageService;
	
	
	@Override
	public Boolean isPendingConsentReply(User user) {
		return null;
		
	}

	@Override
	public void handleConsentButton(User user, Boolean isAccepted) {
		SplitConsent consent = splitConsentRepository
	            .findByParticipantAndStatus(user, ConsentStatus.PENDING)
	            .orElse(null);
		
	    if (consent == null) return;
	    
	    SplitSession session = consent.getSplitSession();
        
		SplitParticipant participant = session.getParticipants().stream()
				.filter(p -> p.getMember().getId().equals(user.getId())).findFirst().orElse(null);
		
		if (Boolean.TRUE.equals(isAccepted)) {

			consent.setStatus(ConsentStatus.APPROVED);
			splitConsentRepository.save(consent);

			// send msg to split participants
			messageService.sendSplitCreatedMessageMembers(user.getPhoneNumber(),session.getId(), session.getCreator().getName(),
					session.getCreator().getPhoneNumber(), session.getCreator().getUpiId(),
					session.getPerPersonAmount(), session.getNote());

			// send msg to creator that this user has seen seen your request
			messageService.sendMessage(session.getCreator().getPhoneNumber(), "✅ " + participant.getLocalName() + "("
					+ user.getPhoneNumber() + ") " + " accepted your split request.");

		} else if (Boolean.FALSE.equals(isAccepted)) {

			consent.setStatus(ConsentStatus.REJECTED);
			splitConsentRepository.save(consent);

			messageService.sendMessage(user.getPhoneNumber(), "You have declined the split request.");

			messageService.sendMessage(session.getCreator().getPhoneNumber(), "❌ " + participant.getLocalName() + "("
					+ user.getPhoneNumber() + ") " + " declined your split request.");
		} else {
			return;
		}

	}
	
	
	@Override
	@Transactional
	public void initiateConsentFlow(SplitSession session) {

	    System.out.println("=========================================");
	    System.out.println("🚀 Initiating Consent Flow");
	    System.out.println("Session ID: " + session.getId());
	    System.out.println("Creator: " + session.getCreator().getPhoneNumber());
	    System.out.println("Total Amount: " + session.getTotalAmount());
	    System.out.println("Per Person Amount: " + session.getPerPersonAmount());
	    System.out.println("=========================================");

	    List<SplitParticipant> participants =
	            participantRepository.findBySplitSession(session);

	    System.out.println("Participants fetched: " + participants.size());

	    for (SplitParticipant participant : participants) {

	        System.out.println("-----------------------------------------");

	        User member = participant.getMember();

	        System.out.println("Participant ID: " + participant.getId());
	        System.out.println("Member Entity: " + member);
	        System.out.println("Member ID: " + member.getId());
	        System.out.println("Member Phone: " + member.getPhoneNumber());

	        // Check existing consent
	        boolean alreadyExists =
	                splitConsentRepository
	                        .findBySplitSessionAndParticipant(session, member)
	                        .isPresent();

	        System.out.println("Consent already exists? " + alreadyExists);

	        if (alreadyExists) {
	            System.out.println("⏭ Skipping participant (consent already exists)");
	            continue;
	        }

	        // Create consent
	        SplitConsent consent = new SplitConsent();
	        consent.setSplitSession(session);
	        consent.setParticipant(member);
	        consent.setStatus(ConsentStatus.PENDING);

	        splitConsentRepository.save(consent);

	        System.out.println("✅ Consent saved with ID: " + consent.getId());
	        System.out.println("Consent Status: " + consent.getStatus());

	        // Send template
	        System.out.println("📩 Sending consent template to: " + member.getPhoneNumber());
	        
	        
	        messageService.sendConsentTemplate(
	        	    member.getPhoneNumber(),
	        	    session.getCreator().getName() != null 
	        	        ? session.getCreator().getName()
	        	        : session.getCreator().getPhoneNumber(),
	        	    session.getCreator().getPhoneNumber()
	        );

	        System.out.println("📨 Template request triggered.");
	    }

	    System.out.println("=========================================");
	    System.out.println("✅ Consent Flow Completed for Session ID: " + session.getId());
	    System.out.println("=========================================");
	}

	
//	@Override
//	public void initiateConsentFlow(SplitSession session) {
//		List<SplitParticipant> participants =
//                participantRepository.findBySplitSession(session);
//		
//		
//
//        for (SplitParticipant participant : participants) {
//        	
////        	System.out.println("participant :: " + participant);
//            User member = participant.getMember();
//            System.out.println("member :: " + member);
////            System.out.println("member phone no :: " + member.getPhoneNumber());
//
//            	// 🔥 Avoid duplicate consent rows
//            boolean alreadyExists =
//            		splitConsentRepository
//                            .findBySplitSessionAndParticipant(session, member)
//                            .isPresent();
//
//            if (alreadyExists) {
//                continue;
//            }
//
//            // Create consent record
//            SplitConsent consent = new SplitConsent();
//            consent.setSplitSession(session);
//            consent.setParticipant(member);
//            consent.setStatus(ConsentStatus.PENDING);
//
//            splitConsentRepository.save(consent);
//
//            // Send template message
//            messageService.sendConsentTemplate(
//                    member.getPhoneNumber(),
//                    session.getCreator().getName() != null
//                            ? session.getCreator().getName()
//                            : session.getCreator().getPhoneNumber(),
//                    session.getPerPersonAmount()
//            );
//        }
    
//	}
}
