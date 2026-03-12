package co.fm.common.framework.util;

import java.util.UUID;

public class CorrelationIdUtil {
    public static String generateId(){
        return UUID.randomUUID().toString();
    }

}
