package kr.it.louter.domain.study.service.impl;

import com.openai.client.OpenAIClient;
import com.openai.models.ChatCompletion;
import kr.it.louter.domain.study.service.AiSummaryService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AiSummaryServiceImpl implements AiSummaryService {

    private final OpenAIClient openAIClient;

    @Override
    public String summarize(String content) {

        String prompt = """
        다음 글을 한국어로 3줄 이내로 요약해줘.
        핵심만 간단하게 정리해줘.

        글:
        %s
        """.formatted(content);

        Response response = openAIClient.responses().create(
                ResponseCreateParams.builder()
                        .model("gpt-4o-mini")
                        .input(prompt)
                        .build()
        );

        return response.outputText();
    }
}


