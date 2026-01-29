package com.sendMail.dto;

import java.util.List;

public class EmailResponse {
    
    private int successCount;
    private List<String> failedEmails;

    public EmailResponse(int successCount, List<String> failedEmails) {
        this.successCount = successCount;
        this.failedEmails = failedEmails;
    }

    // Getters and Setters
    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public List<String> getFailedEmails() {
        return failedEmails;
    }

    public void setFailedEmails(List<String> failedEmails) {
        this.failedEmails = failedEmails;
    }
}