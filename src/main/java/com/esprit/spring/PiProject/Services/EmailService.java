package com.esprit.spring.PiProject.Services;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendApplicationAcceptedEmail(String toEmail, String userName, String offerTitle , String ZoomLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Application Accepted - " + offerTitle);
            message.setText("Dear " + userName + ",\n\n" +
                    "Congratulations! Your application for the offer '" + offerTitle + "' has been accepted.\n\n" +
                    "We have scheduled a Zoom meeting for further discussions. Please find the meeting link below:\n\n" +
                     "\n\n" +
                    "Best regards,\nYour Company" +  "Please find the Zoom meeting link for your interview below:\n" +
                    ZoomLink + "\n\n" +
                    "Best regards,\n" +
                    "The Team");

            mailSender.send(message);
            System.out.println("Email with Zoom link sent successfully to: " + toEmail);
        } catch (MailException e) {
            e.printStackTrace();
            System.err.println("Error sending email: " + e.getMessage());
        }
    }
}
//mailing
