package co.fm.common.storage.controller;

import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiResponse;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.ObjectMetadata;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;
import java.util.Collections;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class FileUploadController {

    private final AlibabaOSSProperties properties;

    public FileUploadController(AlibabaOSSProperties properties) {
        this.properties = properties;
    }


    @PostMapping("/image")
    public ResponseEntity<RestApiResponse<Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        String fileExtension = getFileExtension(file.getOriginalFilename());
        String fileName = "uploads/" + UUID.randomUUID() + fileExtension;

        OSS ossClient = new OSSClientBuilder().build(properties.getEndpoint(), properties.getAccessKeyId(), properties.getAccessKeySecret());

        try (InputStream inputStream = file.getInputStream()) {
            // Set metadata (optional)
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());

            // Upload file to OSS
            PutObjectRequest putObjectRequest = new PutObjectRequest(properties.getBucketName(), fileName, inputStream, metadata);
            ossClient.putObject(putObjectRequest);

            // Set file to Public Read
            ossClient.setObjectAcl(properties.getBucketName(), fileName, CannedAccessControlList.PublicRead);

            // Tạo đường link ảnh
            String imageUrl = "/assert/" + fileName.substring(fileName.lastIndexOf("/") + 1);

            // Tạo response JSON
            RestApiResponse<Object> response = new RestApiResponse<>();
            response.setResult(ApiResponseResult.OK);
            response.setCorrelationId(UUID.randomUUID().toString());
            response.setData(Collections.singletonList(Collections.singletonMap("url", imageUrl)));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();

            RestApiResponse<Object> errorResponse = new RestApiResponse<>();
            errorResponse.setResult(ApiResponseResult.NG);
            errorResponse.setCorrelationId(UUID.randomUUID().toString());
            errorResponse.setData(Collections.singletonList(Collections.singletonMap("error", "Upload failed!")));

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } finally {
            ossClient.shutdown();
        }
    }

    private String getFileExtension(String filename) {
        return filename.contains(".") ? filename.substring(filename.lastIndexOf(".")) : "";
    }
}
