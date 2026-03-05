package kr.it.louter.domain.mentoring.dto.request;

import kr.it.louter.domain.mentoring.entity.Target;
import kr.it.louter.domain.post.dto.request.PostFileRequest;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MentoringFileRequest {
    private Target targetType;
    private Long targetId;
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Long fileSize;
}
