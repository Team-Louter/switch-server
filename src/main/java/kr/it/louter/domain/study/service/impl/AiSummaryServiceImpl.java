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
                    .model(Model.CLAUDE_3_5_HAIKU_20241022)
                    .maxTokens(1024)
                    .system("학습일지 내용 요약...")
                    .addUserMessage(content)
                    .build();

            Message message = client.messages().create(params);

            String summary = message.content().stream()
                    .filter(c -> c.isText())
                    .map(c -> c.asText().text())
                    .findFirst()
                    .orElse("요약 할 수 없습니다.");

            return new AiSummaryResponse(summary);

        } catch (Exception e) {
            System.err.println("Anthropic API 호출 중 에러 발생: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("AI 요약 중 오류 발생", e);
        }
    }
}

//
//        String summary = message.content().stream()
//                .filter(c -> c.isText())
//                .map(c -> c.asText().text())
//                .findFirst()
//                .orElse("요약 할 수 없습니다.");

//        return new AiSummaryResponse(summary);
