package in.stonedelivery.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailNotificationService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.notifications.email-enabled:false}")
    private boolean emailEnabled;

    @Value("${app.notifications.from-email:onboarding@resend.dev}")
    private String senderEmail;

    @Value("${app.notifications.test-mode:true}")
    private boolean testMode;

    @Value("${app.notifications.test-recipient:delivered@resend.dev}")
    private String testRecipient;

    public EmailNotificationService(
            ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public boolean sendOrderCreatedNotification(
            String customerEmail,
            String orderId,
            String totalPrice,
            String currency,
            String status) {

        String subject = "Your fencing stone order has been received";

        String body = """
                Hello,

                Your fencing stone order has been received.

                Order ID: %s
                Total: %s %s
                Order status: %s

                Please confirm the final price and delivery arrangements
                with Hemanth Fencing Stones.

                Thank you,
                Hemanth Fencing Stones
                """.formatted(orderId, currency, totalPrice, status);

        return sendEmail(customerEmail, subject, body);
    }

    public boolean sendOrderStatusChangedNotification(
            String customerEmail,
            String orderId,
            String status) {

        String subject = "Your fencing stone order status has changed";

        String body = """
                Hello,

                Your fencing stone order status has changed.

                Order ID: %s
                New status: %s

                Thank you,
                Hemanth Fencing Stones
                """.formatted(orderId, status);

        return sendEmail(customerEmail, subject, body);
    }

    private boolean sendEmail(
            String customerEmail,
            String subject,
            String body) {

        if (!emailEnabled) {
            logger.info("Email sending is disabled. Notification logged only.");
            return false;
        }

        if (senderEmail == null || senderEmail.isBlank()) {
            throw new IllegalStateException(
                    "Email sender address is not configured.");
        }

        String destination = testMode ? testRecipient : customerEmail;

        if (destination == null
                || destination.isBlank()
                || "unknown".equalsIgnoreCase(destination)) {
            throw new IllegalStateException(
                    "Email recipient address is missing.");
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();

        if (mailSender == null) {
            throw new IllegalStateException(
                    "Mail sender unavailable. Check SMTP configuration.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(destination);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);

        logger.info(
                "Email sent through SMTP. Test mode: {}. Recipient: {}",
                testMode, destination);

        return true;
    }
}