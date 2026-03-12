package co.fm.id.auth.service.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.BadRequestException;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.id.auth.client.OutboundIdentityClient;
import co.fm.id.auth.client.OutboundUserClient;
import co.fm.id.auth.constants.KafkaTopic;
import co.fm.id.auth.constants.RedisKey;
import co.fm.id.auth.dto.*;
import co.fm.id.auth.model.CustomUserDetails;
import co.fm.id.auth.publish.ExamPublisher;
import co.fm.id.auth.service.AuthenticationService;
import co.fm.id.auth.util.JwtPrivateUtil;
import co.fm.id.auth.util.OtpUtil;
import co.fm.id.auth.util.UuidUtil;
import co.fm.id.common.entity.Account;
import co.fm.id.common.entity.Role;
import co.fm.id.common.repository.AccountRepository;
import co.fm.id.common.repository.RoleRepository;
import co.fm.id.common.util.ACCOUNT_STATUS;
import co.fm.id.common.util.ROLE;
import lombok.Getter;
import lombok.experimental.NonFinal;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@Log4j2
public class AuthenticationServiceImpl implements AuthenticationService {
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final AuthenticationManager authenticationManager;
    private final JwtPrivateUtil jwtPrivateUtil;
    private final UserDetailsService userDetailsService;
    private final OutboundIdentityClient outboundIdentityClient;
    private final OutboundUserClient outboundUserClient;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder(12);
    private final OtpUtil otpUtil;
    private final RedisTemplate<String, String> redisTemplate;

    @NonFinal
    @Value("${outbound.identity.client-id}")
    protected String CLIENT_ID;

    @NonFinal
    @Value("${outbound.identity.client-secret}")
    protected String CLIENT_SECRET;

    @NonFinal
    @Value("${outbound.identity.redirect-uri}")
    protected String REDIRECT_URI;

    @Value("${app.password-reset.expiry-minutes:15}")
    private int passwordResetExpiryMinutes;

    @Value("5")
    private int maxDailyOtpCount;
    @Value("5")
    private int otpExpiryMinutes;
    @Value("${app.frontend-url}")
    private String frontendUrl;

    @NonFinal
    protected final String GRANT_TYPE = "authorization_code";

    @Autowired
    public AuthenticationServiceImpl(PasswordEncoder passwordEncoder, KafkaTemplate<String, String> kafkaTemplate, AuthenticationManager authenticationManager, JwtPrivateUtil jwtPrivateUtil, UserDetailsService userDetailsService, OutboundIdentityClient outboundIdentityClient, OutboundUserClient outboundUserClient, RoleRepository roleRepository, AccountRepository accountRepository, ExamPublisher examPublisher, OtpUtil otpUtil, RedisTemplate<String, String> redisTemplate) {
        this.passwordEncoder = passwordEncoder;
        this.kafkaTemplate = kafkaTemplate;
        this.authenticationManager = authenticationManager;
        this.jwtPrivateUtil = jwtPrivateUtil;
        this.userDetailsService = userDetailsService;
        this.outboundIdentityClient = outboundIdentityClient;
        this.outboundUserClient = outboundUserClient;
        this.roleRepository = roleRepository;
        this.accountRepository = accountRepository;
        this.otpUtil = otpUtil;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> authenticate(AuthRequestDTO requestBody, RestApiRequestHeader header, HttpServletResponse response) {
        String correlationId = header.getXOneTimeUuid();
        CustomUserDetails userDetails;
        try {
            userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(requestBody.getUsername());
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requestBody.getUsername(), requestBody.getPassword())
            );
        } catch (UsernameNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E238.getCode())
                            .errorMessage(FmErrorCode.E238.getMessageTemplate())
                            .build());
        } catch (BadCredentialsException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E239.getCode())
                            .errorMessage(FmErrorCode.E239.getMessageTemplate())
                            .build());
        }

        String accessToken = jwtPrivateUtil.generateToken(
                userDetails.getUsername(),
                userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList().get(0),
                1000 * 60 * 60 * 10
        );

        AuthResponseDTO data = AuthResponseDTO.builder()
                .accountId(userDetails.getAccountId())
                .email(userDetails.getEmail())
                .username(userDetails.getUsername())
                .fullName(userDetails.getFullName())
                .role(userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList().get(0))
                .build();

        ResponseCookie accessTokenCookie = ResponseCookie.from("access", accessToken)
                .httpOnly(false)
