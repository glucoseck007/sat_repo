package co.fm.common.notification.service;

import co.fm.common.framework.util.FileUtil;
import co.fm.common.notification.constants.MailStatus;
import co.fm.common.notification.constants.MailSubject;
import co.fm.common.notification.constants.TemplateMail;
import co.fm.common.notification.dto.email.Attachment;
import co.fm.common.notification.dto.email.Email;
import co.fm.common.notification.dto.email.Mailer;
import co.fm.common.notification.util.ThymeleafEngine;
import com.mailgun.api.v3.MailgunMessagesApi;
import com.mailgun.model.message.Message;
import com.mailgun.model.message.MessageResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailService {

    MailgunMessagesApi mailgunMessagesApi;
    ThymeleafEngine thymeleafEngine;

    @NonFinal
    @Value("${mailgun.domain}")
    String domain;

    @NonFinal
    @Value("${mailgun.from}")
    String fromEmail;

    @NonFinal
    @Value("${mailgun.name}")
    String fromName;

    private MessageResponse sendInternal(Email email) {
        Message.MessageBuilder messageBuilder = Message.builder()
                .from(StringUtils.isNotBlank(fromName) ? fromName + " <" + fromEmail + ">" : fromEmail)
                .subject(email.getSubject());

        if (email.getTo() != null && !email.getTo().isEmpty()) {
            messageBuilder.to(email.getTo().stream().map(Mailer::getEmail).toList());
        } else {
            log.error("No recipients specified in 'to' field");
            return null;
        }

        if (email.getCc() != null && !email.getCc().isEmpty()) {
            messageBuilder.cc(email.getCc().stream().map(Mailer::getEmail).toList());
        }

        if (email.getBcc() != null && !email.getBcc().isEmpty()) {
            messageBuilder.bcc(email.getBcc().stream().map(Mailer::getEmail).toList());
        }

        if (email.getTextPart() != null) {
            messageBuilder.text(email.getTextPart());
        }

        if (email.getHtmlPart() != null) {
            messageBuilder.html(email.getHtmlPart());
        }

        if (email.getAttachments() != null) {
            email.getAttachments().forEach(attachment -> {
                try {
                    File file = FileUtil.decodeBase64ToFile(attachment.getBase64Content(), attachment.getFileName());
                    messageBuilder.attachment(file);
                } catch (IOException e) {
                    log.error("Error decoding attachment: {}", e.getMessage());
                }
            });
        }

        Message message = messageBuilder.build();

        try {
            log.debug("Sending email to: {}", email.getTo());
            MessageResponse response = mailgunMessagesApi.sendMessage(domain, message);
            log.debug("Mailgun response: {}", response);
            return response;
        } catch (Exception e) {
            log.error("Error sending email via Mailgun: {}", e.getMessage(), e);
            return null;
        }
    }

    private void send(Email email, String template, Map<String, Object> variables) {
        String html = thymeleafEngine.renderHtmlMail(variables, template);
        email.setHtmlPart(html);
        MessageResponse response = sendInternal(email);

        String status;

        try {
            if (response != null && response.getId() != null && MailStatus.QUEUED.equals(response.getMessage())) {
                log.info("Email sent: {}", response);
                status = MailStatus.SUCCESS;
            } else {
                status = MailStatus.FAILED;
            }
        } catch (Exception e) {
            log.error("Error sending email: {}", e.getMessage());
            status = MailStatus.FAILED;
        }
    }

    public void sendForgetPasswordEmail(String email, String resetLink, String username, String expireMinutes) {
        Map<String, Object> variables = Map.of(
                "name", username,
                "resetLink", resetLink,
                "expiryMinutes", expireMinutes,
                "year", String.valueOf(java.time.LocalDate.now().getYear())
        );

        String subject = MailSubject.FORGET_PASSWORD;

        Email emailObj = Email.builder()
                .to(List.of(new Mailer(email, username)))
                .subject(subject)
                .build();

        send(emailObj, TemplateMail.FORGET_PASSWORD, variables);
    }

    public void sendOtpEmail(String email, String username, String otp, String expireMinutes) {
        Map<String, Object> variables = Map.of(
            "name", username,
            "validity", expireMinutes,
            "otp", otp,
            "year", String.valueOf(LocalDate.now().getYear())
        );

        String subject = MailSubject.OTP_VERIFICATION;

        Email emailObj = Email.builder()
                .to(List.of(new Mailer(email, username)))
                .subject(subject)
                .build();
        send(emailObj, TemplateMail.OTP_SENDING, variables);
    }

}
