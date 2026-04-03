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
                        .content(ChatCompletionSystemMessageParam.Content.ofText("club content랑 schedule content를 이용해서 동아리 활동일지를 작성해줘." +
                                "인사말이나 부연 설명, 사용자의 말에 반응이나 대답도 하지말고 오직 정리만 해줘. 정리는 리스트 형식으로 해줘" +
                                "어려움을 느꼈다, 쉬웠다, 재밌었다 등등 감정이나 개인의 감정을 나타내는 말은 정리에 포함하지 마" +
                                "그리고 비슷한 파트는 한 줄에 합쳐서 써줘" +
                                "club content + schedule content를 먼저 합치고 그 이후에 비슷한 내용은 최대한 지워서 간단하게 만들고 리스트로 정리해" +
                                "그리고 백엔드 관련이면 백엔드 관련끼리, 프론트 관련이면 프론트끼리 구조화를 조금 해줘" +
                                "이 밑에는 예시야 밑에 글 같이 써주면 돼" +
                                "- 올해 전체적인 운영 방향과 커리큘럼에 대해 안내하고, 우수 스터디 평가 기준 및 진행 방식 안내\n" +
                                "- 1, 2학년 자기소개 및 질의응답을 통해 서로를 알아가는 아이스 브레이킹 진행\n" +
                                "- 본격적인 팀 프로젝트 진행 전, 기획의 중요성을 강조하고 기획 역량 향상을 위해 다양한 기획 방법에 대해 간단한 강의 및 기획 과제 안내\n" +
                                "- 자체 제작 부원 관리 및 소통 서비스 “Switch” 회원가입 및 기본 사용 방법 안내\n" +
                                "- Figma edu 설치 및 기초적인 사용법(프레임, 도형, 글자 생성) 안내\n" +
                                "- 개발 환경 구축을 위한 IntelliJ IDEA 설치 및 기본 세팅 진행"))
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