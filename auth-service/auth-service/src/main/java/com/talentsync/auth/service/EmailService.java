package com.talentsync.auth.service;

import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
public class EmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.mail.sender-name}")
    private String senderName;

    @Value("${app.mail.enabled:true}")
    private boolean mailEnabled;

    public EmailService(JavaMailSender mailSender) {

        this.mailSender = mailSender;
    }

    @Async("emailTaskExecutor")
    public void sendRegistrationEmail(
            String email,
            String fullName,
            String role) {

        if (!mailEnabled) {
            return;
        }

        if (!"CANDIDATE".equals(role)
                && !"RECRUITER".equals(role)) {
            return;
        }

        try {

            MimeMessage message =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message, false, "UTF-8");

            helper.setFrom(senderEmail, senderName);
            helper.setTo(email);

            helper.setSubject(
                    "Registration Successful - TalentSync");

            helper.setText(
                    buildRegistrationTemplate(
                            fullName, role),
                    true);

            mailSender.send(message);

            logger.info(
                    "Registration email sent successfully for role: {}",
                    role);

        } catch (Exception e) {

            logger.warn(
                    "Registration email delivery failed: {}",
                    e.getClass().getSimpleName());
        }
    }

    private String buildRegistrationTemplate(
            String fullName,
            String role) {

        String safeName =
                HtmlUtils.htmlEscape(fullName);

        String roleMessage;

        if ("RECRUITER".equals(role)) {

            roleMessage = """
                    You can now publish job openings,
                    manage candidate applications,
                    shortlist applicants and schedule
                    recruitment interviews.
                    """;

        } else {

            roleMessage = """
                    You can now explore job opportunities,
                    apply for your preferred positions
                    and track your application status.
                    """;
        }

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:20px;
                background-color:#f1f5f9;
                font-family:Arial,sans-serif;">

                <div style="max-width:600px;margin:auto;
                background-color:#ffffff;
                border-radius:12px;overflow:hidden;
                border:1px solid #e2e8f0;">

                <div style="background-color:#0f172a;
                color:white;padding:30px;text-align:center;">

                <h1 style="margin:0;">TalentSync</h1>

                <p>Global Recruitment</p>

                </div>

                <div style="padding:30px;color:#334155;">

                <h2 style="color:#16a34a;">
                Registration Successful!
                </h2>

                <p>Dear <strong>%s</strong>,</p>

                <p>
                Congratulations! Your account has been
                successfully registered with TalentSync
                Global Recruitment.
                </p>

                <div style="background-color:#f8fafc;
                padding:20px;border-radius:8px;
                border:1px solid #e2e8f0;">

                <h3>Account Details</h3>

                <p><strong>Name:</strong> %s</p>

                <p><strong>Role:</strong> %s</p>

                <p><strong>Status:</strong>
                <span style="color:#16a34a;">
                Successfully Registered
                </span></p>

                </div>

                <p>%s</p>

                <p>
                Thank you for choosing TalentSync.
                We look forward to supporting your
                recruitment journey.
                </p>

                <p>Best Regards,<br>
                <strong>TalentSync Global Recruitment Team</strong>
                </p>

                </div>

                <div style="background-color:#0f172a;
                color:#cbd5e1;padding:20px;
                text-align:center;font-size:12px;">

                <p>This is an automated email.</p>
                <p>Please do not reply to this message.</p>
                <p>TalentSync Global Recruitment</p>

                </div>

                </div>
                </body>
                </html>
                """.formatted(
                        safeName,
                        safeName,
                        role,
                        roleMessage);
    }
}