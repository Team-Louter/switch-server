package kr.it.louter.global.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
@ConfigurationProperties(prefix = "turnstile")
public class TurnstileProperties {
    @NotBlank
    private String secretKey;

    @NotEmpty
    private Set<String> allowedHostnames = Set.of();

    private boolean swaggerBypassEnabled = false;

    private String swaggerBypassToken = "";
}
