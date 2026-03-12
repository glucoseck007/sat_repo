package co.fm.api.gateway.util;

import java.util.List;

public interface PublicUrl {
    List<String> EXCLUDED_PATHS = List.of(
            //repo-id-auth
            "/login",
            "/login/google",
            "/register",
            "/forget-password",
            //repo-common-storage
            "/assert",
            "/email/retry-send",
            "/email/otp-verify"
    );
}
