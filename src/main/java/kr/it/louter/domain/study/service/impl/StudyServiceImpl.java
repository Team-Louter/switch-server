package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.study.dto.request.StudyRequest;
import kr.it.louter.domain.study.dto.response.AiSummaryResponse;
import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.dto.response.StudySubmissionResponse;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.entity.SubmissionStatus;
import kr.it.louter.domain.study.exception.ForbiddenAccessException;
import kr.it.louter.domain.study.exception.InvalidFullContentException;
import kr.it.louter.domain.study.exception.StudyNotFoundException;
import kr.it.louter.domain.study.exception.SubmissionLockedException;
import kr.it.louter.domain.study.repository.StudyRepository;
import kr.it.louter.domain.study.service.AiSummaryService;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {
    private final StudyRepository studyRepository;
    private final AuthService authService;
    private final AiSummaryService aiSummaryService;
    private final UserRepository userRepository;
    private final PointService pointService;

    public String buildFullContent(String ownContent, String clubContent) {
        if (ownContent == null && clubContent == null) {
            throw new InvalidFullContentException("개인 학습일지와 동아리 학습일지 중 하나는 작성해야 합니다.");
        }

        if (ownContent == null) return clubContent;
        if (clubContent == null) return ownContent;
        else return ownContent + clubContent;
    }

    @Override
    @Transactional
    public StudyResponse createStudy(StudyRequest request) {
        User currentUser = authService.getCurrentUser();

        SubmissionStatus status = getDeadlineStatus(request.getYear(), request.getMonth(), request.getWeekNumber());

        if (status == SubmissionStatus.LOCKED) {
            throw new SubmissionLockedException("아직 작성할 수 없는 주차입니다.");
        }

        String fullContent = buildFullContent(request.getOwnContent(), request.getClubContent());
        AiSummaryResponse aiResponse = aiSummaryService.summarizeStudyLog(fullContent);

        Study study = Study.builder()
                .user(currentUser)
                .year(request.getYear())
                .month(request.getMonth())
                .weekNumber(request.getWeekNumber())
                .title(request.getTitle())
                .ownContent(request.getOwnContent())
                .clubContent(request.getClubContent())
                .fullContent(fullContent)
                .summary(aiResponse.getSummary())
                .build();

        studyRepository.save(study);
        pointService.grantPoint(
                currentUser.getUserId(),
                PointType.STUDY_CREATED,
                study.getStudyId()
        );
        return StudyResponse.from(study);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudyResponse> getStudies() {
        return studyRepository.findAll().stream()
                .map(StudyResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public List<StudyResponse> getMyStudies() {
        User currentUser = authService.getCurrentUser();

        return studyRepository.findAllByUserOrderByMonthAscWeekNumberAsc(currentUser)
                .stream()
                .map(StudyResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudySubmissionResponse> getSubmissionStatuses(Integer year, Integer month, Integer weekNumber) {
        List<User> mentees = userRepository.findAllByRole(Role.MENTEE);

        List<Study> studies = studyRepository.findAllByYearAndMonthAndWeekNumber(year, month, weekNumber);

        Map<Long, Study> studyByUserId = studies.stream()
                .collect(Collectors.toMap(study -> study.getUser().getUserId(), study -> study));

        SubmissionStatus deadlineStatus = getDeadlineStatus(year, month, weekNumber);

        return mentees.stream()
                .map(mentee -> {
                    Study study = studyByUserId.get(mentee.getUserId());

                    SubmissionStatus status = (study != null) ? SubmissionStatus.SUBMITTED : deadlineStatus;

                    return StudySubmissionResponse.from(mentee, study, weekNumber, status);
                })
                .toList();

    }

    @Override
    @Transactional(readOnly = true)
    public List<StudySubmissionResponse> getMySubmissionStatuses(Integer year, Integer month) {
        User currentUser = authService.getCurrentUser();

        int firstWeek = 1;
        int lastWeek = 6;

        Map<Integer, Study> studies = studyRepository
                .findAllByUserAndYearAndMonthOrderByWeekNumberAsc(currentUser, year, month)
                .stream()
                .collect(Collectors.toMap(Study::getWeekNumber, study -> study));

        return IntStream.rangeClosed(firstWeek, lastWeek)
                .mapToObj(weekNumber -> {
                    Study study = studies.get(weekNumber);
                    SubmissionStatus status =
                            (study != null) ? SubmissionStatus.SUBMITTED : getDeadlineStatus(year, month, weekNumber);

                    return StudySubmissionResponse.from(currentUser, study, weekNumber, status);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudyResponse getMyStudy(Integer year, Integer month, Integer weekNumber) {
        User currentUser = authService.getCurrentUser();

        Study study = studyRepository.findByUserAndYearAndMonthAndWeekNumber(currentUser, year, month, weekNumber)
                .orElseThrow(() -> new StudyNotFoundException("해당 주차에 작성된 학습일지가 없습니다."));

        return StudyResponse.from(study);
    }

    @Override
    @Transactional(readOnly = true)
    public StudyResponse getStudy(Long studyId) {
        User currentUser = authService.getCurrentUser();
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        boolean isAuthor = study.getUser().equals(currentUser);
        boolean isPrivileged = currentUser.getRole().name().equals("MENTOR") || currentUser.getRole().name().equals("LEADER");

        if (!isAuthor && !isPrivileged) {
            throw new ForbiddenAccessException("권한이 없습니다.");
        }
        return StudyResponse.from(study);
    }

    @Override
    @Transactional
    public StudyResponse updateStudy(Long studyId, StudyRequest request) {
        User currentUser = authService.getCurrentUser();
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        if (!study.getUser().equals(currentUser)) {
            throw new ForbiddenAccessException("권한이 없습니다.");
        }

        String fullContent = buildFullContent(request.getOwnContent(), request.getClubContent());
        AiSummaryResponse aiResponse = aiSummaryService.summarizeStudyLog(request.getClubContent());

        study.setTitle(request.getTitle());
        study.setOwnContent(request.getOwnContent());
        study.setClubContent(request.getClubContent());
        study.setFullContent(fullContent);
        study.updateSummary(aiResponse.getSummary());

        return StudyResponse.from(study);
    }

    @Override
    @Transactional
    public void deleteStudy(Long studyId) {
        User currentUser = authService.getCurrentUser();
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        if (!study.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("권한이 없습니다.");
        }

        studyRepository.deleteById(studyId);
    }

    private SubmissionStatus getDeadlineStatus(Integer year, Integer month, Integer weekNumber) {
        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate firstDayOfMonth = yearMonth.atDay(1);

        LocalDate calendarStart = firstDayOfMonth.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY)
        );

        LocalDate weekStart = calendarStart.plusWeeks(weekNumber - 1L);

        LocalDateTime openAt = weekStart.atStartOfDay();

        LocalDateTime deadline = weekStart
                .plusDays(6)
                .atTime(14, 30);

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        if (now.isBefore(openAt)) {
            return SubmissionStatus.LOCKED;
        }

        if (now.isAfter(deadline)) {
            return SubmissionStatus.OVERDUE;
        }
        return SubmissionStatus.PENDING;
    }
}
