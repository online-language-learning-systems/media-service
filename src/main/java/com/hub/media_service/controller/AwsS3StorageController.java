package com.hub.media_service.controller;

import com.amazonaws.AmazonClientException;
import com.hub.media_service.model.FileType;
import com.hub.media_service.service.AwsS3StorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@RestController
public class AwsS3StorageController {

    private final AwsS3StorageService awsS3StorageService;

    public AwsS3StorageController(AwsS3StorageService awsS3StorageService) {
        this.awsS3StorageService = awsS3StorageService;
    }

    @GetMapping(path = "/storefront/files")
    public ResponseEntity<String> getFileFromPresignedUrl(@RequestParam(value = "fileUrl") String fileUrl) {
        return ResponseEntity.ok()
                .body(awsS3StorageService.getFileFromPresignedUrl(fileUrl));
    }

//    @GetMapping(path = "/backoffice/files")
//    public ResponseEntity<byte[]> getFileFromBucket(@RequestParam(value = "fileUrl") String fileUrl)
//            throws IOException, AmazonClientException {
//        ByteArrayOutputStream body = awsS3StorageService.getFile(fileUrl);
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileUrl + "\"")
//                .contentType(FileType.fromFileName(fileUrl))
//                .body(body.toByteArray());
//    }

    @PostMapping(path = "/backoffice/upload")
    public ResponseEntity<?> uploadFile(@RequestPart("file") MultipartFile multipartFile) throws IOException {

        if (multipartFile.isEmpty())
            return ResponseEntity.badRequest().body("File is empty");

        String resourceUrl = awsS3StorageService.uploadFile(multipartFile);
        return ResponseEntity.ok().body(resourceUrl);
    }

}
