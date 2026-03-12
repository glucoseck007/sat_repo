package co.fm.id.auth.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Security;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

public class JwtPrivateUtil {
    private final PrivateKey privateKey;

    static {
        // Đảm bảo rằng nhà cung cấp BC được đăng ký nếu cần thiết
        if (Security.getProvider("BC") == null) {
            Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        }
    }

    /**
     * Khởi tạo JwtPrivateUtil với chuỗi privateKey và publicKey.
     * Các chuỗi key này phải được tách riêng, không nối liền với nhau.
     */
    public JwtPrivateUtil(String privateKeyStr) throws Exception {
        this.privateKey = loadPrivateKey(privateKeyStr);
    }

    private PrivateKey loadPrivateKey(String keyStr) throws Exception {
        keyStr = keyStr.trim().replace("-----BEGIN RSA PRIVATE KEY-----", "").replace("-----END RSA PRIVATE KEY-----", "").replaceAll("\\s+", "");
        byte[] decodedKey = Base64.getDecoder().decode(keyStr);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decodedKey);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(keySpec);
    }

    /**
     * Tạo JWT token với subject là username, role và thời gian sống là timeMillis (ms).
     */
    public String generateToken(String username, String role, int timeMillis) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)  // Thêm role vào token
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + timeMillis))
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
