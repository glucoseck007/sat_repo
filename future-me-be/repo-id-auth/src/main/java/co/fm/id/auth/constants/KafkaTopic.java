package co.fm.id.auth.constants;

public interface KafkaTopic {

    String EMAIL_OTP_SEND = "mail-otp-send";
    String EMAIL_OTP_RETRY = "mail-otp-retry";
    String SMS_OTP_SEND = "sms-otp-send";
    String EMAIL_FORGET_PASSWORD = "mail-forget-password";
    String SYNC_ACCOUNT = "ex-sync-account";
}
