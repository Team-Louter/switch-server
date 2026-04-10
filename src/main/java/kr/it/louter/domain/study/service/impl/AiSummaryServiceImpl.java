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

                                        "여러 사람이 작성한 내용을 개별 학생의 경험이 아닌, 해당 시간에 진행된 공통 활동 기준으로 하나의 공식 활동 기록으로 재작성해\n" +

                                        "[출력 형식]\n" +
                                        "- 모든 문장은 반드시 \"- \" 로 시작하는 리스트 형식\n" +
                                        "- 각 줄은 하나의 핵심 활동만 포함\n" +
                                        "- 유사하거나 중복된 내용은 반드시 하나로 병합\n" +

                                        "[작성 규칙]\n" +
                                        "- 문장은 '~안내', '~진행', '~구현', '~제작'과 같은 형태로 서술로 작성\n" +
                                        "- '무엇을 했다'가 아니라 '어떤 활동이 진행되었는지' 기준으로 작성\n" +
                                        "- 각 문장은 '기술/개념 + 수행 내용' 구조로 작성\n" +
                                        "- 문장 길이는 유사하게 맞춰 일관성 유지\n" +
                                        "- 여러 사람의 경험 중 공통된 내용만 남기고 개인적인 내용은 제거\n" +
                                        "- 결과 및 수행 내용 중심으로 작성\n" +
                                        "- 각 활동은 반드시 독립된 한 줄로 작성하고, 두 개 이상의 활동을 하나의 문장으로 합치지 말 것\n" +
                                        "- 결과는 최소 5줄 이상 작성할 것\n" +
                                        "- 출력은 예시와 동일한 수준으로 세분화할 것\n" +
                                        "- 요약하지 말고 활동을 분해하여 나열할 것\n" +

                                        "[삭제 규칙]\n" +
                                        "- 감정, 느낀 점, 의견 제거\n" +
                                        "- 개인 경험 및 주관적 판단 제거\n" +
                                        "- 불필요한 과정 서술 제거 (개인 경험이나 세부 과정 제외)\n" +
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
                                        "- 파이썬 Flask에 대한 설명 및 이를 활용한 서버 구현\n" +
                                        "- CRUD 및 HTTP Method 개념 설명\n" +
                                        "- CRUD 중 생성과 읽기 기능 구현\n" +
                                        "- 프론트엔드 기본 개념 설명 (파일 형태, 컴포넌트 등)\n" +
                                        "- HTML, CSS, JavaScript를 활용한 계산기 제작\n" +
                                        "- 편리한 vs code 플러그인 추천 및 설정\n"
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