package co.fm.id.auth.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.auth.dto.*;
import co.fm.id.auth.service.AccountService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/account")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountController {

    AccountService accountService;

    @PostMapping("/change-password")
    public ResponseEntity<RestApiResponse<Object>> changePassword(
            @Valid @CustomHeaderModel RestApiRequestHeader header
            , @Valid @RequestBody PasswordChangeRequestDTO request) {
        return accountService.changePassword(header, request);
    }

    // For account login by google when password is empty by default
    @PostMapping("/google/create-password")
    public ResponseEntity<RestApiResponse<Object>> changePasswordFirstTime(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody FirstPasswordChangeRequestDTO request) {
        return accountService.changePasswordFirstTime(header, request);
    }




}
