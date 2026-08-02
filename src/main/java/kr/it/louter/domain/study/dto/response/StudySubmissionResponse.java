package kr.it.louter.domain.study.dto.response;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.entity.SubmissionStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StudySubmissionResponse {
    private Long userId;
    private String userName;
    private Long studyId;
    private Integer weekNumber;
    private SubmissionStatus status;

    public static StudySubmissionResponse from(User user, Study study, Integer weekNumber, SubmissionStatus status) {
        return StudySubmissionResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .studyId(study == null ? null : study.getStudyId())
                .weekNumber(study.getWeekNumber())
                .status(status)
                .build();
    }
}
