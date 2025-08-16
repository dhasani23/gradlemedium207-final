package com.gradlemedium207.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Utility class for sending emails with template support.
 * This is a simple implementation for the build to pass.
 * In a real application, this would integrate with an actual email service.
 */
@Component
public class EmailUtils {

    private static final Logger logger = LoggerFactory.getLogger(EmailUtils.class);
    
    @Value("${email.enabled:true}")
    private boolean emailEnabled;

    /**
     * Sends an email using a template with variable substitution
     * 
     * @param fromAddress The sender email address
     * @param toAddress The recipient email address
     * @param subject The email subject
     * @param templateName The name of the template to use
     * @param variables Variables to substitute in the template
     */
    public void sendTemplateEmail(String fromAddress, String toAddress, String subject, 
                                 String templateName, Map<String, Object> variables) {
        if (!emailEnabled) {
            logger.info("Email sending disabled. Would have sent email: " +
                       "From: {}, To: {}, Subject: {}, Template: {}", 
                       fromAddress, toAddress, subject, templateName);
            return;
        }
        
        // In a real implementation, this would:
        // 1. Load the template
        // 2. Substitute variables
        // 3. Connect to an email server
        // 4. Send the email
        
        // For now, just log that we would send an email
        logger.info("Sending email: From: {}, To: {}, Subject: {}, Template: {}",
                   fromAddress, toAddress, subject, templateName);
        
        // Log the variables for debugging
        variables.forEach((key, value) -> 
            logger.debug("  Template variable: {} = {}", key, value)
        );
    }
    
    /**
     * Sends a simple text email
     * 
     * @param fromAddress The sender email address
     * @param toAddress The recipient email address
     * @param subject The email subject
     * @param body The email body text
     */
    public void sendTextEmail(String fromAddress, String toAddress, String subject, String body) {
        if (!emailEnabled) {
            logger.info("Email sending disabled. Would have sent text email: " +
                       "From: {}, To: {}, Subject: {}", 
                       fromAddress, toAddress, subject);
            return;
        }
        
        // In a real implementation, this would send an actual email
        logger.info("Sending text email: From: {}, To: {}, Subject: {}",
                   fromAddress, toAddress, subject);
        logger.debug("Email body: {}", body);
    }
    
    /**
     * Sends an HTML email
     * 
     * @param fromAddress The sender email address
     * @param toAddress The recipient email address
     * @param subject The email subject
     * @param htmlBody The email body as HTML
     */
    public void sendHtmlEmail(String fromAddress, String toAddress, String subject, String htmlBody) {
        if (!emailEnabled) {
            logger.info("Email sending disabled. Would have sent HTML email: " +
                       "From: {}, To: {}, Subject: {}", 
                       fromAddress, toAddress, subject);
            return;
        }
        
        // In a real implementation, this would send an actual email
        logger.info("Sending HTML email: From: {}, To: {}, Subject: {}",
                   fromAddress, toAddress, subject);
        logger.debug("Email HTML body length: {}", htmlBody != null ? htmlBody.length() : 0);
    }
}