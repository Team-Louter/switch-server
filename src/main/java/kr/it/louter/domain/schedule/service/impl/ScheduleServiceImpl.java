package kr.it.louter.domain.schedule.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.schedule.dto.request.CreateScheduleRequest;
import kr.it.louter.domain.schedule.dto.request.UpdateScheduleRequest;
import kr.it.louter.domain.schedule.dto.response.ScheduleResponse;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.schedule.entity.ScheduleUser;
import kr.it.louter.domain.schedule.exception.ScheduleNotFoundException;
import kr.it.louter.domain.schedule.repository.ScheduleRepository;
import kr.it.louter.domain.schedule.repository.ScheduleUserRepository;
import kr.it.louter.domain.schedule.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final ScheduleUserRepository scheduleUserRepository;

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

        List<User> users = userRepository.findAllById(request.getUserIds());
        if(users.size() != request.getUserIds().size()) {
            throw new UserNotFoundException("지정한 담당자 중 존재하지 않는 유저가 있습니다.");
        }
        List<ScheduleUser> scheduleUsers = users.stream()
                .map(user -> {
                    ScheduleUser scheduleUser = ScheduleUser.builder()
                            .schedule(schedule)
                            .user(user)
                            .build();
                    schedule.getScheduleUsers().add(scheduleUser);
                    return scheduleUser;
                })
                .toList();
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
        List<User> users = userRepository.findAllById(request.getUserIds());
        if(users.size() != request.getUserIds().size()) {
            throw new UserNotFoundException("지정한 담당자 중 존재하지 않는 유저가 있습니다.");
        }
        List<ScheduleUser> newScheduleUsers = users.stream()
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
}
