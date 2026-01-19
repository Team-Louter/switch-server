package kr.it.louter.domain.post.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostFileRequest {
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Long fileSize;
}
