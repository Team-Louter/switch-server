package kr.it.louter.domain.profile.service;

import kr.it.louter.domain.profile.dto.request.UpdateProfileRequest;
import kr.it.louter.domain.profile.dto.response.ProfileResponse;

public interface ProfileService {
    // 프로필 조회
    ProfileResponse getMyProfile();

    // 프로필 수정
    ProfileResponse updateMyProfile(UpdateProfileRequest request);
}
