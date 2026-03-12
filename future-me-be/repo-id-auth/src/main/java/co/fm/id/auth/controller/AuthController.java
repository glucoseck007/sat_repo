package co.fm.id.auth.controller;


import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.auth.dto.*;
import co.fm.id.auth.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;


@RestController
@Validated
public class AuthController {
    private final AuthenticationService authenticationService;

    @Autowired
    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<RestApiResponse<Object>> login(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody AuthRequestDTO requestBody,
            HttpServletResponse response) {
        return authenticationService.authenticate(requestBody, header, response);
    }

    @PostMapping("/login/google")
    public ResponseEntity<RestApiResponse<Object>> outboundAuthenticate(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @RequestParam("code") String code,
            @RequestParam("roleId") int roleId,
            HttpServletResponse response
    ){
        return authenticationService.outboundAuthenticate(code,roleId, header, response);
    }

    @PostMapping("/register")
    public ResponseEntity<RestApiResponse<Object>> createAccount(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody CreateAccountRequestDTO request
    ) {
        return authenticationService.createAccount(header, request);
    }

    @PostMapping("/forget-password")
    public ResponseEntity<RestApiResponse<Object>> forgetPassword(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody ForgetPasswordRequestDTO request
    ) {
        return authenticationService.forgetPassword(header, request);
    }

    @GetMapping("/validate-reset-token")
    public ResponseEntity<RestApiResponse<Boolean>> validateResetToken(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @RequestParam("token") String token
    ) {
        return authenticationService.validateResetToken(header, token);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<RestApiResponse<Object>> resetPassword(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody ResetPasswordRequestDTO request
    ) {
        return authenticationService.resetPassword(header, request);
    }

    @PostMapping("/email/retry-send")
    public ResponseEntity<RestApiResponse<Object>> retrySendOtp(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestParam String email) {
        return authenticationService.retrySendOtp(header, email);
    }

    @PostMapping("/email/otp-verify")
    public ResponseEntity<RestApiResponse<Object>> verifyGmailOtp(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody VerifyOtpRequestDTO request
    ) {
        return authenticationService.verifyOtp(header, request);
    }

}
