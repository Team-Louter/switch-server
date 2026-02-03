package kr.it.louter.domain.main.service;

import kr.it.louter.domain.main.dto.response.MainMemberResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface MainService {
    @Transactional(readOnly = true)
    List<MainMemberResponse> getMembers(Integer generation);
}
