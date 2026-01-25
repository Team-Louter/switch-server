package kr.it.louter.domain.member.service;

import kr.it.louter.domain.member.dto.request.ChangeRoleRequest;
import kr.it.louter.domain.member.dto.request.QuitMemberRequest;
import kr.it.louter.domain.member.dto.response.MemberResponse;

import java.util.List;

public interface MemberService {
    // 멤버 목록 조회
    List<MemberResponse> getMembers(String keyword);

    // 이메일 조회
    String getUserEmail(Long userId);

    //역할 변경
    MemberResponse changeRole(ChangeRoleRequest request);

    // 멤버 추방
    void QuitMembers(QuitMemberRequest request);
}
