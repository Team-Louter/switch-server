package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.mentoring.dto.request.CreateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.entity.MentoringMember;

import java.util.List;

public interface MentoringService {
    MentoringResponse createMentoring(CreateMentoringRequest request, User currentUser);

    void addMember(Long mentoringId, Long userId, User currentUser);

    List<MentoringResponse> getMentorings(User currentUser);

    List<MentoringMember> getMembers(Long mentoringId, Role role);

    MentoringResponse updateMentoringName(Long mentoringId, UpdateMentoringRequest request);

    void deleteMember(Long mentoringId, Long userId, User currentUser);

    void deleteMentoring(Long mentoringId);
}
