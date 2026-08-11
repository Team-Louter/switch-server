package kr.it.louter.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "aws")
public class AwsS3Properties {
    private String region = "ap-northeast-2";
    private S3 s3 = new S3();

    @Getter
    @Setter
    public static class S3{
        private String bucket;
        private String defaultProfileKey = "profiles/default.png";
        private Duration presignedUrlExpiration = Duration.ofHours(1);
    }
}
