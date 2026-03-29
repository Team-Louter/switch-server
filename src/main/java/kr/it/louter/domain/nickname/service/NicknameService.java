package kr.it.louter.domain.nickname.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.nickname.entity.AnonymousNicknameMapping;
import kr.it.louter.domain.nickname.exception.InsufficientNicknameException;
import kr.it.louter.domain.nickname.repository.AnonymousNicknameMappingRepository;
import kr.it.louter.domain.post.entity.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class NicknameService {
    private static final List<String> ADJECTIVES = List.of(
            "빠른", "정확한", "효율적인", "강력한", "인상적인", "논리적인", "완벽한", "성장하는",
            "야근하는", "리팩토링하는", "로그보는", "디버깅 중인", "커밋메시지 고민하는",
            "창의적인", "삽질 중인", "빌드 중인", "버그랑 싸우는", "복붙하는",
            "야망있는", "안정적인", "똑똑한", "기술적인", "날카로운", "조용한", "차분한",
            "카페인 중독", "몬스터 마시는", "밤샘하는", "AI 돌리는", "코드리뷰 기다리는",
            "마감 앞둔", "충돌난", "강제푸시한", "배포 중인", "왜 되는지 모르는", "영혼없는",
            "도전하는", "따뜻한", "신비로운", "자유로운", "부드러운", "유연한", "고독한",
            "버그잡는", "집가고싶은", "멘탈나간", "코드리뷰하는", "졸린", "배고픈",
            "PR 올리는", "머지 중인", "히스토리 꼬인", "왜 안되는지 모르는", "핫픽스 중인"
    );

    private static final List<String> FIELDS = List.of(
            "프론트엔드", "안드로이드", "게임", "DevOps", "블록체인", "시스템", "컴퓨터비전",
            "백엔드", "iOS", "임베디드", "클라우드", "UI/UX", "자연어처리",
            "풀스택", "크로스플랫폼", "AI", "정보보안", "데이터", "네트워크"
    );

    private static final List<String> ROLES = List.of(
            "개발자", "QA", "기획자", "장인",
            "디자이너", "엔지니어", "연구원",
            "PM", "PO", "마스터"
    );

    private final AnonymousNicknameMappingRepository mappingRepository;

    @Transactional
    public String getOrCreateNickname(User user, Post post) {
        Optional<AnonymousNicknameMapping> existing =
                mappingRepository.findByUser_UserIdAndPost_PostId(user.getUserId(), post.getPostId());

        if (existing.isPresent()) {
            return existing.get().getNickname();
        }

        Set<String> usedNicknames = mappingRepository.findAllUsedNicknames();
        String nickname = generate(usedNicknames);

        mappingRepository.save(AnonymousNicknameMapping.builder()
                .post(post)
                .user(user)
                .nickname(nickname)
                .build());
        return nickname;
    }

    private String generate(Set<String> usedNicknames) {
        for (int i = 0; i < 100; i++) {
            String candidate = random(ADJECTIVES) + " " + random(FIELDS) + " " + random(ROLES);
            if (!usedNicknames.contains(candidate)) {
                return candidate;
            }
        }
        throw new InsufficientNicknameException("사용 가능한 닉네임이 부족합니다.");
    }

    private String random(List<String> list) {
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }
}
