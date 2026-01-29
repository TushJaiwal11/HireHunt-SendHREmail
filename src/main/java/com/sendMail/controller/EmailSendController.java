package com.sendMail.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sendMail.dto.EmailResponse;
import com.sendMail.service.EmailService;

import java.util.List;

@RestController
@RequestMapping("/api/email")
public class EmailSendController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<EmailResponse> sendEmails(@RequestParam  List<String> recipients) {
        try {
            EmailResponse response = emailService.sendEmails(recipients);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}