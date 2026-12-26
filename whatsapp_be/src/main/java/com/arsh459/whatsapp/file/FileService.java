package com.arsh459.whatsapp.file;

import com.arsh459.whatsapp.common.ApiException;
import com.arsh459.whatsapp.config.AppProperties;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Service
public class FileService {

    private static final String FILES_PATH = "/api/v1/files/";
    private static final Map<String, String> EXTENSIONS = Map.ofEntries(
            Map.entry("image/png", "png"),
            Map.entry("image/jpg", "jpg"),
            Map.entry("image/jpeg", "jpg"),
            Map.entry("image/gif", "gif"),
            Map.entry("image/webp", "webp"),
            Map.entry("video/mp4", "mp4"),
            Map.entry("video/mpeg", "mpeg"),
            Map.entry("video/webm", "webm"),
            Map.entry("audio/mpeg", "mp3"),
            Map.entry("audio/wav", "wav"),
            Map.entry("text/plain", "txt"),
            Map.entry("application/pdf", "pdf"),
            Map.entry("application/zip", "zip"),
            Map.entry("application/vnd.rar", "rar"),
            Map.entry("application/msword", "doc"),
            Map.entry("application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx"),
            Map.entry("application/vnd.ms-powerpoint", "ppt"),
            Map.entry("application/vnd.openxmlformats-officedocument.presentationml.presentation", "pptx"),
            Map.entry("application/vnd.ms-excel", "xls"),
            Map.entry("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx"));

    private final S3Client s3;
    private final AppProperties properties;

    public FileService(S3Client s3, AppProperties properties) {
        this.s3 = s3;
        this.properties = properties;
    }

    public StoredFile storeImage(MultipartFile file) {
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw ApiException.badRequest("Please choose an image");
        }
        return store(file);
    }

    public StoredFile store(MultipartFile file) {
        String contentType = file.getContentType();
        String extension = contentType == null ? null : EXTENSIONS.get(contentType);
        if (extension == null || file.isEmpty()) {
            throw ApiException.badRequest("This file type is not supported");
        }
        String id = UUID.randomUUID() + "." + extension;
        try (InputStream content = file.getInputStream()) {
            s3.putObject(
                    request -> request.bucket(properties.filesBucket()).key(id).contentType(contentType),
                    RequestBody.fromInputStream(content, file.getSize()));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        String name = StringUtils.stripFilenameExtension(
                StringUtils.getFilename(StringUtils.cleanPath(String.valueOf(file.getOriginalFilename()))));
        return new StoredFile(id, FILES_PATH + id, name, file.getSize());
    }

    public ResponseInputStream<GetObjectResponse> open(String id, String range) {
        try {
            return s3.getObject(request -> request.bucket(properties.filesBucket()).key(id).range(range));
        } catch (S3Exception exception) {
            if (exception.statusCode() == HttpStatus.NOT_FOUND.value()) {
                throw ApiException.notFound("File not found");
            }
            if (exception.statusCode() == HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE.value()) {
                throw new ApiException(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE, "Invalid range");
            }
            throw exception;
        }
    }
}
