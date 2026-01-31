package kr.it.louter.domain.study.service.impl;

import com.openai.client.OpenAIClient;
import com.openai.models.ChatCompletion;
import com.openai.models.ChatCompletionCreateParams;
import com.openai.models.ChatCompletionMessageParam;
import com.openai.models.ChatCompletionSystemMessageParam;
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
    public AiSummaryResponse summarizeStudyLog(String content) {
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model(model)
                .addMessage(ChatCompletionCreateParams.Message.builder()
                        .role(ChatCompletionCreateParams.Message.Role.SYSTEM)
                        .content("너는 학습일지 요약 전문가야. 내용을 300자 이하로 핵심만 요약해줘.")
                        .build())
                .addMessage(ChatCompletionCreateParams.Message.builder()
                        .role(ChatCompletionCreateParams.Message.Role.USER)
                        .content(content)
                        .build())
                .build();

        ChatCompletion completion = client.chat().completions().create(params);

        String summary = completion.choices().get(0).message().content()
                .orElse("요약을 생성할 수 없습니다.");

        return new AiSummaryResponse(summary);
    }
}


