package co.fm.api.gateway.config;

import co.fm.api.gateway.util.JwtInternalPrivateUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtInternalPrivateUtilConfig {
    @Value("${jwt.internal.private-key}")
    private String internalPrivateKey;

    @Bean
    public JwtInternalPrivateUtil jwtInternalPrivateUtil() throws Exception{
        return new JwtInternalPrivateUtil(internalPrivateKey);
    }
}
