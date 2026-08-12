package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.mentoring.dto.response.*;
import kr.it.louter.domain.mentoring.entity.*;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringMemberRepository;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import kr.it.louter.domain.mentoring.repository.MentoringQuestionRepository;
import kr.it.louter.domain.mentoring.service.AdminMentoringService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminMentoringServiceImpl implements AdminMentoringService {
    private UserRepository userRepository;
    private MentoringMemberRepository memberRepository;
    private MentoringQuestionRepository questionRepository;
    private MentoringMessageRepository messageRepository;
    private FileService fileService;

    @Override
    public AdminMentoringOverviewResponse getOverview() {
        int attentionMentors = (int)loadMentors()
                .stream()
                .filter(mentor -> (mentor.getState() == MentorState.DELAYED)
                        || (mentor.getState() == MentorState.INACTIVE))
                .count();

        return AdminMentoringOverviewResponse.builder()
                .attentionMentors(attentionMentors)
                .waitingQuestions(questionRepository.countByStatus(QuestionStatus.PAUSED))
                .progressQuestions(questionRepository.countByStatus(QuestionStatus.ACTIVE))
                .completedQuestions(questionRepository.countByStatus(QuestionStatus.DONE))
                .build();
    }

    @Override
    public List<AdminMentoringMentorsResponse> getMentors(String mentorName, MentorState state) {
        return loadMentors()
                .stream()
                .filter(mentor -> {
                    if (mentorName == null || mentorName.isBlank()) {
                        return true;
                    }
                    String userName = mentor.getUser().getUserName();
                    return userName != null && userName.toLowerCase().contains(mentorName.toLowerCase());
                })
                .filter(mentor -> (state == null) || (mentor.getState() == state))
                .sorted(Comparator.comparing(
                                MentorData::getRecentActivity,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                )
                .map(mentor -> {
                    User user = mentor.getUser();

                    int waitingAnswers = countWaitingQuestions(mentor.getQuestions(), user.getUserId());

                    return AdminMentoringMentorsResponse.builder()
                            .mentorId(user.getUserId())
                            .mentorName(user.getUserName())
                            .profileImageUrl(fileService.resolveFileUrl(user.getProfileImageUrl()))
                            .majors(user.getMajors())
                            .allQuestions(mentor.getQuestions().size())
                            .waitingAnswers(waitingAnswers)
                            .recentActivity(mentor.getRecentActivity())
                            .state(mentor.getState())
                            .build();
                })
                .toList();
    }

    @Override
    public AdminMentoringMentorDetailResponse getMentorDetail(
            Long mentorId,
            String questionTitle,
            QuestionStatus status
    ) {
        MentorData mentor = loadMentors().stream()
                .filter(data -> data.getUser()
                        .getUserId()
                        .equals(mentorId)
                )
                .findFirst()
                .orElseThrow(() -> new UserNotFoundException("해당 멘토를 찾을 수 없습니다."));

        Map<Long, List<MentoringMessage>> messagesByQuestion = getMessagesByQuestion(mentor.getQuestions());

        List<AdminMentoringMentorDetailResponse.Question> questions =
                mentor.getQuestions().stream()
                        .filter(question -> {
                            if (questionTitle == null || questionTitle.isBlank()) {
                                return true;
                            }
                            return question.getTitle()
                                    .toLowerCase()
                                    .contains(questionTitle.toLowerCase());
                        })
                        .filter(question -> (status == null)
                                        || (question.getStatus() == status)
                        )
                        .map(question -> {
                            User writer = question.getUser();

                            List<MentoringMessage> messages = messagesByQuestion
                                    .getOrDefault(
                                            question.getQuestionId(),
                                            List.of()
                                    );

                            return AdminMentoringMentorDetailResponse
                                    .Question
                                    .builder()
                                    .questionId(question.getQuestionId())
                                    .title(question.getTitle())
                                    .writerId(writer.getUserId())
                                    .writerName(writer.getUserName())
                                    .writerProfileImageUrl(fileService.resolveFileUrl(writer.getProfileImageUrl()))
                                    .createdAt(question.getCreatedAt())
                                    .lastAnsweredAt(getLastAnsweredAt(question, messages))
                                    .status(question.getStatus())
                                    .build();
                        })
                        .toList();

        User user = mentor.getUser();

        return AdminMentoringMentorDetailResponse.builder()
                .mentorId(user.getUserId())
                .mentorName(user.getUserName())
                .profileImageUrl(fileService.resolveFileUrl(user.getProfileImageUrl()))
                .majors(user.getMajors())
                .allQuestions(mentor.getQuestions().size())
                .waitingAnswers(countWaitingQuestions(
                        mentor.getQuestions(),
                        user.getUserId())
                )
                .recentActivity(mentor.getRecentActivity())
                .state(mentor.getState())
                .questions(questions)
                .build();
    }

    @Override
    public AdminMentoringQuestionDetailResponse getQuestionDetail(
            Long questionId
    ) {
        MentoringQuestion question = questionRepository
                .findDetailByQuestionId(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("질문을 찾을 수 없습니다."));

        List<MentoringMessage> messages =
                messageRepository.findAllByQuestion_QuestionIdOrderByCreatedAtAsc(questionId);

        return AdminMentoringQuestionDetailResponse.builder()
                .question(MentoringQuestionResponse.from(question, fileService::resolveFileUrl))
                .messages(messages.stream()
                        .map(message ->
                                        MentoringMessageResponse.from(message, fileService::resolveFileUrl)
                                )
                        .toList()
                )
                .build();
    }

    private List<MentorData> loadMentors() {
        List<User> mentors = userRepository.findAllByRole(Role.MENTOR);

        List<MentoringMember> mentorMembers = memberRepository.findAllByRole(Role.MENTOR);

        Map<Long, List<MentoringMember>> membersByMentorId = mentorMembers
                .stream()
                .collect(Collectors.groupingBy(member -> member.getUser().getUserId()));

        List<Long> mentorIds = mentors.stream()
                .map(User::getUserId)
                .toList();

        Map<Long, LocalDateTime> recentActivities = getRecentActivities(mentorIds);

        List<MentorData> result = new ArrayList<>();

        for (User mentor : mentors) {
            List<MentoringMember> members = membersByMentorId.getOrDefault(mentor.getUserId(), List.of());

            List<Long> mentoringIds = members.stream()
                    .map(member ->
                            member.getMentoring().getMentoringId()
                    )
                    .distinct()
                    .toList();

            List<MentoringQuestion> questions = getQuestions(mentoringIds);

            Map<Long, MentoringMessage> latestMessages = getLatestMessages(questions);

            MentorState mentorState =
                    calculateMentorState(
                            mentor.getUserId(),
                            questions,
                            latestMessages
                    );

            result.add(
                    new MentorData(
                            mentor,
                            questions,
                            recentActivities.get(
                                    mentor.getUserId()
                            ),
                            mentorState
                    )
            );
        }

        return result;
    }

    private List<MentoringQuestion> getQuestions(
            List<Long> mentoringIds
    ) {
        if (mentoringIds.isEmpty()) {
            return List.of();
        }

        return questionRepository
                .findAllByMentoring_MentoringIdInOrderByCreatedAtDesc(
                        mentoringIds
                );
    }

    private Map<Long, LocalDateTime> getRecentActivities(
            List<Long> mentorIds
    ) {
        if (mentorIds.isEmpty()) {
            return Map.of();
        }

        return messageRepository
                .findRecentActivities(
                        mentorIds,
                        Role.MENTOR
                )
                .stream()
                .collect(
                        Collectors.toMap(
                                MentoringMessageRepository
                                        .MentorRecentActivity
                                        ::getMentorId,
                                MentoringMessageRepository
                                        .MentorRecentActivity
                                        ::getRecentActivity
                        )
                );
    }

    private Map<Long, MentoringMessage> getLatestMessages(
            List<MentoringQuestion> questions
    ) {
        List<Long> questionIds = questions.stream()
                .map(MentoringQuestion::getQuestionId)
                .toList();

        if (questionIds.isEmpty()) {
            return Map.of();
        }

        return messageRepository
                .findAllByQuestion_QuestionIdInOrderByCreatedAtDesc(
                        questionIds
                )
                .stream()
                .collect(
                        Collectors.toMap(
                                message ->
                                        message.getQuestion()
                                                .getQuestionId(),
                                Function.identity(),
                                (first, second) -> first
                        )
                );
    }

    private Map<Long, List<MentoringMessage>>
    getMessagesByQuestion(
            List<MentoringQuestion> questions
    ) {
        List<Long> questionIds = questions.stream()
                .map(MentoringQuestion::getQuestionId)
                .toList();

        if (questionIds.isEmpty()) {
            return Map.of();
        }

        return messageRepository
                .findAllByQuestion_QuestionIdInOrderByCreatedAtDesc(
                        questionIds
                )
                .stream()
                .collect(
                        Collectors.groupingBy(
                                message ->
                                        message.getQuestion()
                                                .getQuestionId()
                        )
                );
    }

    private boolean isWaitingForMentor(
            MentoringQuestion question,
            Long mentorId
    ) {
        return question.getStatus() == QuestionStatus.PAUSED
                && !question.getUser()
                .getUserId()
                .equals(mentorId);
    }

    private int countWaitingQuestions(
            List<MentoringQuestion> questions,
            Long mentorId
    ) {
        return (int) questions.stream()
                .filter(question ->
                        isWaitingForMentor(
                                question,
                                mentorId
                        )
                )
                .count();
    }

    private MentorState calculateMentorState(
            Long mentorId,
            List<MentoringQuestion> questions,
            Map<Long, MentoringMessage> latestMessages
    ) {
        LocalDateTime oldestWaitingAt =
                questions.stream()
                        .filter(question -> isWaitingForMentor(question, mentorId))
                        .map(question -> {
                            MentoringMessage latestMessage = latestMessages.get(question.getQuestionId());

                            if (latestMessage == null) {
                                return question.getCreatedAt();
                            }

                            return latestMessage.getCreatedAt();
                        })
                        .min(LocalDateTime::compareTo)
                        .orElse(null);

        if (oldestWaitingAt == null) {
            return MentorState.ACTIVE;
        }

        LocalDateTime now = LocalDateTime.now();

        if (oldestWaitingAt.isBefore(now.minusDays(14))) {
            return MentorState.INACTIVE;
        }

        if (oldestWaitingAt.isBefore(now.minusDays(3))) {
            return MentorState.DELAYED;
        }
        return MentorState.ACTIVE;
    }

    private LocalDateTime getLastAnsweredAt(MentoringQuestion question, List<MentoringMessage> messages) {
        Long questionerId = question.getUser().getUserId();

        return messages.stream()
                .filter(message ->
                        !message.getUser()
                            .getUserId()
                            .equals(questionerId)
                )
                .map(MentoringMessage::getCreatedAt)
                .max(LocalDateTime::compareTo)
                .orElse(null);
    }

    @Getter
    @AllArgsConstructor
    private static class MentorData {
        private User user;
        private List<MentoringQuestion> questions;
        private LocalDateTime recentActivity;
        private MentorState state;
    }

}
