package kr.it.louter.domain.study.service;

import kr.it.louter.domain.study.dto.response.StudyResponse;
import org.springframework.stereotype.Service;

@Service
public interface AiSummaryService {
    private final OpenAIClient client;

    public AiSummaryService() {
        this.client = new OpenAIClientBuilder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .build();
    }

    public String summarize(String content) {

        String prompt = """
        다음 글을 한국어로 3줄 이내로 요약해줘.
        핵심만 간단하게 정리해줘.

        글:
        %s
        """.formatted(content);

        StudyResponse response = client.responses().create(
                ResponseCreateParams.builder()
                        .model("gpt-4o-mini")
                        .input(prompt)
                        .build()
        );

        return response.outputText();
    }

}
