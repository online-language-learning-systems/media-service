package com.hub.media_service.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.MediaType;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum FileType {
    JPG("jpg", MediaType.IMAGE_JPEG),
    PNG("png", MediaType.IMAGE_PNG),
    TXT("txt", MediaType.TEXT_PLAIN),
    PDF("pdf", MediaType.APPLICATION_PDF),
    DOCX("docx", MediaType.valueOf("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));

    private final String extension;
    private final MediaType mediaType;

    public static MediaType fromFileName(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        String fileExtension = (dotIndex == -1) ? "" : fileName.substring(dotIndex + 1);

        return Arrays.stream(FileType.values())
                .filter(fileType -> fileType.getExtension().equals(fileExtension))
                .findFirst()
                .map(fileType -> fileType.getMediaType())
                .orElse(MediaType.APPLICATION_OCTET_STREAM);
    }
}
