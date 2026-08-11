package kr.it.louter.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "file")
@Getter
@Setter
public class FileStorageProperties {
    private Migration migration = new Migration();
    private String uploadDir;
    private DataSize maxSize = DataSize.ofMegabytes(500);
    private List<String> allowedExtensions;
    private List<String> allowedContentTypes;

    @Getter
    @Setter
    public static class Migration {
        private boolean enabled = false;
        private boolean dryRun = true;
    }
}
