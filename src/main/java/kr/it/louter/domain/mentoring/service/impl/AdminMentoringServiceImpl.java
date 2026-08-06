package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringMentorDetailResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringMentorsResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringOverviewResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringQuestionDetailResponse;
import kr.it.louter.domain.mentoring.dto.response.MentoringFileResponse;
import kr.it.louter.domain.mentoring.entity.MentorState;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.MentoringType;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import kr.it.louter.domain.mentoring.exception.MentoringNotFoundException;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringMemberRepository;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import kr.it.louter.domain.mentoring.repository.MentoringQuestionRepository;
import kr.it.louter.domain.mentoring.service.AdminMentoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminMentoringServiceImpl implements AdminMentoringService {
    private final MentoringMemberRepository mentoringMemberRepository;
    private final MentoringQuestionRepository mentoringQuestionRepository;
    private final MentoringMessageRepository mentoringMessageRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminMentoringOverviewResponse getOverview() {
        long attentionMentors = getMentors(null, null).stream()
                .filter(mentor -> mentor.getState() != MentorState.ACTIVE)
                .count();

        return AdminMentoringOverviewResponse.builder()
                .attentionMentors(attentionMentors)
                .waitingQuestions(mentoringQuestionRepository.countByStatus(QuestionStatus.PAUSED))
                .progressQuestions(mentoringQuestionRepository.countByStatus(QuestionStatus.ACTIVE))
                .completedQuestions(mentoringQuestionRepository.countByStatus(QuestionStatus.DONE))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminMentoringMentorsResponse> getMentors(String keyword, MentorState requestedState) {
        Map<Long, List<MentoringMember>> membershipsByMentor = mentoringMemberRepository
                .findAllByRole(Role.MENTOR)
                .stream()
                .collect(Collectors.groupingBy(
                        member -> member.getUser().getUserId(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<Long> mentorIds = new ArrayList<>(membershipsByMentor.keySet());
        Map<Long, LocalDateTime> recentActivityMap = getRecentActivityMap(mentorIds);

        return membershipsByMentor.values().stream()
                .map(memberships -> toMentorResponse(
                        memberships,
                        recentActivityMap.get(memberships.get(0).getUser().getUserId())
                ))
                .filter(mentor -> containsIgnoreCase(mentor.getMentorName(), keyword))
                .filter(mentor -> requestedState == null || mentor.getState() == requestedState)
                .sorted(Comparator
                        .comparingInt((AdminMentoringMentorsResponse mentor) -> stateOrder(mentor.getState()))
                        .thenComparing(
                                AdminMentoringMentorsResponse::getRecentActivity,
                                Comparator.nullsFirst(Comparator.naturalOrder())
                        ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminMentoringMentorDetailResponse getMentorDetail(
            Long mentorId,
            String keyword,
            QuestionStatus questionStatus
    ) {
        List<MentoringMember> memberships = mentoringMemberRepository
                .findAllByUser_UserIdAndRole(mentorId, Role.MENTOR);

        if (memberships.isEmpty()) {
            throw new MentoringNotFoundException("해당 멘토를 찾을 수 없습니다.");
        }

        User mentor = memberships.get(0).getUser();
        List<MentoringQuestion> questions = getQuestions(memberships);
        List<MentoringMessage> messages = getMessages(questions);
        Map<Long, MentoringMessage> latestMessageMap = getLatestMessageMap(messages);
        Map<Long, LocalDateTime> lastAnsweredAtMap = getLastAnsweredAtMap(messages);
        LocalDateTime recentActivity = getRecentActivityMap(List.of(mentorId)).get(mentorId);

        List<AdminMentoringMentorDetailResponse.Question> questionResponses = questions.stream()
                .filter(question -> questionStatus == null || question.getStatus() == questionStatus)
                .filter(question -> containsIgnoreCase(question.getTitle(), keyword)
                        || containsIgnoreCase(question.getUser().getUserName(), keyword))
                .map(question -> AdminMentoringMentorDetailResponse.Question.builder()
                        .questionId(question.getQuestionId())
                        .title(question.getTitle())
                        .writerId(question.getUser().getUserId())
                        .writerName(question.getUser().getUserName())
                        .writerProfileImageUrl(question.getUser().getProfileImageUrl())
                        .status(question.getStatus())
                        .createdAt(question.getCreatedAt())
                        .lastAnsweredAt(lastAnsweredAtMap.get(question.getQuestionId()))
                        .build())
                .toList();

        return AdminMentoringMentorDetailResponse.builder()
                .mentorId(mentor.getUserId())
                .mentorName(mentor.getUserName())
                .profileImageUrl(mentor.getProfileImageUrl())
                .mentoringNames(getMentoringNames(memberships))
                .allQuestions(questions.size())
                .waitingAnswers(countByStatus(questions, QuestionStatus.PAUSED))
                .progressQuestions(countByStatus(questions, QuestionStatus.ACTIVE))
                .completedQuestions(countByStatus(questions, QuestionStatus.DONE))
                .recentActivity(recentActivity)
                .state(resolveMentorState(questions, latestMessageMap))
                .questions(questionResponses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminMentoringQuestionDetailResponse getQuestionDetail(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findWithDetailsByQuestionId(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        List<AdminMentoringQuestionDetailResponse.Thread> threads = new ArrayList<>();
        threads.add(AdminMentoringQuestionDetailResponse.Thread.builder()
                .id(question.getQuestionId())
                .type(MentoringType.QUESTION)
                .writerId(question.getUser().getUserId())
                .writerName(question.getUser().getUserName())
                .writerProfileImageUrl(question.getUser().getProfileImageUrl())
                .writerRole(question.getUser().getRole())
                .content(question.getContent())
                .createdAt(question.getCreatedAt())
                .files(question.getFiles().stream().map(MentoringFileResponse::from).toList())
                .build());

        mentoringMessageRepository.findAllByQuestion_QuestionIdOrderByCreatedAtAsc(questionId).stream()
                .map(message -> AdminMentoringQuestionDetailResponse.Thread.builder()
                        .id(message.getMessageId())
                        .type(MentoringType.MESSAGE)
                        .writerId(message.getUser().getUserId())
                        .writerName(message.getUser().getUserName())
                        .writerProfileImageUrl(message.getUser().getProfileImageUrl())
                        .writerRole(message.getUser().getRole())
                        .content(message.getContent())
                        .createdAt(message.getCreatedAt())
                        .files(message.getFiles().stream().map(MentoringFileResponse::from).toList())
                        .build())
                .forEach(threads::add);

        threads.sort(Comparator.comparing(AdminMentoringQuestionDetailResponse.Thread::getCreatedAt));

        return AdminMentoringQuestionDetailResponse.builder()
                .questionId(question.getQuestionId())
                .title(question.getTitle())
                .status(question.getStatus())
                .threads(threads)
                .build();
    }

    private AdminMentoringMentorsResponse toMentorResponse(
            List<MentoringMember> memberships,
            LocalDateTime recentActivity
    ) {
        User mentor = memberships.get(0).getUser();
        List<MentoringQuestion> questions = getQuestions(memberships);
        Map<Long, MentoringMessage> latestMessageMap = getLatestMessageMap(getMessages(questions));

        return AdminMentoringMentorsResponse.builder()
                .mentorId(mentor.getUserId())
                .mentorName(mentor.getUserName())
                .profileImageUrl(mentor.getProfileImageUrl())
                .mentoringNames(getMentoringNames(memberships))
                .allQuestions(questions.size())
                .waitingAnswers(countByStatus(questions, QuestionStatus.PAUSED))
                .progressQuestions(countByStatus(questions, QuestionStatus.ACTIVE))
                .completedQuestions(countByStatus(questions, QuestionStatus.DONE))
                .recentActivity(recentActivity)
                .state(resolveMentorState(questions, latestMessageMap))
                .build();
    }

    private List<MentoringQuestion> getQuestions(List<MentoringMember> memberships) {
        List<Long> mentoringIds = memberships.stream()
                .map(member -> member.getMentoring().getMentoringId())
                .distinct()
                .toList();

        if (mentoringIds.isEmpty()) {
            return List.of();
        }
        return mentoringQuestionRepository.findAllByMentoring_MentoringIdInOrderByCreatedAtDesc(mentoringIds);
    }

    private List<MentoringMessage> getMessages(List<MentoringQuestion> questions) {
        List<Long> questionIds = questions.stream().map(MentoringQuestion::getQuestionId).toList();
        if (questionIds.isEmpty()) {
            return List.of();
        }
        return mentoringMessageRepository.findAllByQuestion_QuestionIdInOrderByCreatedAtDesc(questionIds);
    }

    private Map<Long, MentoringMessage> getLatestMessageMap(List<MentoringMessage> messages) {
        return messages.stream().collect(Collectors.toMap(
                message -> message.getQuestion().getQuestionId(),
                Function.identity(),
                (latest, ignored) -> latest
        ));
    }

    private Map<Long, LocalDateTime> getLastAnsweredAtMap(List<MentoringMessage> messages) {
        return messages.stream()
                .filter(message -> message.getUser().getRole() == Role.MENTOR
                        || message.getUser().getRole() == Role.LEADER)
                .collect(Collectors.toMap(
                        message -> message.getQuestion().getQuestionId(),
                        MentoringMessage::getCreatedAt,
                        (latest, ignored) -> latest
                ));
    }

    private MentorState resolveMentorState(
            List<MentoringQuestion> questions,
            Map<Long, MentoringMessage> latestMessageMap
    ) {
        LocalDateTime oldestWaitingAt = questions.stream()
                .filter(question -> question.getStatus() == QuestionStatus.PAUSED)
                .map(question -> {
                    MentoringMessage latestMessage = latestMessageMap.get(question.getQuestionId());
                    return latestMessage == null ? question.getCreatedAt() : latestMessage.getCreatedAt();
                })
                .min(LocalDateTime::compareTo)
                .orElse(null);

        if (oldestWaitingAt == null || !oldestWaitingAt.isBefore(LocalDateTime.now().minusDays(3))) {
            return MentorState.ACTIVE;
        }
        if (!oldestWaitingAt.isBefore(LocalDateTime.now().minusDays(14))) {
            return MentorState.DELAYED;
        }
        return MentorState.INACTIVE;
    }

    private Map<Long, LocalDateTime> getRecentActivityMap(List<Long> mentorIds) {
        if (mentorIds.isEmpty()) {
            return Map.of();
        }
        return mentoringMessageRepository.findLastActivitiesByMentorIds(mentorIds).stream()
                .collect(Collectors.toMap(
                        MentoringMessageRepository.MentorLastActivity::getMentorId,
                        MentoringMessageRepository.MentorLastActivity::getLastActivityAt
                ));
    }

    private List<String> getMentoringNames(List<MentoringMember> memberships) {
        return memberships.stream()
                .map(member -> member.getMentoring().getMentoringName())
                .distinct()
                .toList();
    }

    private long countByStatus(List<MentoringQuestion> questions, QuestionStatus status) {
        return questions.stream().filter(question -> question.getStatus() == status).count();
    }

    private boolean containsIgnoreCase(String value, String keyword) {
        return keyword == null || keyword.isBlank()
                || value != null && value.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private int stateOrder(MentorState state) {
        return switch (state) {
            case INACTIVE -> 0;
            case DELAYED -> 1;
            case ACTIVE -> 2;
        };
    }
}
