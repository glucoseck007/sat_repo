package co.fm.common.notification.service;

import co.fm.common.notification.constants.KafkaTopic;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsService {

    @KafkaListener(topics = KafkaTopic.SMS_OTP_SEND, groupId = "future-me")
    public void verifySmsOtp(Map<String, String> payload) {
        String idToken = payload.get("idToken");
        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            String uid = decodedToken.getUid();
            log.info("OTP verified successfully for UID: " + uid);
        } catch (FirebaseAuthException e) {
            log.info("Error in verifying SMS OTP: " + e.getMessage());
        }
    }
}
