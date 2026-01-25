package kr.it.louter.domain.member.service;

import kr.it.louter.domain.member.dto.response.MemberResponse;

import java.util.List;

public interface MemberService {
    // 멤버 목록 조회
    List<MemberResponse> getMembers(String keyword);
}
