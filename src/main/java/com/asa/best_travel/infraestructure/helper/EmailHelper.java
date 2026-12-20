package com.asa.best_travel.infraestructure.helper;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@Slf4j
public class EmailHelper {

    private final JavaMailSender mailSender;

    private final Path TEMPLATE_PATH = Path.of("src/main/resources/email/email_template.html");

    public void sendMail(String to, String name, String product) {

        MimeMessage message = mailSender.createMimeMessage();
        String htmlContent = this.readHTMLTemplate(name, product);

        try {

            message.setFrom(new InternetAddress("asolorzanoaguilar.30@icloud.com"));
            message.setRecipients(MimeMessage.RecipientType.TO, to);
            message.setContent(htmlContent, MediaType.TEXT_HTML_VALUE);
            mailSender.send(message);
        }
        catch (MessagingException exception) {
            log.error("Error to Send mail", exception);
        }

    }

    private String readHTMLTemplate(String name, String product) {

        try(var lines = Files.lines(TEMPLATE_PATH)) {

            var html = lines.collect(Collectors.joining());

            return html.replace("{name}", name).replace("{product}", product);
        } catch (IOException e) {
            log.error("Cant read html template", e);
            throw new RuntimeException();
        }
    }

}
