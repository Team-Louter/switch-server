package kr.it.louter.domain.schedule.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.exception.ValidationException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.schedule.dto.request.CreateScheduleRequest;
import kr.it.louter.domain.schedule.dto.request.ScheduleEmailRequest;
import kr.it.louter.domain.schedule.dto.request.UpdateScheduleRequest;
import kr.it.louter.domain.schedule.dto.response.ScheduleResponse;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.schedule.entity.ScheduleTarget;
import kr.it.louter.domain.schedule.entity.ScheduleUser;
import kr.it.louter.domain.schedule.exception.ScheduleNotFoundException;
import kr.it.louter.domain.schedule.repository.ScheduleRepository;
import kr.it.louter.domain.schedule.repository.ScheduleUserRepository;
import kr.it.louter.domain.schedule.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final ScheduleUserRepository scheduleUserRepository;
    private final JavaMailSender mailSender;

    @Override
    @Transactional
    public ScheduleResponse createSchedule(CreateScheduleRequest request) {
        Schedule schedule = Schedule.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .color(request.getColor())
                .scheduleUsers(new ArrayList<>())
                .build();

        scheduleRepository.save(schedule);

        Set<User> targetUsers = setTargetUsers(request.getScheduleTarget(), request.getGenerations(), request.getUserIds());
        List<ScheduleUser> scheduleUsers = targetUsers.stream()
                        .map(user -> ScheduleUser.builder()
                                        .schedule(schedule)
                                        .user(user)
                                .build())
                                .toList();
        schedule.getScheduleUsers().addAll(scheduleUsers);
        scheduleUserRepository.saveAll(scheduleUsers);
        return ScheduleResponse.from(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleResponse> getSchedules() {
        return scheduleRepository.findAll().stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ScheduleResponse getSchedule(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ScheduleNotFoundException("해당 스케쥴이 존재하지 않습니다."));

        return ScheduleResponse.from(schedule);
    }

    @Override
    @Transactional
    public ScheduleResponse updateSchedule(Long scheduleId, UpdateScheduleRequest request) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ScheduleNotFoundException("해당 스케쥴이 존재하지 않습니다."));

        schedule.setTitle(request.getTitle());
        schedule.setContent(request.getContent());
        schedule.setStartDate(request.getStartDate());
        schedule.setEndDate(request.getEndDate());
        schedule.setColor(request.getColor());

        schedule.getScheduleUsers().clear();
        Set<User> targetUsers = setTargetUsers(request.getScheduleTarget(), request.getGenerations(), request.getUserIds());
        List<ScheduleUser> newScheduleUsers = targetUsers.stream()
                .map(user -> ScheduleUser.builder()
                        .schedule(schedule)
                        .user(user)
                        .build()
                )
                .toList();
        schedule.getScheduleUsers().addAll(newScheduleUsers);
        return ScheduleResponse.from(schedule);
    }

    @Override
    @Transactional
    public void deleteSchedule(Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ScheduleNotFoundException("해당 스케쥴이 존재하지 않습니다."));
        scheduleRepository.deleteById(scheduleId);
    }

    private Set<User> setTargetUsers(ScheduleTarget scheduleTarget,
                                     List<Integer> generations,
                                     List<Long> userIds) {
        Set<User> targetUsers = new HashSet<>();
        switch (scheduleTarget) {
            case ALL -> {
                targetUsers.addAll(userRepository.findAll());
            }
            case GENERATION -> {
                if (generations == null || generations.isEmpty()) {
                    throw new ValidationException("기수를 선택해주세요");
                }

                // 기수
                targetUsers.addAll(
                        userRepository.findAllByGenerationIn(generations)
                );

                // 추가 개별 유저
                if (userIds != null && !userIds.isEmpty()) {
                    List<User> users = userRepository.findAllById(userIds);
                    if (users.size() != userIds.size()) {
                        throw new UserNotFoundException("지정한 담당자 중 존재하지 않는 유저가 있습니다.");
                    }
                    targetUsers.addAll(users);
                }
            }
            case PERSONAL -> {
                if (userIds == null || userIds.isEmpty()) {
                    throw new ValidationException("담당자를 지정해주세요");
                }
                List<User> users = userRepository.findAllById(userIds);
                if (users.size() != userIds.size()) {
                    throw new UserNotFoundException("지정한 담당자 중 존재하지 않는 유저가 있습니다.");
                }
                targetUsers.addAll(users);
            }
        }
        return targetUsers;
    }


    @Override
    public void sendScheduleReminder(ScheduleEmailRequest request) {
        SimpleMailMessage message = createMailMessage(request);
        mailSender.send(message);
        log.info("일정 알림 이메일 발송 완료 - 수신자: {}, 일정: {}",
                request.getUserName(), request.getScheduleTitle());
    }

    @Override
    @Async("taskExecutor")
    public void sendScheduleRemindersBatch(List<ScheduleEmailRequest> requests) {
        log.info("배치 이메일 발송 시작 - 총 {}개", requests.size());

        for (ScheduleEmailRequest request : requests) {
            sendWithRetry(request, 3);

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("배치 이메일 발송 완료");
    }

    private void sendWithRetry(ScheduleEmailRequest request, int maxRetry) {
        for (int attempt = 1; attempt <= maxRetry; attempt++) {
            try {
                sendScheduleReminder(request);
                return;
            } catch (Exception e) {
                log.warn("이메일 발송 실패 ({}/{}회) - 수신자: {}, 오류: {}",
                        attempt, maxRetry, request.getUserEmail(), e.getMessage());

                if (attempt < maxRetry) {
                    try {
                        Thread.sleep(2000L * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    log.error("이메일 최종 발송 실패 - 수신자: {}", request.getUserEmail());
                }
            }
        }
    }

    private SimpleMailMessage createMailMessage(ScheduleEmailRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(request.getUserEmail());
        message.setSubject("[일정 알림] " + request.getScheduleTitle());

        String content = String.format(
                "안녕하세요, %s님\n\n" +
                        "내일(%s) 예정된 일정을 안내드립니다.\n\n" +
                        "제목: %s\n" +
                        "내용: %s\n\n" +
                        "일정을 확인해주세요.\n\n" +
                        "감사합니다.",
                request.getUserName(),
                request.getScheduleDate().format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일")),
                request.getScheduleTitle(),
                request.getScheduleContent() != null ? request.getScheduleContent() : "내용 없음"
        );

        message.setText(content);
        return message;
    }
}