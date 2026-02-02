package kr.it.louter.domain.main.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.main.dto.response.MainMemberResponse;
import kr.it.louter.domain.main.repository.MainRepository;
import kr.it.louter.domain.main.service.MainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MainServiceImpl implements MainService {
    private final MainRepository mainRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MainMemberResponse> getMembers(Integer generation) {
        List<User> users = mainRepository.findMembersOrderByGenerationAndRoleAndHakbun(generation);
        return users.stream().map(MainMemberResponse::from).toList();
    }
}
