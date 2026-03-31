package kr.it.louter.domain.file.service.impl;

import org.springframework.core.io.Resource;
import kr.it.louter.domain.file.exception.FileNotFoundException;
import kr.it.louter.domain.file.exception.FileStorageException;
import kr.it.louter.domain.file.exception.InvalidFileException;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.global.properties.FileStorageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {
    private final Path fileStorageLocation;

    @Autowired
    public FileServiceImpl(FileStorageProperties fileStorageProperties) {
        this.fileStorageLocation = Paths.get(fileStorageProperties.getUploadDir())
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception e) {
            throw new FileStorageException("파일 저장 디렉토리를 생성할 수 없습니다.");
        }
    }

    @Override
    public String storeFile(MultipartFile file) {
        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));

        try {
            if (fileName.contains("..")) {
                throw new InvalidFileException("파일 이름에 허용되지 않은 경로 문자가 포함되어 있습니다.");
            }

            String fileExtension = StringUtils.getFilenameExtension(fileName);

            if (fileExtension == null || fileExtension.isBlank()) {
                throw new InvalidFileException("확장자가 없는 파일은 업로드할 수 없습니다.");
            }

            if (isDangerousExtension(fileExtension)) {
                throw new InvalidFileException("업로드할 수 없는 파일 형식입니다.");
            }

            String newFileName = UUID.randomUUID().toString() + "." + fileExtension;
            Path targetLocation = this.fileStorageLocation.resolve(newFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return newFileName;
        } catch (IOException e) {
            throw new FileStorageException("파일 저장 중 오류가 발생했습니다.");
        }
    }

    @Override
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            java.net.URI uri = filePath.toUri();
            Resource resource = new UrlResource(uri);
            if(resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileNotFoundException("파일이 존재하지 않습니다.");
            }
        } catch (MalformedURLException e) {
            throw new FileNotFoundException("파일이 존재하지 않습니다.");
        }
    }

    private boolean isDangerousExtension(String extension) {
        String ext = extension.toLowerCase();
        return ext.equals("exe") || ext.equals("sh") || ext.equals("bat") || ext.equals("cmd")
                || ext.equals("jsp") || ext.equals("php") || ext.equals("js") || ext.equals("html");
    }
}
