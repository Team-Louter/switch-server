package kr.it.louter.domain.file.service;

import kr.it.louter.domain.file.dto.response.FileUploadResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.Collection;
import java.util.Collections;

public interface FileService {
    FileUploadResponse storeFile(MultipartFile file, String prefix);

    String normalizeStorageValue(String value, String fallbackPrefix);

    String resolveFileUrl(String storedValue);

    boolean isManagedS3Key(String value);

    URI createDownloadRedirectUri(String path);

    void deleteIfManagedS3Key(String value);

    Resource loadFileAsResource(String fileName);

    void deleteAfterCommit(Collection<String> storedValues);

    default void deleteAfterCommit(String storedValue) {
        deleteAfterCommit(Collections.singletonList(storedValue));
    }
}
