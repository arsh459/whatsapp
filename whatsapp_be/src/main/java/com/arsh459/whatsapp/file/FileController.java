package com.arsh459.whatsapp.file;

import java.time.Duration;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    private static final CacheControl CACHE = CacheControl.maxAge(Duration.ofDays(365)).cachePrivate().immutable();

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping
    public StoredFile upload(@RequestParam MultipartFile file) {
        return fileService.store(file);
    }

    @GetMapping("/{id:[0-9a-f-]{36}\\.[a-z0-9]+}")
    public ResponseEntity<InputStreamResource> download(
            @PathVariable String id,
            @RequestHeader(name = HttpHeaders.RANGE, required = false) String range) {
        ResponseInputStream<GetObjectResponse> content = fileService.open(id, range);
        GetObjectResponse file = content.response();
        ResponseEntity.BodyBuilder response = ResponseEntity
                .status(file.contentRange() == null ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT)
                .cacheControl(CACHE)
                .contentType(MediaType.parseMediaType(file.contentType()))
                .contentLength(file.contentLength())
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_DISPOSITION, isMedia(file.contentType()) ? "inline" : "attachment");
        if (file.contentRange() != null) {
            response.header(HttpHeaders.CONTENT_RANGE, file.contentRange());
        }
        return response.body(new InputStreamResource(content));
    }

    private static boolean isMedia(String contentType) {
        return contentType.startsWith("image/") || contentType.startsWith("video/");
    }
}
