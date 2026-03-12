package co.fm.id.auth.util;

public class UuidUtil {
    public static String generateUuid() {
        return java.util.UUID.randomUUID().toString();
    }
}
