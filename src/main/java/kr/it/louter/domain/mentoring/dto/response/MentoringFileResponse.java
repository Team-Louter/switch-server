package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentoringFile;
import kr.it.louter.domain.mentoring.entity.Target;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.function.Function;

@Getter
@Builder
public class MentoringFileResponse {
    private Long fileId;
    private Target targetType;
    private Long targetId;
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime createdAt;

    public static MentoringFileResponse from(MentoringFile mentoringFile) {
        return from(mentoringFile, Function.identity());
    }

    public static MentoringFileResponse from(
            MentoringFile mentoringFile,
            Function<String, String> fileUrlResolver
    ) {
        return MentoringFileResponse.builder()
                .fileId(mentoringFile.getFileId())
                .targetType(mentoringFile.getTargetType())
                .targetId(mentoringFile.getTargetId())
                .fileUrl(fileUrlResolver.apply(mentoringFile.getFileUrl()))
                .fileName(mentoringFile.getFileName())
                .fileType(mentoringFile.getFileType())
                .fileSize(mentoringFile.getFileSize())
                .createdAt(mentoringFile.getCreatedAt())
                .build();
    }
}
