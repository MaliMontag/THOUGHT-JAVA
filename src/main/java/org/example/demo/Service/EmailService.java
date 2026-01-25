package org.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    // הפונקציה לשליחת מייל אישור הרשמה
    public void sendRegistrationConfirmation(String toEmail, String userName) {

        SimpleMailMessage message = new SimpleMailMessage();

        // הגדרת המייל של השולח (צריך להתאים ל-spring.mail.username)
        message.setFrom("dvorimon@gmail.com");

        // הגדרת המייל של הנמען
        message.setTo(toEmail);

        // נושא המייל
        message.setSubject("ברוך הבא ל'רגע של שכל'!");

        // תוכן המייל
        String text = "שלום " + userName + ",\n\n"
                + "תודה שנרשמת לאתר 'רגע של שכל' – הבית להגיגים שלך.\n"
                + "אנו שמחים לראותך בקהילה שלנו. התחל לשתף את ההארות שלך!\n\n"
                + "בברכה,\n"
                + "צוות 'רגע של שכל'";

        message.setText(text);

        try {
            mailSender.send(message);
            System.out.println("Registration email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("Error sending email to " + toEmail + ": " + e.getMessage());
            // ניתן להוסיף כאן לוגיקת טיפול בשגיאות
        }
    }
}
