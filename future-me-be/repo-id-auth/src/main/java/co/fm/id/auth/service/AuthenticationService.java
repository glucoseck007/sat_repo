package co.fm.id.auth.service;

import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.auth.dto.*;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletResponse;

public interface AuthenticationService {
    ResponseEntity<RestApiResponse<Object>> authenticate(AuthRequestDTO requestBody, RestApiRequestHeader header, HttpServletResponse response);
    ResponseEntity<RestApiResponse<Object>> createAccount(RestApiRequestHeader header, CreateAccountRequestDTO request);
    ResponseEntity<RestApiResponse<Object>> outboundAuthenticate(String code, int roleId, RestApiRequestHeader header, HttpServletResponse response);
    ResponseEntity<RestApiResponse<Object>> forgetPassword(RestApiRequestHeader header, ForgetPasswordRequestDTO request);
    ResponseEntity<RestApiResponse<Boolean>> validateResetToken(RestApiRequestHeader header, String token);
    ResponseEntity<RestApiResponse<Object>> resetPassword(RestApiRequestHeader header, ResetPasswordRequestDTO request);
    ResponseEntity<RestApiResponse<Object>> verifyOtp(RestApiRequestHeader header, VerifyOtpRequestDTO request);
    ResponseEntity<RestApiResponse<Object>> retrySendOtp(RestApiRequestHeader header, String email);
}
