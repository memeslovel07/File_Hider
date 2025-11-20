package service;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class SendOTPService {

    // Reads credentials from environment variables for security.
    // Set EMAIL_USERNAME and EMAIL_PASSWORD (use an App Password here).
    private static final String SMTP_USER = System.getenv("EMAIL_USERNAME"); 
    private static final String SMTP_PASS = System.getenv("EMAIL_PASSWORD");

    public static void sendOTP(String toEmail, String genOTP) {
        if (SMTP_USER == null || SMTP_PASS == null) {
            System.err.println("SMTP credentials not set. Please set EMAIL_USERNAME and EMAIL_PASSWORD env vars.");
            return;
        }

        String from = SMTP_USER.trim();
        String to = toEmail.trim();

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // use STARTTLS
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        // Optional: to avoid some SSL hostname issues
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, SMTP_PASS);
            }
        });

        session.setDebug(true); // you can disable in production

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            message.setSubject("File Enc - OTP");
            message.setText("Your One Time Password for File Enc app is: " + genOTP);

            Transport.send(message);
            System.out.println("Sent message successfully to " + to);
        } catch (MessagingException mex) {
            mex.printStackTrace(); // will show the SMTP auth error if still failing
        }
    }
}
