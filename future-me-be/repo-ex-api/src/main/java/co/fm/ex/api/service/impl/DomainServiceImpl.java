package co.fm.ex.api.service.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.ex.api.dto.DomainInsertDTO;
import co.fm.ex.api.dto.DomainResponseDTO;
import co.fm.ex.api.dto.DomainUpdateDTO;
import co.fm.ex.api.service.DomainService;
import co.fm.ex.common.entity.SatDomain;
import co.fm.ex.common.entity.SatModule;
import co.fm.ex.common.repository.SatDomainRepository;
import co.fm.ex.common.repository.SatModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DomainServiceImpl implements DomainService {

    private final SatDomainRepository satDomainRepository;
    private final SatModuleRepository satModuleRepository;

    @Autowired
    public DomainServiceImpl(SatDomainRepository satDomainRepository, SatModuleRepository satModuleRepository) {
        this.satDomainRepository = satDomainRepository;
        this.satModuleRepository = satModuleRepository;
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getDomainById(RestApiRequestHeader header, String domainId) {
        String correlationId = header.getXOneTimeUuid();

        SatDomain satDomain = satDomainRepository.findByDomainIdAndDeletedIsFalse(domainId).orElseThrow(
                () -> new NotFoundException("domainId: " + domainId)
        );

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(satDomain)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getAll(RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();
        var data = satDomainRepository.findByDeletedIsFalse().stream().map(d ->
                DomainResponseDTO.builder()
                        .domainId(d.getDomainId())
                        .domainName(d.getDomainName())
                        .isDeleted(d.isDeleted())
                        .moduleId(d.getModule().getModuleId())
                        .build()
        );
        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(data)
                .build());
    }

    @Override
    public ResponseEntity<RestApiResponse<Object>> getByModuleId(RestApiRequestHeader header, String moduleId) {
        String correlationId = header.getXOneTimeUuid();

        SatModule satModule = satModuleRepository.findByModuleIdAndDeletedIsFalse(moduleId).orElseThrow(
                () -> new NotFoundException("moduleId: " + moduleId)
        );

        var data = satDomainRepository.findByModuleAndDeletedIsFalse(satModule).stream().map(d ->
                DomainResponseDTO.builder()
                        .domainId(d.getDomainId())
                        .domainName(d.getDomainName())
                        .isDeleted(d.isDeleted())
                        .moduleId(d.getModule().getModuleId())
                        .build()
        );
        var response = RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .data(data)
                .build();

        return ResponseEntity.ok().body(response);
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> insertDomain(RestApiRequestHeader header, DomainInsertDTO requestBody) {
        String correlationId = header.getXOneTimeUuid();

        // Validate module existence
        SatModule satModule = satModuleRepository.findById(requestBody.getModuleId()).orElseThrow(
                () -> new NotFoundException("moduleId: " + requestBody.getModuleId())
        );

        if (satDomainRepository.findByDomainNameAndDeletedIsFalse(requestBody.getDomainName()).isPresent()) {
            return ResponseEntity.ok().body(RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.NG)
                    .errorCode(FmErrorCode.E220.getCode())
                    .errorMessage(FmErrorCode.E220.messageFormatted("Domain with name " + requestBody.getDomainName() + " has already existed."))
                    .build());
        }
        SatDomain newDomain = SatDomain.builder()
                .domainName(requestBody.getDomainName().trim().toLowerCase())
                .module(satModule)
                .deleted(false)
                .build();

        satDomainRepository.save(newDomain);

        var response = RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build();

        return ResponseEntity.ok().body(response);
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> updateDomain(RestApiRequestHeader header, DomainUpdateDTO requestBody) {
        String correlationId = header.getXOneTimeUuid();
        var domainUpdated = satDomainRepository.findByDomainIdAndDeletedIsFalse(requestBody.getDomainId()).orElseThrow(
                () -> new NotFoundException("domainId: " + requestBody.getDomainId())
        );

        if (satDomainRepository.findByDomainNameAndDeletedIsFalse(requestBody.getDomainName().trim().toLowerCase()).isPresent()) {
            return ResponseEntity.ok().body(RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.NG)
                    .errorCode(FmErrorCode.E220.getCode())
                    .errorMessage(FmErrorCode.E220.messageFormatted("Domain with name " + requestBody.getDomainName() + " has already existed."))
                    .build());
        }

        domainUpdated.setDomainName(requestBody.getDomainName().trim().trim().toLowerCase());

        satDomainRepository.save(domainUpdated);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build());
    }

    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> deleteDomain(RestApiRequestHeader header, String domainId) {
        String correlationId = header.getXOneTimeUuid();
        var domainDeleted = satDomainRepository.findByDomainIdAndDeletedIsFalse(domainId).orElseThrow(
                () -> new NotFoundException("domainId: " + domainId)
        );

        domainDeleted.setDeleted(true);
        satDomainRepository.save(domainDeleted);

        return ResponseEntity.ok().body(RestApiResponse.builder()
                .correlationId(correlationId)
                .result(ApiResponseResult.OK)
                .build());
    }
}
