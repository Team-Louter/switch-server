package kr.it.louter.domain.file.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FileUploadResponse {
    private String url;
    private String key;
    private String fileName;
    private String fileType;
    private Long fileSize;
}
