package kr.it.louter.domain.profile.service;

import kr.it.louter.domain.profile.dto.request.UpdateProfileRequest;
import kr.it.louter.domain.profile.dto.response.ProfileResponse;
import org.springframework.transaction.annotation.Transactional;

public interface ProfileService {
    // 프로필 조회
    ProfileResponse getMyProfile();

    // 프로필 수정
    ProfileResponse updateMyProfile(UpdateProfileRequest request);

    // 회원 탈퇴 이메일 인증
    String sendWithdrawalEmail();

    // 이메일 인증 및 삭제
    boolean verifyAndDelete(String inputCode);

    int determineGenerationByStudentId(Integer studentId);

    // 유저 포인트 조회
    @Transactional(readOnly = true)
    int getUserPoint();
}