//                .secure(true) // Chỉ gửi qua HTTPS
                .path("/")
                .maxAge(Duration.ofDays(1)) // 1 day
                .domain("localhost")
//                .sameSite("None")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(data)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> outboundAuthenticate(String code, int roleId, RestApiRequestHeader header, HttpServletResponse httpServletResponse) {
        String correlationId = header.getXOneTimeUuid();
        var response = outboundIdentityClient.exchangeToken(ExchangeTokenRequest.builder()
                .code(code)
                .clientId(CLIENT_ID)
                .clientSecret(CLIENT_SECRET)
                .redirectUri(REDIRECT_URI)
                .grantType(GRANT_TYPE)
                .build());

        log.info("TOKEN RESPONSE {}", response);

        // Get user info
        var userInfo = outboundUserClient.getUserInfo("json", response.getAccessToken());

        log.info("User Info {}", userInfo);

        Role role = roleRepository.findById(roleId).get();


        // Onboard user
        accountRepository.findByUsernameAndDeletedIsFalse(userInfo.getEmail()).orElseGet(
                () -> accountRepository.save(Account.builder()
                        .username(userInfo.getEmail())
                        .firstName(userInfo.getGivenName())
                        .lastName(userInfo.getFamilyName())
                        .role(role)
                        .build()));

        // Generate token
        var accessToken = jwtPrivateUtil.generateToken(
                userInfo.getEmail(),
                role.getRoleName(),
                1000 * 60 * 60 * 10);

        ResponseCookie accessTokenCookie = ResponseCookie.from("access", accessToken)
                .httpOnly(true)
