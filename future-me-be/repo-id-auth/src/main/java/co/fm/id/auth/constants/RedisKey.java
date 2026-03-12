package co.fm.id.auth.constants;

public class RedisKey {

    private RedisKey() {}

    public static final String TOKEN_PREFIX = "password_reset:";
    public static final String OTP_REQUEST = "otp-request:";
    public static final String EMAIL_TO_TOKEN_PREFIX = "email_to_token:";
    public static final String RATE_LIMIT_PREFIX = "reset_rate_limit:";
    public static final String DAILY_COUNT_PREFIX = "reset_daily_count:";
}
