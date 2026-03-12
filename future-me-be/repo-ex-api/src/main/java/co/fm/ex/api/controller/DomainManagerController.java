package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.DomainInsertDTO;
import co.fm.ex.api.dto.DomainUpdateDTO;
import co.fm.ex.api.service.DomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/sat/manager/domain")
@Validated
public class DomainManagerController {

    private final DomainService domainService;

    @Autowired
    public DomainManagerController(DomainService domainService) {
        this.domainService = domainService;
    }
    @PostMapping("/insert")
    public ResponseEntity<RestApiResponse<Object>> insertDomain(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody DomainInsertDTO requestBody
    ) {
        return domainService.insertDomain(header, requestBody);
    }

    @PutMapping("/update")
    public ResponseEntity<RestApiResponse<Object>> updateDomain(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody DomainUpdateDTO requestBody
    ) {
        return domainService.updateDomain(header, requestBody);
    }

    @DeleteMapping("/{domainId}/delete")
    public ResponseEntity<RestApiResponse<Object>> deleteDomain(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @PathVariable String domainId
    ) {
        return domainService.deleteDomain(header, domainId);
    }
}
