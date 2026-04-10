package com.apimonitor.service;

import com.apimonitor.model.MonitoredEndpoint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final JavaMailSender mailSender;

    public void sendDownAlert(MonitoredEndpoint endpoint, String errorMessage) {
        String userEmail = endpoint.getUser().getEmail();
        String subject = "🔴 DOWN: " + endpoint.getName() + " is not responding";
        String body = String.format("""
                Hello %s,

                Your endpoint is DOWN:

                Name:  %s
                URL:   %s
                Error: %s
                Time:  %s

                We will notify you when it recovers.

                — API Monitor
                """,
                endpoint.getUser().getName(),
                endpoint.getName(),
                endpoint.getUrl(),
                errorMessage != null ? errorMessage : "No response",
                java.time.LocalDateTime.now()
        );

        sendEmail(userEmail, subject, body);
        log.info("DOWN alert sent to {} for endpoint {}", userEmail, endpoint.getName());
    }

    public void sendRecoveryAlert(MonitoredEndpoint endpoint) {
        String userEmail = endpoint.getUser().getEmail();
        String subject = "🟢 RECOVERED: " + endpoint.getName() + " is back up";
        String body = String.format("""
                Hello %s,

                Great news! Your endpoint has recovered:

                Name: %s
                URL:  %s
                Time: %s

                — API Monitor
                """,
                endpoint.getUser().getName(),
                endpoint.getName(),
                endpoint.getUrl(),
                java.time.LocalDateTime.now()
        );

        sendEmail(userEmail, subject, body);
        log.info("RECOVERY alert sent to {} for endpoint {}", userEmail, endpoint.getName());
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}