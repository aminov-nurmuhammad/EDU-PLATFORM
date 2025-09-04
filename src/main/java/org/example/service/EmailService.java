package org.example.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

@Service
public class EmailService {
    
    private final ConcurrentHashMap<String, List<String>> sentEmails = new ConcurrentHashMap<>();
    
    public void sendWelcomeEmail(String email, String firstName) {
        String subject = "Welcome to EDU-PLATFORM!";
        String body = String.format("""
            Dear %s,
            
            Welcome to EDU-PLATFORM! We're excited to have you on board.
            
            You can now:
            - Browse our course catalog
            - Enroll in courses
            - Track your learning progress
            - Connect with other learners
            
            If you have any questions, feel free to contact our support team.
            
            Best regards,
            The EDU-PLATFORM Team
            """, firstName);
        
        sendEmail(email, subject, body);
    }
    
    public void sendCourseEnrollmentEmail(String email, String firstName, String courseTitle) {
        String subject = "Course Enrollment Confirmation";
        String body = String.format("""
            Dear %s,
            
            You have successfully enrolled in the course: %s
            
            You can now access all course materials and start learning immediately.
            
            Good luck with your studies!
            
            Best regards,
            The EDU-PLATFORM Team
            """, firstName, courseTitle);
        
        sendEmail(email, subject, body);
    }
    
    public void sendPasswordResetEmail(String email, String resetToken) {
        String subject = "Password Reset Request";
        String body = String.format("""
            Dear User,
            
            You have requested a password reset for your EDU-PLATFORM account.
            
            Your reset token is: %s
            
            Please use this token to reset your password. If you didn't request this reset, please ignore this email.
            
            Best regards,
            The EDU-PLATFORM Team
            """, resetToken);
        
        sendEmail(email, subject, body);
    }
    
    public void sendCourseCompletionEmail(String email, String firstName, String courseTitle) {
        String subject = "Course Completion Certificate";
        String body = String.format("""
            Dear %s,
            
            Congratulations! You have successfully completed the course: %s
            
            You can now download your completion certificate from your dashboard.
            
            Keep up the great work and continue learning!
            
            Best regards,
            The EDU-PLATFORM Team
            """, firstName, courseTitle);
        
        sendEmail(email, subject, body);
    }
    
    public void sendPaymentConfirmationEmail(String email, String firstName, String courseTitle, String amount) {
        String subject = "Payment Confirmation";
        String body = String.format("""
            Dear %s,
            
            Thank you for your purchase! Your payment has been confirmed.
            
            Course: %s
            Amount: %s
            
            You now have full access to this course. Happy learning!
            
            Best regards,
            The EDU-PLATFORM Team
            """, firstName, courseTitle, amount);
        
        sendEmail(email, subject, body);
    }
    
    private void sendEmail(String email, String subject, String body) {
        sentEmails.computeIfAbsent(email, k -> new ArrayList<>()).add(subject + ": " + body);
        
        System.out.println("Email sent to " + email);
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + body);
        System.out.println("---");
    }
    
    public List<String> getSentEmails(String email) {
        return sentEmails.getOrDefault(email, new ArrayList<>());
    }
    
    public void clearSentEmails(String email) {
        sentEmails.remove(email);
    }
    
    public boolean hasEmailBeenSent(String email, String subject) {
        List<String> emails = sentEmails.get(email);
        if (emails == null) return false;
        
        return emails.stream().anyMatch(emailContent -> emailContent.startsWith(subject));
    }
}
