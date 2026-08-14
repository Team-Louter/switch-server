package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.auth.entity.Major;
import kr.it.louter.domain.mentoring.entity.MentorState;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class AdminMentoringMentorsResponse {
    private Long mentorId;
    private String mentorName;
    private String profileImageUrl;
    private List<Major> majors;

    private Integer allQuestions;
    private Integer waitingAnswers;
    private LocalDateTime recentActivity;
    private MentorState state;
}
