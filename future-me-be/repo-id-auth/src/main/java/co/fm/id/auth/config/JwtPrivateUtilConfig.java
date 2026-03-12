package co.fm.id.auth.config;

import co.fm.id.auth.util.JwtPrivateUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtPrivateUtilConfig {
    @Value("${jwt.private-key}")
    private String privateKey;

    @Bean
    public JwtPrivateUtil jwtPrivateUtil() throws Exception {
        return new JwtPrivateUtil(privateKey);
    }
}
