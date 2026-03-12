package co.fm.common.notification.constants;

public class KafkaTopic {

    private KafkaTopic() {}

    public static final String EMAIL_OTP_SEND = "mail-otp-send";
    public static final String EMAIL_OTP_RETRY = "mail-otp-retry";
    public static final String SMS_OTP_SEND = "sms-otp-send";
    public static final String EMAIL_FORGET_PASSWORD = "mail-forget-password";
    public static final String EMAIL_FORGET_PASSWORD_RETRY = "mail-forget-password-retry";
    public static final String EMAIL_REPORT_SEND = "mail-report-send";
}
