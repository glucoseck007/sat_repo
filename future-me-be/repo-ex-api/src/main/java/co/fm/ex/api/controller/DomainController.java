package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.service.DomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/sat/domain")
@Validated
public class DomainController {
    private final DomainService domainService;

    @Autowired
    public DomainController(DomainService domainService) {
        this.domainService = domainService;
    }

    @GetMapping("/all")
    public ResponseEntity<RestApiResponse<Object>> getAllDomains(
            @Valid @CustomHeaderModel RestApiRequestHeader header) {
        return domainService.getAll(header);
    }

    @GetMapping("/{domainId}")
    public ResponseEntity<RestApiResponse<Object>> getDomainById(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String domainId
    ) {
        return domainService.getDomainById(header, domainId);
    }
}
