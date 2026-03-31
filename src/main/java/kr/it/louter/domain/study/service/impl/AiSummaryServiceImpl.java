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
                        .content(ChatCompletionSystemMessageParam.Content.ofText("club content랑 schedule content를 이용해서 동아리 활동일지를 작성해줘. 인사말이나 부연 설명, 사용자의 말에 반응이나 대답도 하지말고 오직 정리만 해줘. 하나하나마다 줄 바꿔서 리스트 형식으로 정리 부탁해"))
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