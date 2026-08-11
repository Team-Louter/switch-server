package kr.it.louter.domain.admin.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.admin.dto.request.ChangeRoleRequest;
import kr.it.louter.domain.admin.dto.request.QuitMemberRequest;
import kr.it.louter.domain.admin.dto.response.AdminResponse;
import kr.it.louter.domain.admin.repository.AdminRepository;
import kr.it.louter.domain.admin.service.AdminService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.mentoring.repository.MentoringFileRepository;
import kr.it.louter.domain.post.repository.PostFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final FileService fileService;
    private final PostFileRepository postFileRepository;
    private final MentoringFileRepository mentoringFileRepository;

    // 멤버 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<AdminResponse> getMembers(String keyword) {
        return adminRepository.searchMembers(keyword).stream().map(AdminResponse::from).toList();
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
    public AdminResponse changeRole(ChangeRoleRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("해당 유저를 찾을 수 없습니다."));
        user.setRole(request.getRole());
        userRepository.save(user);
        return AdminResponse.from(user);
    }

    // 멤버 추방
    @Override
    @Transactional
    public void QuitMembers(QuitMemberRequest request) {
        List<User> users = userRepository.findAllById(request.getUserIds());
        List<Long> userIds = users.stream()
                .map(User::getUserId)
                .toList();

        List<String> fileKeys = new ArrayList<>(users.stream()
                .map(User::getProfileImageUrl)
                .toList());

        if (!userIds.isEmpty()) {
            fileKeys.addAll(postFileRepository.findFileUrlsByUserIds(userIds));
            fileKeys.addAll(mentoringFileRepository.findFileUrlsByUserIds(userIds));
        }

        userRepository.deleteAll(users);

        fileService.deleteAfterCommit(fileKeys);
    }
}
