package kr.it.louter.domain.study.service.impl;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;
import kr.it.louter.domain.study.dto.response.AiSummaryResponse;
import kr.it.louter.domain.study.service.AiSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AiSummaryServiceImpl implements AiSummaryService {

    private final AnthropicClient client;

    @Value("${anthropic.model}")
    private String model;

    @Override
    public AiSummaryResponse summarizeStudyLog(String content) {
        try {
            MessageCreateParams params = MessageCreateParams.builder()
                    .model("claude-3-5-haiku-latest")
                    .maxTokens(1024)
                    .system("학습일지 내용이 300자 이하라면 학습일지 내용의 절반 정도로 내용을 줄여서 요약해주고, 만약 300자 이상이라면 300자 이하로 내용의 핵심만 요약해줘. 사용자가 적은 글에 대답은 하지말고 요약만 부탁해")
                    .addUserMessage(content)
                    .build();

            Message message = client.messages().create(params);

            String summary = message.content().stream()
                    .filter(c -> c.isText())
                    .map(c -> c.asText().text())
                    .findFirst()
                    .orElse("요약 할 수 없습니다.");

            return new AiSummaryResponse(summary);
        }catch (Exception e) {
            System.err.println("Anthropic API 호출 중 에러 발생: " + e.getMessage());
            e.printStackTrace();
            return new AiSummaryResponse("에러발생: " + e.getMessage());
        }
    }
}
