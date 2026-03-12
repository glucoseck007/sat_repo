package co.fm.common.storage.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController // Điều chỉnh theo context path
public class FileAccessController {

    private final AlibabaOSSProperties properties;

    public FileAccessController(AlibabaOSSProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/assert/{filename}")
    public ResponseEntity<Void> getFileFromOSS(@PathVariable String filename) {
        String ossUrl = properties.getPublicUrl() + "uploads/" + filename;
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(ossUrl)).build();
    }

}
