package kr.it.louter.global.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.Set;

@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "oauth.frontend")
public class OAuthFrontendProperties {

    @NotBlank
    private String defaultRedirectUri;

    @NotEmpty
    private Set<String> allowedRedirectUris = Set.of();

    @Positive
    private long exchangeCodeTtlMillis = 60_000L;
}
