package co.fm.common.notification.service;


import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.exception.TooManyRetriesException;
import co.fm.common.framework.exception.ValidationException;
import co.fm.common.notification.util.ThymeleafEngine;
import co.fm.common.notification.constants.KafkaTopic;
import co.fm.common.notification.constants.MailStatus;
import co.fm.common.notification.dto.email.SendEmailRequest;
import co.fm.common.notification.dto.email.SendOtpEmailRequest;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.mailgun.api.v3.MailgunMessagesApi;
import com.mailgun.model.message.Message;
import com.mailgun.model.message.MessageResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SendEmailService {
    MailgunMessagesApi mailgunMessagesApi;
    RedisTemplate<String,String> redisTemplate;
    ThymeleafEngine thymeleafEngine;
    KafkaTemplate<String, String> kafkaTemplate;
    MailService mailService;

    @NonFinal
    @Value("${otp.expiry.minutes}")
    long otpExpiration;

    @NonFinal
    @Value("${mailgun.domain}")
    String domain;

    @NonFinal
    @Value("${mailgun.api-key}")
    String API_KEY;

    @KafkaListener(topics = KafkaTopic.EMAIL_OTP_SEND, groupId = "future-me")
    public void handleSendOtp(String message) {
        String[] parts = message.split(":");
        String email = parts[0];
        String otp = parts[1];
        String username = email.split("@")[0];

        try {
            mailService.sendOtpEmail(email, username, otp, String.valueOf(otpExpiration));
        } catch (Exception e) {
            log.error("Error processing forget password email: " + e.getMessage());
            kafkaTemplate.send(KafkaTopic.EMAIL_OTP_RETRY, message);
        }
    }

    @KafkaListener(topics = KafkaTopic.EMAIL_FORGET_PASSWORD, groupId = "future-me")
    public void handleForgetPasswordEmail(String message) {
        String[] parts = message.split("`");

        String email = parts[0];
        String resetLink = parts[1];
        String username = parts[2];
        String expireMinutes = parts[3];

        try {
            mailService.sendForgetPasswordEmail(email, resetLink, username, expireMinutes);
        } catch (Exception e) {
            log.error("Error processing forget password email: " + e.getMessage());
            kafkaTemplate.send(KafkaTopic.EMAIL_FORGET_PASSWORD_RETRY, message);
        }
    }

    @KafkaListener(topics = KafkaTopic.EMAIL_FORGET_PASSWORD_RETRY, groupId = "future-me")
    public void retryForgetPasswordEmail(String message) {
        String[] parts = message.split("`");

        String email = parts[0];
        String resetLink = parts[1];
        String username = parts[2];
        String expireMinutes = parts[3];

        try {
            mailService.sendForgetPasswordEmail(email, resetLink, username, expireMinutes);
        } catch (Exception e) {
            log.error("Error retrying forget password email: " + e.getMessage());
        }
    }

    // Demo - Need edit later

//    @KafkaListener(topics = KafkaTopic.EMAIL_REPORT_SEND, groupId = "future-me")
//    public void sendReportEmail(String message) throws Exception {
//        File file = createSimpleTempPdf("Report");
//        byte[] fileContent = Files.readAllBytes(file.toPath());
//
//        try {
//            mailService.testSendFile(message, "Student Name", fileContent);
//        } catch (Exception e) {
//            log.error("Error processing report email: " + e.getMessage());
//        }
//    }
//
//    public static File createSimpleTempPdf(String content) throws Exception {
//        File tempPdf = File.createTempFile("simple-", ".pdf");
//        tempPdf.deleteOnExit(); // Optional: clean up on JVM exit
//
//        Document document = new Document();
//        PdfWriter.getInstance(document, new FileOutputStream(tempPdf));
//        document.open();
//        document.add(new Paragraph(content));
//        document.close();
//
//        return tempPdf;
//    }
}
