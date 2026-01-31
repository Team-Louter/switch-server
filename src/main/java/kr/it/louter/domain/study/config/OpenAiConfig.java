package kr.it.louter.domain.study.config;

import com.openai.client.OpenAIClient;
import lombok.Builder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiConfig {

    @Bean
    public OpenAIClient openAIClient() {
        return OpenAIClient.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .build();
    }
}
