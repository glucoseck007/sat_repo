package co.fm.id.api.service.impl;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.common.framework.util.SecurityUtil;
import co.fm.id.api.dto.AccountDetailsDTO;
import co.fm.id.api.dto.AccountDTO;
import co.fm.id.api.dto.ResultPaginationDTO;
import co.fm.id.api.dto.TutorDTO;
import co.fm.id.api.service.AccountService;
import co.fm.id.common.entity.Account;
import co.fm.id.common.repository.AccountRepository;
import co.fm.id.common.repository.TutorRepository;
import co.fm.id.common.specification.AccountSpecification;
import co.fm.id.common.util.ROLE;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TutorRepository tutorRepository;

    @Autowired
    public AccountServiceImpl(AccountRepository accountRepository, TutorRepository tutorRepository) {
        this.accountRepository = accountRepository;
        this.tutorRepository = tutorRepository;
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getMyInfo(RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();
        String name = SecurityUtil.getCurrentUsername();

        var data = accountRepository.findByUsernameAndDeletedIsFalse(name).orElseThrow(
                () -> new NotFoundException("username: " + name)
        );

        //Assign account details
        AccountDetailsDTO result = AccountDetailsDTO.builder()
                .accountId(data.getAccountId())
                .username(data.getUsername())
                .email(data.getEmail())
                .firstName(data.getFirstName())
                .lastName(data.getLastName())
                .dob(data.getDob())
                .address(data.getAddress())
                .phoneNumber(data.getPhoneNumber())
                .avatar(data.getAvatar())
                .status(data.getStatus())
                .gender(data.getGender())
                .roleName(data.getRole().getRoleName())
                .createdAt(data.getCreatedAt())
                .build();

        if(data.getRole().getRoleName().equals(ROLE.PARENT)){

            //Assign list student
            var students = accountRepository.findByParent_AccountIdAndDeletedIsFalse(result.getAccountId()).stream().map(s ->
                    AccountDTO.builder()
                            .accountId(s.getAccountId())
                            .username(s.getUsername())
                            .email(s.getEmail())
                            .firstName(s.getFirstName())
                            .lastName(s.getLastName())
                            .dob(s.getDob())
                            .address(s.getAddress())
                            .phoneNumber(s.getPhoneNumber())
                            .avatar(s.getAvatar())
                            .status(s.getStatus())
                            .gender(s.getGender())
                            .roleName(s.getRole().getRoleName())
                            .createdAt(s.getCreatedAt())
                            .build()).toList();

            result.setDetails(students);

        }else if(data.getRole().getRoleName().equals(ROLE.TUTOR)){

            //Assign tutor
            var tutor = tutorRepository.findByAccountIdAndDeletedIsFalse(result.getAccountId()).map(
                    t -> TutorDTO.builder()
                            .tutorId(t.getTutorId())
                            .videoLink(t.getVideoLink())
                            .shortDescription(t.getShortDescription())
                            .description(t.getDescription())
                            .rating(t.getRating())
                            .reviewCount(t.getReviewCount())
                            .qualifications(t.getQualifications().stream()
                                    .map(q -> new TutorDTO.QualificationDetails(
                                            q.getQualificationId(),
                                            q.getName(),
                                            q.getInstitution(),
                                            q.getFieldOfStudy(),
                                            q.getCertImage())).toList())
                            .experiences(t.getExperiences().stream()
                                    .map(e -> new TutorDTO.ExperienceDetails(
                                            e.getExperienceId(),
                                            e.getName(),
                                            e.getPosition(),
                                            e.getDescription(),
                                            e.getStartTime(),
                                            e.getEndTime(),
                                            e.getRelevantSubject())).toList())
                            .subjects(t.getSubjects().stream()
                                    .map(s -> new TutorDTO.SubjectDetails(
                                            s.getSubjectId(),
                                            s.getName(),
                                            s.getDescription())).toList())
                            .build()
            ).orElse(null);

            result.setDetails(tutor);
        }

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .data(result)
                .result(ApiResponseResult.OK)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getAll(RestApiRequestHeader header, Pageable pageable,
                                                          String role, String fullName, String phoneNumber,
                                                          String email, String accountStatus) {
        String correlationId = header.getXOneTimeUuid();

        Specification<Account> spec = AccountSpecification
                .filterAccounts(role, fullName, phoneNumber, email, accountStatus);

        var data = accountRepository.findAll(spec ,pageable);

        ResultPaginationDTO result = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(data.getNumber() + 1);
        meta.setPageSize(data.getSize());
        meta.setTotalPages(data.getTotalPages());
        meta.setTotalItems(data.getTotalElements());

        result.setMeta(meta);
        result.setItems(data.stream().map(d ->
                AccountDTO.builder()
                        .accountId(d.getAccountId())
                        .username(d.getUsername())
                        .email(d.getEmail())
                        .firstName(d.getFirstName())
                        .lastName(d.getLastName())
                        .dob(d.getDob())
                        .address(d.getAddress())
                        .phoneNumber(d.getPhoneNumber())
                        .avatar(d.getAvatar())
                        .status(d.getStatus())
                        .gender(d.getGender())
                        .roleName(d.getRole().getRoleName())
                        .createdAt(d.getCreatedAt())
                        .build()));

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .data(result)
                .result(ApiResponseResult.OK)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getAccountDetailsByAccountId(RestApiRequestHeader header, String accountId) {
        String correlationId = header.getXOneTimeUuid();

        var data = accountRepository.findById(accountId).orElseThrow(
                () -> new NotFoundException("accountId")
        );

        //Assign account details
        AccountDetailsDTO result = AccountDetailsDTO.builder()
                .accountId(data.getAccountId())
                .username(data.getUsername())
                .email(data.getEmail())
                .firstName(data.getFirstName())
                .lastName(data.getLastName())
                .dob(data.getDob())
                .address(data.getAddress())
                .phoneNumber(data.getPhoneNumber())
                .avatar(data.getAvatar())
                .status(data.getStatus())
                .gender(data.getGender())
                .roleName(data.getRole().getRoleName())
                .createdAt(data.getCreatedAt())
                .build();

        if(data.getRole().getRoleName().equals(ROLE.PARENT)){

            //Assign list student
            var students = accountRepository.findByParent_AccountIdAndDeletedIsFalse(accountId).stream().map(s ->
                    AccountDTO.builder()
                            .accountId(s.getAccountId())
                            .username(s.getUsername())
                            .email(s.getEmail())
                            .firstName(s.getFirstName())
                            .lastName(s.getLastName())
                            .dob(s.getDob())
                            .address(s.getAddress())
                            .phoneNumber(s.getPhoneNumber())
                            .avatar(s.getAvatar())
                            .status(s.getStatus())
                            .gender(s.getGender())
                            .roleName(s.getRole().getRoleName())
                            .createdAt(s.getCreatedAt())
                            .build()).toList();

            result.setDetails(students);

        }else if(data.getRole().getRoleName().equals(ROLE.TUTOR)){

            //Assign tutor
            var tutor = tutorRepository.findByAccountIdAndDeletedIsFalse(result.getAccountId()).map(
                    t -> TutorDTO.builder()
                            .tutorId(t.getTutorId())
                            .videoLink(t.getVideoLink())
                            .shortDescription(t.getShortDescription())
                            .description(t.getDescription())
                            .rating(t.getRating())
                            .reviewCount(t.getReviewCount())
                            .qualifications(t.getQualifications().stream()
                                    .map(q -> new TutorDTO.QualificationDetails(
                                            q.getQualificationId(),
                                            q.getName(),
                                            q.getInstitution(),
                                            q.getFieldOfStudy(),
                                            q.getCertImage())).toList())
                            .experiences(t.getExperiences().stream()
                                    .map(e -> new TutorDTO.ExperienceDetails(
                                            e.getExperienceId(),
                                            e.getName(),
                                            e.getPosition(),
                                            e.getDescription(),
                                            e.getStartTime(),
                                            e.getEndTime(),
                                            e.getRelevantSubject())).toList())
                            .subjects(t.getSubjects().stream()
                                    .map(s -> new TutorDTO.SubjectDetails(
                                            s.getSubjectId(),
                                            s.getName(),
                                            s.getDescription())).toList())
                            .build()
            ).orElse(null);

            result.setDetails(tutor);
        }

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .data(result)
                .result(ApiResponseResult.OK)
                .build());
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> updateAccount(RestApiRequestHeader header, AccountDTO requestBody) {
        String correlationId = header.getXOneTimeUuid();

        String name = SecurityUtil.getCurrentUsername();

        var accountUpdated = accountRepository.findByUsernameAndDeletedIsFalse(name).orElseThrow(
                () -> new NotFoundException("username: " + name)
        );

        accountUpdated.setEmail(requestBody.getEmail());
        accountUpdated.setFirstName(requestBody.getFirstName());
        accountUpdated.setLastName(requestBody.getLastName());
        accountUpdated.setPhoneNumber(requestBody.getPhoneNumber());
        accountUpdated.setAddress(requestBody.getAddress());
        accountUpdated.setAvatar(requestBody.getAvatar());
        accountUpdated.setDob(requestBody.getDob());

        accountRepository.save(accountUpdated);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getNumberOfAccounts(RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        var data = accountRepository.findAll();

        Map<String, Long> result = new HashMap<>();
        result.put("numberOfStudents", data.stream()
                .filter(s -> s.getRole().getRoleName().equals(ROLE.STUDENT)).count());
        result.put("numberOfParents", data.stream()
                .filter(s -> s.getRole().getRoleName().equals(ROLE.PARENT)).count());
        result.put("numberOfTutors", data.stream()
                .filter(s -> s.getRole().getRoleName().equals(ROLE.TUTOR)).count());

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .data(result)
                .result(ApiResponseResult.OK)
                .build());
    }
}
