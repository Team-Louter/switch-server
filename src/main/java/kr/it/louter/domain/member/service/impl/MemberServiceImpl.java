package kr.it.louter.domain.member.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.member.dto.response.MemberResponse;
import kr.it.louter.domain.member.repository.MemberRepository;
import kr.it.louter.domain.member.service.MemberService;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    private final MemberRepository memberRepository;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;
    private final FileService fileService;

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> getMembers(Integer generation, String keyword) {
        List<User> members = memberRepository.findMembers(generation, keyword);
        if (members.isEmpty()) {
            return List.of();
        }

        List<Long> memberIds = members.stream()
                .map(User::getUserId)
                .toList();
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = profileUserEquippedRepository
                .findAllByUserIds(memberIds)
                .stream()
                .collect(Collectors.toMap(ProfileUserEquipped::getUserId, Function.identity()));

        return members.stream()
                .map(user -> MemberResponse.from(
                        user,
                        equippedItemsByUserId.get(user.getUserId()),
                        fileService::resolveFileUrl
                ))
                .toList();
    }
}
