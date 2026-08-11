package kr.it.louter.domain.file.controller;

import kr.it.louter.domain.file.dto.response.FileUploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import jakarta.servlet.http.HttpServletRequest;
import kr.it.louter.domain.file.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> uploadFile(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "files") String prefix
    ) {
        return ResponseEntity.ok(fileService.storeFile(file, prefix));
    }

    @GetMapping("/download/**")
    public ResponseEntity<?> downloadFile(HttpServletRequest request) {
        String path = extractDownloadPath(request);

        URI redirectUri = fileService.createDownloadRedirectUri(path);
        if (redirectUri != null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(redirectUri)
                    .build();
        }

        Resource resource = fileService.loadFileAsResource(path);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    private String extractDownloadPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String prefix = "/files/download/";
        int index = uri.indexOf(prefix);

        if (index < 0) {
            return "";
        }

        return uri.substring(index + prefix.length());
    }
}
