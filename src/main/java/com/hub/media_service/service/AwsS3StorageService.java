package com.hub.media_service.service;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.hub.media_service.config.AwsPropsConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Date;

@Slf4j
@Service
public class AwsS3StorageService {

    private final AwsPropsConfig awsPropsConfig;
    private final AmazonS3 amazonS3;

    public AwsS3StorageService(AwsPropsConfig awsPropsConfig,
                               AmazonS3 amazonS3) {
        this.awsPropsConfig = awsPropsConfig;
        this.amazonS3 = amazonS3;
    }

    public String getFileFromPresignedUrl(String key) {
        if (!amazonS3.doesObjectExist(awsPropsConfig.getBucket(), key))
            return "File does not exist";

        log.info("Generating signed URL for file name {}", key);
        return generatePresignedUrl(key, HttpMethod.GET);
    }

//    public ByteArrayOutputStream getFile(String fileUrlFromDatabase) throws IOException, AmazonClientException {
//
//        int forwardSlashIndex = fileUrlFromDatabase.lastIndexOf("/");
//        String keyName = fileUrlFromDatabase.substring(forwardSlashIndex + 1);
//
//        String bucketName = awsPropsConfig.getBucket();
//        S3Object s3object = amazonS3.getObject(bucketName, keyName);
//        InputStream inputStream = s3object.getObjectContent();
//
//        byte[] bytes = new byte[8192];  // 8KB
//        ByteArrayOutputStream outputStream  = new ByteArrayOutputStream();
//        // InputStream.read(byte[] b, int off, int len)
//        int len;
//        while ((len = inputStream.read(bytes, 0, bytes.length)) != -1) {
//            outputStream.write(bytes, 0, len);
//        }
//
//        log.info("File from bucket({}): {}", bucketName, keyName);
//        return outputStream;
//    }

    public String uploadFile(MultipartFile file) throws IOException {

        String bucketName = awsPropsConfig.getBucket();
        String key = file.getOriginalFilename(); // Field name
        String contentType = file.getContentType();
        long contentLength = file.getSize();
        InputStream inputStream = file.getInputStream();

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(contentType);
        metadata.setContentLength(contentLength);

        /*
            String bucketName,
            String key,
            InputStream input,
            ObjectMetadata metadata
         */
        PutObjectResult objectResult =
                amazonS3.putObject(bucketName, key, inputStream, metadata);
        log.info("File uploaded to {} bucket: {}", bucketName, key);

        return key;
    }

    private String generatePresignedUrl(String key, HttpMethod httpMethod) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MINUTE, 10);
        return amazonS3.generatePresignedUrl(awsPropsConfig.getBucket(), key, calendar.getTime(), httpMethod).toString();
    }

}


/*
    -- An object: (S3Object = "file + metadata")
       + bucketName
       + key
       + objectMetadata {
            . Content-Type
            . Content-Length
            . ETag
            . Last-Modified
         }
       + objectContent
 */