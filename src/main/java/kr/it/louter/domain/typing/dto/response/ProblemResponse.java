package kr.it.louter.domain.typing.dto.response;

import kr.it.louter.domain.typing.entity.ProblemLanguage;
import kr.it.louter.domain.typing.entity.ProblemType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProblemResponse {
    private Long problemId;
    private ProblemType problemType;
    private ProblemLanguage problemLanguage;
    private String content;
}
