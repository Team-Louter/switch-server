package kr.it.louter.domain.mentoring.dto.request;

import kr.it.louter.domain.mentoring.entity.MentoringType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MentoringFileRequest {
    private MentoringType targetType;
    private Long targetId;
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Long fileSize;
}
