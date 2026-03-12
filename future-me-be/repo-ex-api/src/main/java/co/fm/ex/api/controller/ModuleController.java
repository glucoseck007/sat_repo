package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.service.DomainService;
import co.fm.ex.api.service.ModuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/sat/module")
@Validated
public class ModuleController {

    private final ModuleService moduleService;
    private final DomainService domainService;

    public ModuleController(ModuleService moduleService, DomainService domainService) {
        this.moduleService = moduleService;
        this.domainService = domainService;
    }

    @GetMapping("/{moduleId}")
    public ResponseEntity<RestApiResponse<Object>> getModuleById(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String moduleId
    ) {
        return moduleService.getSatModuleById(moduleId, header);
    }

    @GetMapping("/{moduleId}/domain")
    public ResponseEntity<RestApiResponse<Object>> getDomainsByModuleId(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @PathVariable String moduleId
    ) {
        return domainService.getByModuleId(header, moduleId);
    }

    @GetMapping("/all")
    public ResponseEntity<RestApiResponse<Object>> getAllModules(
            @Valid @CustomHeaderModel RestApiRequestHeader header
    ) {
        return moduleService.getAllSatModules(header);
    }
}
