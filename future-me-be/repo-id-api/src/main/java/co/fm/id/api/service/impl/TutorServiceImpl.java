package co.fm.id.api.service.impl;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.common.framework.util.SecurityUtil;
import co.fm.id.api.dto.TutorDTO;
import co.fm.id.api.service.TutorService;
import co.fm.id.common.repository.AccountRepository;
import co.fm.id.common.repository.TutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TutorServiceImpl implements TutorService {

    private final AccountRepository accountRepository;
    private final TutorRepository tutorRepository;

    @Autowired
    public TutorServiceImpl(AccountRepository accountRepository, TutorRepository tutorRepository){
        this.accountRepository = accountRepository;
        this.tutorRepository = tutorRepository;
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> updateTutor(RestApiRequestHeader header, TutorDTO requestBody) {

        String correlationId = header.getXOneTimeUuid();

        String name = SecurityUtil.getCurrentUsername();

        var account = accountRepository.findByUsernameAndDeletedIsFalse(name).orElseThrow(
                () -> new NotFoundException("username: " + name)
        );

        var tutorUpdated = tutorRepository.findByAccountIdAndDeletedIsFalse(account.getAccountId()).orElseThrow(
                () -> new NotFoundException("accountId isn't tutor: " + account.getAccountId())
        );

        tutorUpdated.setVideoLink(requestBody.getVideoLink());
        tutorUpdated.setShortDescription(requestBody.getShortDescription());
        tutorUpdated.setDescription(requestBody.getDescription());

        tutorRepository.save(tutorUpdated);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build());
    }
}
