package co.fm.ex.api.service.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.exception.NotFoundException;
import co.fm.ex.api.dto.ModuleDTO;
import co.fm.ex.api.dto.ModuleInsertDTO;
import co.fm.ex.api.dto.ModuleUpdateDto;
import co.fm.ex.api.service.ModuleService;
import co.fm.ex.common.entity.SatModule;
import co.fm.ex.common.repository.SatModuleRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Log4j2
public class ModuleServiceImpl implements ModuleService {
    private final SatModuleRepository satModuleRepository;

    @Autowired
    public ModuleServiceImpl(SatModuleRepository satModuleRepository) {
        this.satModuleRepository = satModuleRepository;
    }


    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> createSatModule(ModuleInsertDTO satModule, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();
        Optional<SatModule> existingModule = satModuleRepository.findByModuleNameAndDeletedIsFalse(satModule.getModuleName());
        if (existingModule.isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E220.getCode())
                            .errorMessage(FmErrorCode.E220.getMessageTemplate())
                            .build());
        }

        //save
        SatModule satModuleEntity = new SatModule();
        satModuleEntity.setModuleName(satModule.getModuleName());
        satModuleEntity.setInstruction(satModule.getInstruction());
        satModuleRepository.save(satModuleEntity);

        return ResponseEntity.status(HttpStatus.OK).body(
                RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .build());

    }


    @Override
    public ResponseEntity<RestApiResponse<Object>> getSatModuleById(String moduleId, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        try {
            Optional<SatModule> satModuleOpt = satModuleRepository.findByModuleIdAndDeletedIsFalse(moduleId);
            if (satModuleOpt.isPresent()) {
                SatModule satModule = satModuleOpt.get();
                ModuleDTO moduleDTO = new ModuleDTO(
                        satModule.getModuleId(),
                        satModule.getModuleName(),
                        satModule.getInstruction(),
                        satModule.getCreatedAt(),
                        satModule.getUpdatedAt(),
                        satModule.isDeleted()
                );

                Map<String, Object> data = new HashMap<>();
                data.put("module", moduleDTO);

                var response = RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .data(data)
                        .build();
                return ResponseEntity.ok().body(response);
            } else {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(RestApiResponse.builder()
                                .result(ApiResponseResult.NG)
                                .correlationId(correlationId)
                                .errorCode(FmErrorCode.E227.getCode())
                                .errorMessage(FmErrorCode.E227.getMessageTemplate())
                                .build());
            }
        } catch (DataAccessException e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E280.getCode())
                            .errorMessage(FmErrorCode.E280.getMessageTemplate())
                            .build());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E500.getCode())
                            .errorMessage(FmErrorCode.E500.getMessageTemplate())
                            .build());
        }
    }


    @Override
    @Transactional
    public ResponseEntity<RestApiResponse<Object>> updateSatModule(ModuleUpdateDto updatedModule, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        try {
            SatModule existingModule = satModuleRepository.findById(updatedModule.getModuleId()).orElseThrow(
                    () -> new NotFoundException("moduleId")
            );
            existingModule.setModuleName(updatedModule.getModuleName());
            existingModule.setInstruction(updatedModule.getInstruction());
            SatModule savedModule = satModuleRepository.save(existingModule);

            Map<String, Object> data = new HashMap<>();
            data.put("module", savedModule);

            var response = RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.OK)
                    .data(data)
                    .build();
            return ResponseEntity.ok().body(response);

        } catch (DataAccessException e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E280.getCode())
                            .errorMessage(FmErrorCode.E280.getMessageTemplate())
                            .build());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E500.getCode())
                            .errorMessage(FmErrorCode.E500.getMessageTemplate())
                            .build());
        }
    }


    @Override
    public ResponseEntity<RestApiResponse<Object>> deleteSatModule(String moduleId, RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        try {
            Optional<SatModule> existingModuleOpt = satModuleRepository.findById(moduleId);
            if (existingModuleOpt.isPresent()) {
                SatModule existingModule = existingModuleOpt.get();
                existingModule.setDeleted(true);
                satModuleRepository.save(existingModule);

                Map<String, Object> data = new HashMap<>();
                data.put("message", "Module deleted");

                var response = RestApiResponse.builder()
                        .correlationId(correlationId)
                        .result(ApiResponseResult.OK)
                        .data(data)
                        .build();
                return ResponseEntity.ok().body(response);
            } else {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(RestApiResponse.builder()
                                .result(ApiResponseResult.NG)
                                .correlationId(correlationId)
                                .errorCode(FmErrorCode.E227.getCode())
                                .errorMessage(FmErrorCode.E227.getMessageTemplate())
                                .build());
            }
        } catch (DataAccessException e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E280.getCode())
                            .errorMessage(FmErrorCode.E280.getMessageTemplate())
                            .build());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E500.getCode())
                            .errorMessage(FmErrorCode.E500.getMessageTemplate())
                            .build());
        }
    }


    @Override
    public ResponseEntity<RestApiResponse<Object>> getAllSatModules(RestApiRequestHeader header) {
        String correlationId = header.getXOneTimeUuid();

        try {
            List<SatModule> satModules = satModuleRepository.findAllByDeletedIsFalse();

            List<ModuleDTO> moduleDTOs = satModules.stream()
                    .map(satModule -> new ModuleDTO(
                            satModule.getModuleId(),
                            satModule.getModuleName(),
                            satModule.getInstruction(),
                            satModule.getCreatedAt(),
                            satModule.getUpdatedAt(),
                            satModule.isDeleted()))
                    .collect(Collectors.toList());

            var response = RestApiResponse.builder()
                    .correlationId(correlationId)
                    .result(ApiResponseResult.OK)
                    .data(moduleDTOs)
                    .build();

            return ResponseEntity.ok().body(response);

        } catch (DataAccessException e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E280.getCode())
                            .errorMessage(FmErrorCode.E280.getMessageTemplate())
                            .build());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(RestApiResponse.builder()
                            .result(ApiResponseResult.NG)
                            .correlationId(correlationId)
                            .errorCode(FmErrorCode.E500.getCode())
                            .errorMessage(FmErrorCode.E500.getMessageTemplate())
                            .build());
        }
    }


}

