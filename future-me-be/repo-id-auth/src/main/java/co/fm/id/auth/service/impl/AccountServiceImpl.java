package co.fm.id.auth.service.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.auth.constants.KafkaTopic;
import co.fm.id.auth.dto.*;
import co.fm.id.auth.service.AccountService;
import co.fm.id.auth.util.UuidUtil;
import co.fm.id.common.entity.Account;
import co.fm.id.common.entity.Role;
import co.fm.id.common.repository.AccountRepository;
import co.fm.id.common.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    RoleRepository roleRepository;
    AccountRepository accountRepository;
    PasswordEncoder passwordEncoder;
    KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public ResponseEntity<RestApiResponse<Object>> changePassword(RestApiRequestHeader header, PasswordChangeRequestDTO request) {
        String correlationId = header.getXOneTimeUuid();

        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            Account account = accountRepository.findByUsernameAndDeletedIsFalse(name).orElseThrow(
                    () -> new UsernameNotFoundException(FmErrorCode.E238.getMessageTemplate()));

            var oldPassword = account.getPassword();
            if (!passwordEncoder.encode(request.getOldPassword()).equals(oldPassword)) {
                throw new BadCredentialsException(FmErrorCode.E239.getMessageTemplate());
            }

            account.setPassword(passwordEncoder.encode(request.getNewPassword()));
            accountRepository.save(account);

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

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build()
        );
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> changePasswordFirstTime(RestApiRequestHeader header, FirstPasswordChangeRequestDTO request) {
        String correlationId = header.getXOneTimeUuid();

        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        try {
            Account account = accountRepository.findByUsernameAndDeletedIsFalse(name).orElseThrow(
                    () -> new UsernameNotFoundException(FmErrorCode.E238.getMessageTemplate()));

            var oldPassword = account.getPassword();
            if (oldPassword.isEmpty()) {
                account.setPassword(request.getNewPassword());
            }

            accountRepository.save(account);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build()
        );
    }



}
