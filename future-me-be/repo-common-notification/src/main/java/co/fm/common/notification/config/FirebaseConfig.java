package co.fm.common.notification.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;

@Configuration
@Slf4j
public class FirebaseConfig {
    public FirebaseConfig() {
        try {
            ClassLoader classloader = Thread.currentThread().getContextClassLoader();
            InputStream serviceAccount = classloader.getResourceAsStream(
                    ("firebase/futureme-2024-firebase-adminsdk-jb3yn-c80a0946a7.json"
                    ));
            assert serviceAccount != null;
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            log.info("Connection to Firebase successfully");
        } catch (Exception e) {
            log.error("Error in connecting to Firebase: " + e.getMessage());
        }
    }

}
