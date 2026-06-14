package com.example.splitchat.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.splitchat.enums.PaymentStatus;
import com.example.splitchat.enums.SplitState;
import com.example.splitchat.enums.SplitStatus;
import com.example.splitchat.model.entity.SplitParticipant;
import com.example.splitchat.model.entity.SplitSession;
import com.example.splitchat.model.entity.User;
import com.example.splitchat.repository.SplitParticipantRepository;
import com.example.splitchat.repository.SplitSessionRepository;

@Service
public class SplitServiceImpl implements SplitService {
	
	@Autowired
	private SplitSessionRepository splitSessionRepository;
	
	@Autowired
	private SplitParticipantRepository splitParticipantRepository;
	
	@Autowired
	private UserService userService;
	
	@Override
	public SplitSession getOrCreateActiveSession(User user)
	{
		Optional<SplitSession> activeSession =
                splitSessionRepository.findByCreatorAndStatus(
                        user,
                        SplitStatus.ACTIVE
                );

        
        if (activeSession.isPresent()) {
        	
        	SplitSession session = activeSession.get();
        	if (isSessionExpired(session)) {

                session.setStatus(SplitStatus.CANCELLED);
                session.setState(SplitState.CANCELLED);
                splitSessionRepository.save(session);
                return createNewSession(user);
            }
        	return session;
        }
        return createNewSession(user);
	}
	
	private boolean isSessionExpired(SplitSession session) {

	    LocalDateTime lastUpdated = session.getUpdatedAt();

	    return lastUpdated.isBefore(
	            LocalDateTime.now().minusMinutes(5)
	    );
	}
	
	@Override
    public SplitSession createNewSession(User user) {

        SplitSession session = SplitSession.builder()
                .creator(user)
                .state(SplitState.START)
                .status(SplitStatus.ACTIVE)
                .build();

        return splitSessionRepository.save(session);
    }

	@Override
	public SplitSession storeSplitSesssion(SplitSession session)
	{
		return splitSessionRepository.save(session);
	}
	
	@Override
	public void addParticipants(SplitSession session, List<User> splitMembers) {
		for (User memberInput : splitMembers) {

			if (session.getCreator().getPhoneNumber().equals(memberInput.getPhoneNumber())) {
				continue;
			}

			// Always fetch or create properly
	        User member = userService
	                .createUser(memberInput);

	        // Prevent duplicate participant
	        boolean exists = splitParticipantRepository
	                .findBySplitSessionAndMember(session, member)
	                .isPresent();

	        if (exists) {
	            continue;
	        }

	        SplitParticipant participant = SplitParticipant.builder()
	                .splitSession(session)
	                .member(member)
	                .paymentStatus(PaymentStatus.PENDING)
	                .localName(memberInput.getName())
	                .build();

			splitParticipantRepository.save(participant);
		}
	}
	
	@Override
	public int countParticipantBySession(SplitSession session)
	{
		Optional<Integer> participantcount =  splitParticipantRepository.countBySplitSession(session);
		return participantcount.get();
	}
	
	@Override
	public SplitSession getSessionById(Long id)
	{
		return splitSessionRepository.findById(id).get();
	}

	@Override
	public SplitParticipant markParticipantPaid(User user, SplitSession session) {
		
		System.out.println("Session ID: " + session.getId());
		System.out.println("User ID: " + user.getId());
		
		SplitParticipant participant =
	            splitParticipantRepository
	                .findBySplitSessionAndMember(session, user)
	                .orElseThrow(() ->
	                    new RuntimeException("Participant not found"));
		if (participant.getPaymentStatus() == PaymentStatus.PAID) {
	        return participant;
	    }
	    participant.setPaymentStatus(PaymentStatus.PAID);
	    splitParticipantRepository.save(participant);
	    return participant;
	}
}
