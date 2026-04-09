package kr.it.louter.domain.study.service.impl;

import com.openai.client.OpenAIClient;
import com.openai.models.*;
import kr.it.louter.domain.study.dto.response.AiSummaryResponse;
import kr.it.louter.domain.study.service.AiSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class AiSummaryServiceImpl implements AiSummaryService {

    private final OpenAIClient client;

    @Value("${openai.model}")
    private String model;

    @Override
    public AiSummaryResponse summarizeStudyLog(String fullContent) {

        ChatCompletionMessageParam systemMessage = ChatCompletionMessageParam.ofSystem(
                ChatCompletionSystemMessageParam.builder()
                        .content(ChatCompletionSystemMessageParam.Content.ofText("학습일지 내용이 500자 이하라면 내용의 50% 정도로 핵심만 요약해주고 500자 이상이라면 300자 이하로 핵심만 요약 부탁해. 사용자의 말에는 반응을 하거나 대답하지 말고 오직 요약만 해줘"))
                        .build()
        );

        ChatCompletionMessageParam userMessage = ChatCompletionMessageParam.ofUser(
                ChatCompletionUserMessageParam.builder()
                        .content(ChatCompletionUserMessageParam.Content.ofText(fullContent))
                        .build()
        );

        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model(model)
                .messages(List.of(systemMessage, userMessage))
                .build();

        ChatCompletion completion = client.chat().completions().create(params);

        String summary = completion.choices().get(0).message().content()
                .orElse("요약을 생성할 수 없습니다.");

        return new AiSummaryResponse(summary);
    }

    @Override
    public String generateClubActivity(String combinedContent) {
        ChatCompletionMessageParam systemMessage = ChatCompletionMessageParam.ofSystem(
                ChatCompletionSystemMessageParam.builder()
                        .content(ChatCompletionSystemMessageParam.Content.ofText(
                                "club content와 schedule content를 이용해 동아리 활동일지를 작성해\n" +

                                        "여러 사람이 작성한 내용을 하나의 공식 활동 기록으로 재구성해\n" +

                                        "[출력 형식]\n" +
                                        "- 모든 문장은 반드시 \"- \" 로 시작하는 리스트 형식\n" +
                                        "- 각 줄은 하나의 핵심 활동만 포함\n" +
                                        "- 유사하거나 중복된 내용은 반드시 하나로 병합\n" +

                                        "[작성 규칙]\n" +
                                        "- 각 문장은 '기술/개념 + 수행 내용' 구조로 작성\n" +
                                        "- '구현', '학습', '적용', '수정' 등의 표현으로 통일\n" +
                                        "- 문장 길이는 유사하게 맞춰 일관성 유지\n" +
                                        "- 여러 사람의 경험 중 공통된 내용만 남기고 개인적인 내용은 제거\n" +
                                        "- 결과 및 수행 내용 중심으로 작성\n" +

                                        "[삭제 규칙]\n" +
                                        "- 감정, 느낀 점, 의견 제거\n" +
                                        "- 개인 경험 및 주관적 판단 제거\n" +
                                        "- 과정 서술 제거\n" +
                                        "- 비공식 표현(찍먹 등) 제거\n" +

                                        "[작성 순서]\n" +
                                        "1. 모든 내용을 하나로 통합\n" +
                                        "2. 공통된 활동 기준으로 재구성\n" +
                                        "3. 유사 내용 병합\n" +
                                        "4. 핵심 활동만 남겨 간결하게 정리\n" +

                                        "예시1:\n" +
                                        "- 올해 전체적인 운영 방향과 커리큘럼에 대해 안내하고, 우수 스터디 평가 기준 및 진행 방식 안내\n" +
                                        "- 1, 2학년 자기소개 및 질의응답을 통해 서로를 알아가는 아이스 브레이킹 진행\n" +
                                        "- 본격적인 팀 프로젝트 진행 전, 기획의 중요성을 강조하고 기획 역량 향상을 위해 다양한 기획 방법에 대해 간단한 강의 및 기획 과제 안내\n" +
                                        "- 자체 제작 부원 관리 및 소통 서비스 “Switch” 회원가입 및 기본 사용 방법 안내\n" +
                                        "- Figma edu 설치 및 기초적인 사용법(프레임, 도형, 글자 생성) 안내\n" +
                                        "- 개발 환경 구축을 위한 IntelliJ IDEA 설치 및 기본 세팅 진행\n" +
                                        "예시2:\n" +
                                        "- Flask를 활용한 웹 서버 구현 및 CRUD 개념 학습과 기능 구현\n" +
                                        "- HTML, CSS, JavaScript를 활용한 웹 애플리케이션 구현\n" +
                                        "- JavaScript 문법 적용 및 기능 구현 과정에서 발생한 오류 수정"
                        ))
                        .build()
        );

        ChatCompletionMessageParam userMessage = ChatCompletionMessageParam.ofUser(
                ChatCompletionUserMessageParam.builder()
                        .content(ChatCompletionUserMessageParam.Content.ofText(combinedContent))
                        .build()
        );

        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model(model)
                .messages(List.of(systemMessage, userMessage))
                .build();

        ChatCompletion completion = client.chat().completions().create(params);

        return completion.choices().get(0).message().content()
                .orElse("활동 일지를 생성 할 수 없습니다");
    }
}