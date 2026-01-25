package kr.it.louter.domain.member.service.impl;

import kr.it.louter.domain.member.dto.response.MemberResponse;
import kr.it.louter.domain.member.repository.MemberRepository;
import kr.it.louter.domain.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    private final MemberRepository memberRepository;

    // 멤버 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> getMembers(String keyword) {
        return memberRepository.searchMembers(keyword).stream().map(MemberResponse::from).toList();
    }
}
