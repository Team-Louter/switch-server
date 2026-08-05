package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentoringFile;
import kr.it.louter.domain.mentoring.entity.MentoringType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MentoringFileResponse {
    private Long fileId;
    private MentoringType targetType;
    private Long targetId;
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime createdAt;

    public static MentoringFileResponse from(MentoringFile mentoringFile) {
        return MentoringFileResponse.builder()
                .fileId(mentoringFile.getFileId())
                .targetType(mentoringFile.getTargetType())
                .targetId(mentoringFile.getTargetId())
                .fileUrl(mentoringFile.getFileUrl())
                .fileName(mentoringFile.getFileName())
                .fileType(mentoringFile.getFileType())
                .fileSize(mentoringFile.getFileSize())
                .createdAt(mentoringFile.getCreatedAt())
                .build();
    }
}
