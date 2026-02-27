package kr.it.louter.domain.member.service;

import kr.it.louter.domain.member.dto.response.MemberResponse;

import java.util.List;

public interface MemberService {
    List<MemberResponse> getMembers(Integer generation, String keyword);
}
