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
                    .model("claude-3-haiku-20240307")
                    .maxTokens(1024)
                    .system("답변에는 오직 요약본만 출력\n" +
                            "요약 규칙\n" +
                            "1. 내용이 300자 미만인 경우: \n" +
                            "   - 원문의 핵심을 유지하되, 분량을 원문의 약 50% 수준으로 압축하세요.\n" +
                            "2. 내용이 300자 이상인 경우: \n" +
                            "   - 전체 내용의 핵심 키워드를 포함하여 300자 이하로 요약하세요.\n" +
                            "\n" +
                            "주의사항\n" +
                            "사용자의 글에 대해 \"알겠습니다\", \"요약해 드릴게요\"와 같은 답변이나 인사를 절대 하지 마세요.\n" +
                            "오직 요약된 텍스트만 결과값으로 제시하세요.\n" +
                            "그리고 ~ 한것 같습니다 같은 추측하는 말 하지마\n" +
                            "그리고 사용자가 뭘 했다 하고 기뻐하든 슬퍼하던 그 감정에 축하하거나 위로 하지마\n" +
                            "요약한 내용 앞에 \"요약:\", 요약본 등 요약한 내용이란거 표시하지 마\n" +
                            "그리고 리스트 처럼 \"-\" 같은거 쓰지마"
                    )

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
