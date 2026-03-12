package co.fm.common.framework.config;

import co.fm.common.framework.util.JwtInternalPublicUtil;
import co.fm.common.framework.util.JwtPublicUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtPublicUtilConfig {


    @Value("${jwt.external.public-key}")
    private String externalPublicKey;

    @Value("${jwt.internal.public-key}")
    private String internalPublicKey;

    @Bean
    public JwtPublicUtil jwtPublicUtil() throws Exception {
        return new JwtPublicUtil(externalPublicKey);
    }

    @Bean
    public JwtInternalPublicUtil jwtInternalPublicUtil() throws Exception {
        return new JwtInternalPublicUtil(internalPublicKey);
    }
}