//                .secure(true) // Chỉ gửi qua HTTPS
                .path("/")
                .maxAge(Duration.ofDays(1)) // 1 day
                .domain("localhost")
                .sameSite("Strict")
                .build();

        httpServletResponse.addHeader(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> createAccount(RestApiRequestHeader header, CreateAccountRequestDTO request) {
        String correlationId = header.getXOneTimeUuid();

        try {
            // Check if email already exists
            if (accountRepository.findByEmailAndDeletedIsFalse(request.getEmail()).isPresent()) {
                return ResponseEntity.badRequest().body(RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.NG)
                        .errorCode(FmErrorCode.E240.getCode())
                        .errorMessage("Email already registered")
                        .build());
            }
            Role role = roleRepository.findByRoleNameAndDeletedIsFalse(ROLE.STUDENT);
            Account account = new Account();
            account.setUsername(request.getEmail());
            account.setEmail(request.getEmail());
            account.setPassword(bCryptPasswordEncoder.encode(request.getPassword()));
            account.setDob(request.getDob());
            account.setFirstName(request.getFirstName());
            account.setLastName(request.getLastName());
            account.setPhoneNumber(request.getPhone());
            account.setAddress(request.getAddress());
            account.setGender(request.getGender());
            account.setEducation(request.getEducation());
            account.setRole(role);
            account.setDeleted(false);
            account.setStatus(ACCOUNT_STATUS.UNVERIFIED);
            accountRepository.save(account);

            String otp = otpUtil.generateOtp();

            kafkaTemplate.send(KafkaTopic.EMAIL_OTP_SEND,request.getEmail() + ":" + otp);
            // Set otp in redis with key email in 5 mins after sending
            redisTemplate.opsForValue().set(request.getEmail(), otp, Duration.ofMinutes(otpExpiryMinutes));
            return ResponseEntity.ok().body(RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.OK)
                    .build());

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(RestApiResponse.builder()
                            .correlationId(correlationId)
                            .result(ApiResponseResult.NG)
                            .errorCode(FmErrorCode.E280.getCode())
                            .errorMessage("Error creating account: " + e.getMessage())
                            .build());
        }
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> forgetPassword(RestApiRequestHeader header, ForgetPasswordRequestDTO request) {
        String correlationId = header.getXOneTimeUuid();
        try {
            Account account = accountRepository.findByEmailAndDeletedIsFalse(request.getEmail()).orElseThrow(
                    () -> new NotFoundException("email: " + request.getEmail())
            );

            String rateLimitKey = RedisKey.RATE_LIMIT_PREFIX + account.getEmail();
            Boolean isRateLimited = redisTemplate.hasKey(rateLimitKey);
            if (Boolean.TRUE.equals(isRateLimited)) {
                log.warn("Rate limited password reset request for email: {}", account.getEmail());

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(RestApiResponse.builder()
                                .correlationId(correlationId)
                                .result(ApiResponseResult.NG)
                                .errorCode(FmErrorCode.E250.getCode())
                                .errorMessage("Please wait for 1 minute before requesting another password reset.")
                                .build());
            }

            String token = UuidUtil.generateUuid();
            String tokenKey = RedisKey.TOKEN_PREFIX + token;
            String emailToTokenKey = RedisKey.EMAIL_TO_TOKEN_PREFIX + account.getEmail();

            String oldToken = redisTemplate.opsForValue().get(emailToTokenKey);
            if (oldToken != null) {
                redisTemplate.delete(RedisKey.TOKEN_PREFIX + oldToken);
                log.info("Deleted existing reset token for email: {}", account.getEmail());
            }

            redisTemplate.opsForValue().set(tokenKey, account.getEmail());
            redisTemplate.expire(tokenKey, passwordResetExpiryMinutes, TimeUnit.MINUTES);

            redisTemplate.opsForValue().set(emailToTokenKey, token);
            redisTemplate.expire(emailToTokenKey, passwordResetExpiryMinutes, TimeUnit.MINUTES);

            redisTemplate.opsForValue().set(rateLimitKey, "1");
            redisTemplate.expire(rateLimitKey, 1, TimeUnit.MINUTES);

            String dailyCountKey = RedisKey.DAILY_COUNT_PREFIX + account.getEmail();
            Long dailyCount = redisTemplate.opsForValue().increment(dailyCountKey);
            if (dailyCount == 1) {
                redisTemplate.expire(dailyCountKey, 24, TimeUnit.HOURS);
            }

            if (dailyCount > 5) {
                log.warn("Daily limit exceeded for password reset: {}", account.getEmail());
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body(RestApiResponse.builder()
                                .correlationId(correlationId)
                                .result(ApiResponseResult.NG)
                                .errorCode(FmErrorCode.E250.getCode())
                                .errorMessage("You have reached the maximum number of password reset requests for today. Please try again tomorrow.")
                                .build());
            }

            String resetLink = frontendUrl + "/reset-password?token=" + token;

            String payload = account.getEmail() + "`" + resetLink + "`" + account.getUsername() + "`" + passwordResetExpiryMinutes;
            kafkaTemplate.send(KafkaTopic.EMAIL_FORGET_PASSWORD, payload);

            log.info("Password reset token created for email: {}, expires in {} minutes", account.getEmail(), passwordResetExpiryMinutes);
        } catch (NotFoundException e) {
            log.warn("Password reset requested for non-existent email: {}", request.getEmail());
        } catch (Exception e) {
            log.error("Error in forget password process: {}", e.getMessage());
            throw new BadRequestException("Error processing password reset.");
        }

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Boolean>> validateResetToken(RestApiRequestHeader header, String token) {
        String correlationId = header.getXOneTimeUuid();

        String redisKey = RedisKey.TOKEN_PREFIX + token;

        boolean isValid = redisTemplate.hasKey(redisKey);

        return ResponseEntity.ok().body(RestApiResponse.<Boolean>builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(isValid)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> resetPassword(RestApiRequestHeader header, ResetPasswordRequestDTO request) {
        String correlationId = header.getXOneTimeUuid();

        try {
            String redisKey = RedisKey.TOKEN_PREFIX + request.getToken();

            String email = redisTemplate.opsForValue().get(redisKey);

            if (email == null) {
                return ResponseEntity.badRequest().body(RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.NG)
                        .errorCode(FmErrorCode.E241.getCode())
                        .errorMessage("Invalid or expired token")
                        .build());
            }

            Account account = accountRepository.findByEmailAndDeletedIsFalse(email)
                    .orElseThrow(() -> new NotFoundException("Account not found"));

            account.setPassword(passwordEncoder.encode(request.getNewPassword()));
            accountRepository.save(account);

            redisTemplate.delete(redisKey);

            redisTemplate.delete(RedisKey.EMAIL_TO_TOKEN_PREFIX + email);

            log.info("Password has been reset successfully for email: {}", email);

            return ResponseEntity.ok().body(RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.OK)
                    .build());
        } catch (NotFoundException e) {
            log.error("Account not found during password reset: {}", e.getMessage());
            return ResponseEntity.badRequest().body(RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.NG)
                    .errorCode(FmErrorCode.E221.getCode())
                    .errorMessage("Account not found")
                    .build());
        } catch (Exception e) {
            log.error("Error resetting password: {}", e.getMessage());
            return ResponseEntity.badRequest().body(RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.NG)
                    .errorCode(FmErrorCode.E280.getCode())
                    .errorMessage("Error processing password reset: " + e.getMessage())
                    .build());
        }
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> verifyOtp(RestApiRequestHeader header, VerifyOtpRequestDTO request) {
        String correlationId = header.getXOneTimeUuid();
        String storedOtp = redisTemplate.opsForValue().get(request.getEmail());
        System.out.println("Store OTP in redis:" + storedOtp);

        if (storedOtp == null) {
            return ResponseEntity.badRequest().body(RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.NG)
                    .errorCode(FmErrorCode.E242.getCode())
                    .errorMessage("OTP expired or not found with this email")
                    .build());
        }

        boolean checked = storedOtp.equals(request.getOtp());

        if (checked) {
            Account account = accountRepository.findByEmailAndDeletedIsFalse(request.getEmail()).orElseThrow(
                    () -> new NotFoundException("email: " + request.getEmail())
            );

            account.setStatus(ACCOUNT_STATUS.ACTIVE);
        }

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .data(checked)
                .result(ApiResponseResult.OK)
                .build()
        );
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> retrySendOtp(RestApiRequestHeader header, String email) {
        String correlationId = header.getXOneTimeUuid();

        // Otp not exist -> Create new and send
       CanSendOtpResult check = canSendOtp(email);
       if (check.isAllowed()) {
           String otp = otpUtil.generateOtp();

           kafkaTemplate.send(KafkaTopic.EMAIL_OTP_SEND,email + ":" + otp);
           // Set otp in redis with key email in 5 mins after sending
           redisTemplate.opsForValue().set(email, otp, Duration.ofMinutes(otpExpiryMinutes));
           return ResponseEntity.ok().body(RestApiResponse.builder()
                   .correlationId(correlationId)
                   .data("Otp resent successfully")
                   .result(ApiResponseResult.OK)
                   .build()
           );
       } else {
           return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                   .body(RestApiResponse.builder()
                   .correlationId(correlationId)
                   .result(ApiResponseResult.NG)
                   .errorMessage(check.getMessage())
                   .build());
       }
    }

    public CanSendOtpResult canSendOtp(String email) {
        String rateLimitKey = RedisKey.OTP_REQUEST + email;
        String dailyCountKey = RedisKey.DAILY_COUNT_PREFIX + email;

        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateLimitKey))) {
            return new CanSendOtpResult(false, "Please wait before requesting another OTP.");
        }

        Long count = redisTemplate.opsForValue().increment(dailyCountKey);
        if (count == 1) {
            redisTemplate.expire(dailyCountKey, Duration.ofHours(24));
        }

        if (count > maxDailyOtpCount) {
            return new CanSendOtpResult(false,
                    "You have reached the maximum number of OTP requests for today.");
        }

        // Step 3: Set rate limit key (cooldown)
        redisTemplate.opsForValue().set(rateLimitKey, "1", Duration.ofMinutes(5));

        return new CanSendOtpResult(true, null); // Allowed to send OTP
    }
    @Getter
    public static class CanSendOtpResult {
        private final boolean allowed;
        private final String message;

        public CanSendOtpResult(boolean allowed, String message) {
            this.allowed = allowed;
            this.message = message;
        }
    }
}
