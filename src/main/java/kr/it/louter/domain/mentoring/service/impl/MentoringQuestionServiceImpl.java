package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.file.service.impl.FileServiceImpl;
import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;
import kr.it.louter.domain.mentoring.entity.Mentoring;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.exception.MentoringNotFoundException;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringFileRepository;
import kr.it.louter.domain.mentoring.repository.MentoringQuestionRepository;
import kr.it.louter.domain.mentoring.repository.MentoringRepository;
import kr.it.louter.domain.mentoring.service.MentoringQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MentoringQuestionServiceImpl implements MentoringQuestionService {

    private final MentoringQuestionRepository mentoringQuestionRepository;
    private final MentoringRepository mentoringRepository;
    private final UserRepository userRepository;
    private final MentoringFileRepository mentoringFileRepository;
    private final FileService fileService;


    @Override
    @Transactional
    public QuestionResponse createQuestion(CreateQuestionRequest request) {

        Mentoring mentoring = mentoringRepository.findById(request.getMentoringId())
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        User user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("해당 유저를 찾을 수 없습니다."));

        MentoringQuestion question = MentoringQuestion.builder()
                .mentoring(mentoring)
                .user(user)
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        mentoringQuestionRepository.save(question);
        return QuestionResponse.from(question);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestions() {
        return mentoringQuestionRepository.findAll()
                .stream()
                .map(QuestionResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponse getQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        return QuestionResponse.from(question);
    }

    @Override
    @Transactional
    public QuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        question.setTitle(request.getTitle());
        question.setContent(request.getContent());

        return QuestionResponse.from(question);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        mentoringQuestionRepository.delete(question);
    }
}
