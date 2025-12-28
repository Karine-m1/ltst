package com.example.demo.Services;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

import com.example.demo.entities.ForgotPasswordToken;

import jakarta.mail.MessagingException;

@Service
public class ForgotPasswordService {
    
	@Autowired
    EmailService emailService;
	
    private final int MINUTES = 10;
	
	public String generateToken() {
		return UUID.randomUUID().toString();
	}
	
	public LocalDateTime expireTimeRange() {
		return LocalDateTime.now().plusMinutes(MINUTES);
	}
	
	public void sendEmail(String to, String subject, String emailLink) throws MessagingException, UnsupportedEncodingException {

		
		SimpleMailMessage mailMessage = new SimpleMailMessage();
	     mailMessage.setTo(to);
	     mailMessage.setSubject(subject);
	     mailMessage.setText("To reset your password, please click here : "
	             +emailLink);
	     emailService.sendEmail(mailMessage);

	}
	
	public boolean isExpired (ForgotPasswordToken forgotPasswordToken) {
		return LocalDateTime.now().isAfter(forgotPasswordToken.getExpireTime());
	}
	
	public String checkValidity (ForgotPasswordToken forgotPasswordToken) {
		
		if (forgotPasswordToken == null) {
			
			return "Invalid Token";
		}
		
		else if (forgotPasswordToken.isUsed()) {
			return ("the token is already used");
		}
		
		else if (isExpired(forgotPasswordToken)) {
			return ("the token is expired");
		}
		else {
			return "success";
		}
	}
}

