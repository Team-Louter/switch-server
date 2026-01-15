package kr.it.louter.domain.post.dto.response;

import kr.it.louter.domain.post.entity.PostFile;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PostFileResponse {
    private Long fileId;
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime createdAt;

    public static PostFileResponse from(PostFile postFile) {
        return PostFileResponse.builder()
                .fileId(postFile.getFileId())
                .fileUrl(postFile.getFileUrl())
                .fileName(postFile.getFileName())
                .fileType(postFile.getFileType())
                .fileSize(postFile.getSize())
                .createdAt(postFile.getCreatedAt())
                .build();
    }

}
