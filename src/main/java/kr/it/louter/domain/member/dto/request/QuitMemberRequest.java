package kr.it.louter.domain.member.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class QuitMemberRequest {
    private List<Long> userIds;
}
