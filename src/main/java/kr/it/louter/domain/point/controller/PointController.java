package kr.it.louter.domain.point.controller;

import io.swagger.v3.oas.annotations.Operation;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.point.dto.response.PointHistoryPageResponse;
import kr.it.louter.domain.point.service.PointService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/points")
public class PointController {
    private final AuthService authService;
    private final PointService pointService;

    @GetMapping
    @Operation(summary = "내 포인트 및 내역 조회")
    public PointHistoryPageResponse getPointHistories(
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Long userId = authService.getCurrentUser().getUserId();
        return pointService.getPointHistories(userId, pageable);
    }
}
