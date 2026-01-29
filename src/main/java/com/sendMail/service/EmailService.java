package com.sendMail.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.sendMail.dto.EmailResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    private static final String SUBJECT = "Application for Java Developer Position";
    
    private static final String BODY = "Dear Hiring Manager,\r\n\r\n"
            + "I hope this email finds you well.\r\n\r\n"
            + "I am writing to apply for the Java Developer position at your company. "
            + "I am very interested in this opportunity and believe my skills and experience align well with the role.\r\n\r\n"
            + "Please find my resume attached for your review.\r\n\r\n"
            + "Thank you for your time and consideration.\r\n\r\n"
            + "Warm regards,\r\n"
            + "[Your Name]";
    
    private static final String ATTACHMENT_PATH =
            "D:/Tushar/Personal/Tushar_Jaiwal.pdf";

    public EmailResponse sendEmails(List<String> recipients) {
        logger.info("Starting to send emails to {} recipients", recipients.size());
        
        int successCount = 0;
        List<String> failedEmails = new ArrayList<>();
        
        // Process each email
        for (String recipient : recipients) {
            boolean sent = sendWithRetry(recipient, 3);
            
            if (sent) {
                successCount++;
                logger.info("Email sent successfully to: {}", recipient);
            } else {
                failedEmails.add(recipient);
                logger.error("Failed to send email to: {}", recipient);
            }
            
            // Small delay to avoid overwhelming mail server
            try {
                Thread.sleep(1000); // 1 second delay
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        logger.info("Email sending completed. Success: {}, Failed: {}", successCount, failedEmails.size());
        
        return new EmailResponse(successCount, failedEmails);
    }

    /**
     * Send single email with retry mechanism
     */
    private boolean sendWithRetry(String recipient, int maxRetries) {
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                sendSingleEmail(recipient);
                return true; // Success
            } catch (Exception e) {
                logger.warn("Attempt {}/{} failed for {}: {}", attempt, maxRetries, recipient, e.getMessage());
                
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(1000 * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        return false; // Failed after all retries
    }

    /**
     * Send email to single recipient
     */
    private void sendSingleEmail(String recipient) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(recipient);
        helper.setSubject(SUBJECT);
        helper.setText(BODY, false);
        File file = new File(ATTACHMENT_PATH);
        if (file.exists()) {
            FileSystemResource fileResource = new FileSystemResource(file);
            helper.addAttachment(file.getName(), fileResource);
        }

        mailSender.send(message);
    }
}