package kr.it.louter.domain.admin.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.admin.dto.request.ChangeRoleRequest;
import kr.it.louter.domain.admin.dto.request.QuitMemberRequest;
import kr.it.louter.domain.admin.dto.response.AdminMemberResponse;
import kr.it.louter.domain.admin.repository.MemberRepository;
import kr.it.louter.domain.admin.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('LEADER')")
public class MemberServiceImpl implements MemberService {
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;

    // 멤버 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<AdminMemberResponse> getMembers(String keyword) {
        return memberRepository.searchMembers(keyword).stream().map(AdminMemberResponse::from).toList();
    }

    // 이메일 조회
    @Override
    @Transactional(readOnly = true)
    public String getUserEmail(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("해당 유저를 찾을 수 없습니다."))
                .getUserEmail();
    }

    //역할 변경
    @Override
    @Transactional
    public AdminMemberResponse changeRole(ChangeRoleRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("해당 유저를 찾을 수 없습니다."));
        user.setRole(request.getRole());
        userRepository.save(user);
        return AdminMemberResponse.from(user);
    }

    // 멤버 추방
    @Override
    @Transactional
    public void QuitMembers(QuitMemberRequest request) {
        List<User> users = userRepository.findAllById(request.getUserIds());
        userRepository.deleteAll(users);
    }
}
