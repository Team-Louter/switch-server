package kr.it.louter.domain.profile.service;

import kr.it.louter.domain.profile.dto.request.UpdateProfileRequest;
import kr.it.louter.domain.profile.dto.response.ProfileResponse;

public interface ProfileService {
    // 프로필 조회
    ProfileResponse getMyProfile();

    // 프로필 수정
    ProfileResponse updateMyProfile(UpdateProfileRequest request);

    // 회원 탈퇴 이메일 인증
    String sendWithdrawalEmail();

    Boolean verifyEmail(String inputCode);

    // 유저 탈퇴
    void deleteByEmail();
}
