package kr.it.louter.domain.admin.service;

import kr.it.louter.domain.admin.dto.request.ChangeRoleRequest;
import kr.it.louter.domain.admin.dto.request.QuitMemberRequest;
import kr.it.louter.domain.admin.dto.response.AdminResponse;

import java.util.List;

public interface AdminService {
    // 멤버 목록 조회
    List<AdminResponse> getMembers(String keyword);

    // 이메일 조회
    String getUserEmail(Long userId);

    //역할 변경
    AdminResponse changeRole(ChangeRoleRequest request);

    // 멤버 추방
    void QuitMembers(QuitMemberRequest request);
}
