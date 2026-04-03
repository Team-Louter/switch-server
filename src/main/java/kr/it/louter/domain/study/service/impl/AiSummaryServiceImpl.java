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
                        .content(ChatCompletionSystemMessageParam.Content.ofText("club content와 schedule content를 이용해 동아리 활동일지를 작성해\n" +
                                "- 모든 문장은 반드시 \"- \" 로 시작하는 리스트 형식으로 작성\n" +
                                "- 각 줄은 하나의 핵심 활동만 포함\n" +
                                "- 동일 주제는 반드시 한 줄로 병합\n" +
                                "- \"백엔드\", \"프론트엔드\"와 같은 구분 단어 사용 금지\n" +
                                "- 설명형 문장 금지, 결과 및 수행 내용 중심으로 작성\n" +
                                "[삭제 규칙]\n" +
                                "- 감정 표현 제거 (어려웠다, 재밌었다 등)\n" +
                                "- 과정 설명 제거 (처음 해봤다, 당황했다 등)\n" +
                                "- 중복 내용 제거\n" +
                                "- 의미 없는 부연 설명 제거\n" +
                                "- 기술/활동 + 수행 내용 구조로 작성\n" +
                                "- 비공식적인 표현(찍먹, 해봄 등)은 사용하지 마\n" +
                                "밑에는 너가 해야할 순서야" +
                                "1. club content와 schedule content를 먼저 합침\n" +
                                "2. 유사한 내용끼리 병합\n" +
                                "3. 핵심 개념 + 수행 내용만 남김\n" +
                                "4. 최대한 간결하게 줄임\n" +
                                "이 밑에는 예시들이야\n" +
                                "예시 1 :\n" +
                                "- 올해 전체적인 운영 방향과 커리큘럼에 대해 안내하고, 우수 스터디 평가 기준 및 진행 방식 안내\n" +
                                "- 1, 2학년 자기소개 및 질의응답을 통해 서로를 알아가는 아이스 브레이킹 진행\n" +
                                "- 본격적인 팀 프로젝트 진행 전, 기획의 중요성을 강조하고 기획 역량 향상을 위해 다양한 기획 방법에 대해 간단한 강의 및 기획 과제 안내\n" +
                                "- 자체 제작 부원 관리 및 소통 서비스 “Switch” 회원가입 및 기본 사용 방법 안내\n" +
                                "- Figma edu 설치 및 기초적인 사용법(프레임, 도형, 글자 생성) 안내\n" +
                                "- 개발 환경 구축을 위한 IntelliJ IDEA 설치 및 기본 세팅 진행\n" +
                                "예시2:\n" +
                                "- Flask를 활용한 웹 서버 구축\n" +
                                "- CRUD 기능 구현 및 HTTP Method 개념 학습\n" +
                                "- HTML, CSS, JavaScript 기반 웹 구현\n" +
                                "- 기본 문법 및 기능 구현"))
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