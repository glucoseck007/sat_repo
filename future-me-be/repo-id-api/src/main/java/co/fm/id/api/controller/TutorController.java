package co.fm.id.api.controller;

import co.fm.common.framework.config.resolver.CustomHeaderModel;
import co.fm.common.framework.dto.RestApiRequestHeader;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.id.api.dto.TutorDTO;
import co.fm.id.api.service.TutorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/tutor")
public class TutorController {

    private final TutorService tutorService;

    @Autowired
    public TutorController(TutorService tutorService){
        this.tutorService = tutorService;
    }

    @PostMapping("/update")
    public ResponseEntity<RestApiResponse<Object>> updateTutor(
            @Valid @CustomHeaderModel RestApiRequestHeader header,
            @Valid @RequestBody TutorDTO requestBody
    ){
        return tutorService.updateTutor(header, requestBody);
    }
}
