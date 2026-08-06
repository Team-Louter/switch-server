package kr.it.louter.domain.file.service.impl;

import kr.it.louter.domain.file.dto.response.FileUploadResponse;
import kr.it.louter.global.properties.AwsS3Properties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import kr.it.louter.domain.file.exception.FileNotFoundException;
import kr.it.louter.domain.file.exception.FileStorageException;
import kr.it.louter.domain.file.exception.InvalidFileException;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.global.properties.FileStorageProperties;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Slf4j
@Service
public class FileServiceImpl implements FileService {
    private final Path fileStorageLocation;
    private final FileStorageProperties fileStorageProperties;
    private final AwsS3Properties awsS3Properties;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    public FileServiceImpl(
            FileStorageProperties fileStorageProperties,
            AwsS3Properties awsS3Properties,
            S3Client s3Client,
            S3Presigner s3Presigner
    ) {
        this.fileStorageProperties = fileStorageProperties;
        this.awsS3Properties = awsS3Properties;
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.fileStorageLocation = Paths.get(fileStorageProperties.getUploadDir()).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception e) {
            throw new FileStorageException("파일 저장 디렉토리를 생성할 수 없습니다.");
        }
    }

    @Override
    public FileUploadResponse storeFile(MultipartFile file, String prefix) {
        String originalName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        String extension = StringUtils.getFilenameExtension(originalName);

        validate(file, originalName, extension);

        String normalizedExtension = extension.toLowerCase(Locale.ROOT);
        String key = normalizePrefix(prefix) + "/" +UUID.randomUUID() + "." + normalizedExtension;

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(awsS3Properties.getS3().getBucket())
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            return FileUploadResponse.builder()
                    .key(key)
                    .url(resolveFileUrl(key))
                    .fileName(originalName)
                    .fileType(file.getContentType())
                    .fileSize(file.getSize())
                    .build();
        } catch (IOException e) {
            throw new FileStorageException("파일 업로드 중 오류가 발생했습니다.");
        }
    }

    @Override
    public String normalizeStorageValue(String value, String fallbackPrefix) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        String cleaned = value.trim();
        if (isManagedS3Key(cleaned)) {
            return cleaned;
        }

        try {
            URI uri = URI.create(cleaned);
            String path = uri.getPath();

            if (path != null && path.contains("/files/download/")) {
                return path.substring(path.indexOf("/files/download/") + "/files/download/".length());
            }

            if (path != null) {
                String decodedPath = UriUtils.decode(path, StandardCharsets.UTF_8);
                String key = decodedPath.startsWith("/") ? decodedPath.substring(1) : decodedPath;

                if (isManagedS3Key(key)) {
                    return key;
                }
            }
        } catch (IllegalArgumentException ignored) {
        }

        String fileName = StringUtils.cleanPath(cleaned);
        if (!fileName.contains("/") && !fileName.contains("\\") && !fileName.contains("..")) {
            return fileName;
        }

        throw new InvalidFileException("관리되지 않는 파일 URL은 저장할 수 없습니다.");
    }

    @Override
    public String resolveFileUrl(String storedValue) {
        if (!StringUtils.hasText(storedValue)) {
            return storedValue;
        }

        String normalized = normalizeStorageValue(storedValue, "files");

        if (!isManagedS3Key(normalized)) {
            return "/files/download/" + UriUtils.encodePathSegment(normalized, StandardCharsets.UTF_8);
        }

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(awsS3Properties.getS3().getBucket())
                .key(normalized)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(awsS3Properties.getS3().getPresignedUrlExpiration())
                .getObjectRequest(getObjectRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

    @Override
    public boolean isManagedS3Key(String value) {
        if(!StringUtils.hasText(value)) {
            return false;
        }
        String key = value.trim();
        return (key.startsWith("posts/") || key.startsWith("profiles/") || key.startsWith("files/"))
                && !key.contains("..")
                && !key.startsWith("/")
                && !key.contains("\\");
    }

    @Override
    public URI createDownloadRedirectUri(String path) {
        String normalized = normalizeStorageValue(path, "files");

        if (!isManagedS3Key(normalized)) {
            return null;
        }

        return URI.create(resolveFileUrl(normalized));
    }

    @Override
    public void deleteIfManagedS3Key(String value) {
        if (!StringUtils.hasText(value)) {
            return;
        }

        String key;
        try {
            key = normalizeStorageValue(value, "files");
        } catch (InvalidFileException e) {
            return;
        }

        if (!isManagedS3Key(key)) {
            return;
        }

        if (key.equals(awsS3Properties.getS3().getDefaultProfileKey())) {
            return;
        }

        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(awsS3Properties.getS3().getBucket())
                    .key(key)
                    .build());
        } catch (Exception e) {
            log.warn("S3 파일 삭제 실패. key={}", key, e);
        }
    }

    @Override
    public void deleteAfterCommit(Collection<String> storedValues) {
        if (storedValues == null) {
            return;
        }

        List<String> keys = storedValues.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .filter(this::isManagedS3Key)
                .distinct()
                .toList();
        if (keys.isEmpty()) {
            return;
        }

        Runnable deleteAction = () -> keys.forEach(this::deleteIfManagedS3Key);

        if(TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            deleteAction.run();
                        }
                    }
            );
            return;
        }

        deleteAction.run();
    }

    @Override
    public Resource loadFileAsResource(String fileName) {
        try {
            String cleaned = StringUtils.cleanPath(fileName);
            Path filePath = this.fileStorageLocation.resolve(cleaned).normalize();

            if (!filePath.startsWith(this.fileStorageLocation)) {
                throw new InvalidFileException("허용되지 않은 파일 경로입니다.");
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }

            throw new FileNotFoundException("파일이 존재하지 않습니다.");
        } catch (MalformedURLException e) {
            throw new FileNotFoundException("파일이 존재하지 않습니다.");
        }
    }

    private void validate(MultipartFile file, String originalName, String extension) {
        if (file.isEmpty() || file.getSize() <= 0) {
            throw new InvalidFileException("빈 파일은 업로드할 수 없습니다.");
        }
        if (originalName.contains("..")) {
            throw new InvalidFileException("파일 이름에 허용되지 않은 경로 문자가 포함되어 있습니다.");
        }
        if (!StringUtils.hasText(extension)) {
            throw new InvalidFileException("확장자가 없는 파일은 업로드할 수 없습니다.");
        }

        String ext = extension.toLowerCase(Locale.ROOT);
        if (isDangerousExtension(ext)) {
            throw new InvalidFileException("업로드할 수 없는 파일 형식입니다.");
        }
        if (fileStorageProperties.getMaxSize() != null && file.getSize() > fileStorageProperties.getMaxSize().toBytes()) {
            throw new InvalidFileException("파일 크기가 허용 범위를 초과했습니다.");
        }
        if (fileStorageProperties.getAllowedExtensions() != null && !fileStorageProperties.getAllowedExtensions().contains(ext)) {
            throw new InvalidFileException("허용되지 않은 파일 확장자입니다.");
        }

        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType)) {
            throw new InvalidFileException("Content-Type이 없는 파일은 업로드할 수 없습니다.");
        }
        if (fileStorageProperties.getAllowedContentTypes() != null && !fileStorageProperties.getAllowedContentTypes().contains(contentType)) {
            throw new InvalidFileException("허용되지 않은 Content-Type입니다.");
        }
    }

    private String normalizePrefix(String prefix) {
        if("posts".equals(prefix) || "profiles".equals(prefix) || "files".equals(prefix)) {
            return prefix;
        }
        return "files";
    }

    private boolean isDangerousExtension(String extension) {
        return extension.equals("exe") || extension.equals("sh") || extension.equals("bat") || extension.equals("cmd")
                || extension.equals("jsp") || extension.equals("php") || extension.equals("js") || extension.equals("html");
    }
}
