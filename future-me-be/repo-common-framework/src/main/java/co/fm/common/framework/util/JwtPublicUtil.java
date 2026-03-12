package co.fm.common.framework.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

public class JwtPublicUtil {
    private final PublicKey publicKey;

    static {
        // Đảm bảo rằng nhà cung cấp BC được đăng ký nếu cần thiết
        if (Security.getProvider("BC") == null) {
            Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        }
    }

    /**
     * Khởi tạo JwtPublicUtil với chuỗi privateKey và publicKey.
     * Các chuỗi key này phải được tách riêng, không nối liền với nhau.
     */
    public JwtPublicUtil(String publicKeyStr) throws Exception {
        this.publicKey = loadPublicKey(publicKeyStr);
    }

    private PublicKey loadPublicKey(String keyStr) throws Exception {
        keyStr = keyStr.trim().replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "").replaceAll("\\s+", "");
        byte[] decodedKey = Base64.getDecoder().decode(keyStr);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decodedKey);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }

    /**
     * Kiểm tra xem token đã hết hạn hay chưa.
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            e.printStackTrace();
            return true; // Nếu có lỗi, coi như token không hợp lệ (đã hết hạn)
        }
    }

    /**
     * Lấy username (subject) từ token.
     */
    public String getUsernameFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Lấy role từ token (từ claims "role").
     */
    public String getRoleFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.get("role", String.class);  // Lấy giá trị của "role" từ claims
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
