package co.fm.ex.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.ex.api.dto.ModuleInsertDTO;
import co.fm.ex.api.dto.ModuleUpdateDto;
import co.fm.ex.api.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/sat/manager/module")
@Validated
public class ModuleManagerController {
    private final ModuleService moduleService;

    @Autowired
    public ModuleManagerController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PostMapping("/insert")
    public ResponseEntity<RestApiResponse<Object>> insert(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody ModuleInsertDTO satModule
    ) {
        return moduleService.createSatModule(satModule, header);
    }


    @PutMapping("/update")
    public ResponseEntity<RestApiResponse<Object>> updateModule(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody ModuleUpdateDto updatedModule
    ) {
        return moduleService.updateSatModule(updatedModule, header);
    }

    @DeleteMapping("/{moduleId}/delete")
    public ResponseEntity<RestApiResponse<Object>> deleteModule(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @PathVariable String moduleId
    ) {
        return moduleService.deleteSatModule(moduleId, header);
    }
}
