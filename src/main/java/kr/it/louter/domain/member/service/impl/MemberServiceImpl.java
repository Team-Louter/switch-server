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

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> getMembers(Integer generation, String keyword) {
        return memberRepository.findMembers(generation, keyword).stream()
                .map(MemberResponse::from)
                .toList();
    }
}
