package tn.esprit.reclamationservice.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tn.esprit.reclamationservice.Repository.UserRepository;

@Service
public class MailSendService {
	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	UserRepository userRepository;
	
	@Async
	public void sendEmail(String toEmail,String body,String subject) {
			SimpleMailMessage message = new SimpleMailMessage();

			message.setFrom("Internify <yassinehemedi2@gmail.com>");
			message.setTo(toEmail);
			message.setText(body);
			message.setSubject(subject);

			mailSender.send(message);
			System.out.println("Mail Send ...");
			}







}