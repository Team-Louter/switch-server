package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.mentoring.dto.request.MentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.entity.MentoringMember;

import java.util.List;

public interface MentoringService {
    MentoringResponse createMentoring(MentoringRequest request, User currentUser);

    List<MentoringResponse> getMentorings(User currentUser);

    List<MentoringMember> getMembers(Long mentoringId, Role role);

    MentoringResponse updateMentoring(Long mentoringId, UpdateMentoringRequest request, User currentUser);

    void deleteMentoring(Long mentoringId);
}
