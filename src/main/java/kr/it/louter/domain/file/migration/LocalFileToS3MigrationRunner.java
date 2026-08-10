package kr.it.louter.domain.file.migration;

import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.global.properties.AwsS3Properties;
import kr.it.louter.global.properties.FileStorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "file.migration",
        name = "enabled",
        havingValue = "true"
)
public class LocalFileToS3MigrationRunner implements ApplicationRunner {
    private static final List<MigrationTarget> TARGETS = List.of(
            new MigrationTarget(
                    "post_files",
                    "file_id",
                    "file_url",
                    "posts"
            ),
            new MigrationTarget(
                    "mentoring_files",
                    "file_id",
                    "file_url",
                    "files"
            ),
            new MigrationTarget(
                    "users",
                    "user_id",
                    "profile_image_url",
                    "profiles"
            )
    );

    private final JdbcTemplate jdbcTemplate;
    private final S3Client s3Client;
    private final AwsS3Properties awsS3Properties;
    private final FileStorageProperties fileStorageProperties;
    private final FileService fileService;

    @Override
    public void run(ApplicationArguments args) {
        boolean dryRun =
                fileStorageProperties.getMigration().isDryRun();

        log.info("로컬 파일 S3 마이그레이션 시작. dryRun={}", dryRun);

        TARGETS.forEach(target -> migrateTable(target, dryRun));

        log.info("로컬 파일 S3 마이그레이션 종료. dryRun={}", dryRun);
    }

    private void migrateTable(
            MigrationTarget target,
            boolean dryRun
    ) {
        String selectSql = """
                select %s as row_id, %s as stored_value
                from %s
                where %s is not null
                  and trim(%s) <> ''
                """.formatted(
                target.idColumn(),
                target.valueColumn(),
                target.table(),
                target.valueColumn(),
                target.valueColumn()
        );

        jdbcTemplate.query(selectSql, rs -> {
            long rowId = rs.getLong("row_id");
            String oldValue = rs.getString("stored_value");

            try {
                migrateOne(target, rowId, oldValue, dryRun);
            } catch (Exception e) {
                log.warn(
                        "파일 마이그레이션 실패. table={}, id={}",
                        target.table(),
                        rowId,
                        e
                );
            }
        });
    }

    private void migrateOne(
            MigrationTarget target,
            long rowId,
            String oldValue,
            boolean dryRun
    ) throws Exception {
        if (!StringUtils.hasText(oldValue)) {
            return;
        }

        if (fileService.isManagedS3Key(oldValue)) {
            log.info(
                    "이미 S3 Key입니다. table={}, id={}",
                    target.table(),
                    rowId
            );
            return;
        }

        Path localFile = resolveLocalFile(oldValue);

        if (!Files.isRegularFile(localFile)) {
            log.warn(
                    "로컬 파일이 없습니다. table={}, id={}, path={}",
                    target.table(),
                    rowId,
                    localFile
            );
            return;
        }

        String s3Key = createDeterministicKey(
                target,
                rowId,
                oldValue,
                localFile
        );

        String contentType = Files.probeContentType(localFile);
        if (!StringUtils.hasText(contentType)) {
            contentType = "application/octet-stream";
        }

        log.info(
                "마이그레이션 대상. table={}, id={}, key={}, dryRun={}",
                target.table(),
                rowId,
                s3Key,
                dryRun
        );

        if (dryRun) {
            return;
        }

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(awsS3Properties.getS3().getBucket())
                        .key(s3Key)
                        .contentType(contentType)
                        .contentLength(Files.size(localFile))
                        .build(),
                RequestBody.fromFile(localFile)
        );

        String updateSql = """
                update %s
                set %s = ?
                where %s = ?
                  and %s = ?
                """.formatted(
                target.table(),
                target.valueColumn(),
                target.idColumn(),
                target.valueColumn()
        );

        int updated = jdbcTemplate.update(
                updateSql,
                s3Key,
                rowId,
                oldValue
        );

        if (updated == 1) {
            log.info(
                    "파일 마이그레이션 완료. table={}, id={}, key={}",
                    target.table(),
                    rowId,
                    s3Key
            );
        } else {
            log.warn(
                    "DB 값이 변경되어 업데이트하지 않았습니다. table={}, id={}",
                    target.table(),
                    rowId
            );
        }
    }

    private Path resolveLocalFile(String storedValue) {
        String candidate = storedValue.trim();

        try {
            URI uri = URI.create(candidate);
            String rawPath = uri.getRawPath();

            if (StringUtils.hasText(rawPath)) {
                String decodedPath = UriUtils.decode(
                        rawPath,
                        StandardCharsets.UTF_8
                );

                String downloadPrefix = "/files/download/";
                int index = decodedPath.indexOf(downloadPrefix);

                candidate = index >= 0
                        ? decodedPath.substring(
                        index + downloadPrefix.length()
                )
                        : decodedPath;
            }
        } catch (IllegalArgumentException ignored) {
            candidate = UriUtils.decode(
                    candidate,
                    StandardCharsets.UTF_8
            );
        }

        candidate = candidate.replace('\\', '/');
        candidate = StringUtils.cleanPath(candidate);

        while (candidate.startsWith("/")) {
            candidate = candidate.substring(1);
        }

        Path relativePath = Paths.get(candidate).normalize();

        if (relativePath.isAbsolute()
                || relativePath.startsWith("..")) {
            throw new IllegalArgumentException(
                    "허용되지 않은 로컬 파일 경로입니다."
            );
        }

        Path root = Paths.get(
                fileStorageProperties.getUploadDir()
        ).toAbsolutePath().normalize();

        Path localFile = root.resolve(relativePath).normalize();

        if (!localFile.startsWith(root)) {
            throw new IllegalArgumentException(
                    "업로드 디렉토리 외부 파일입니다."
            );
        }

        return localFile;
    }

    private String createDeterministicKey(
            MigrationTarget target,
            long rowId,
            String oldValue,
            Path localFile
    ) {
        String source = target.table()
                + ":"
                + rowId
                + ":"
                + oldValue;

        String uuid = UUID.nameUUIDFromBytes(
                source.getBytes(StandardCharsets.UTF_8)
        ).toString();

        String extension = StringUtils.getFilenameExtension(
                localFile.getFileName().toString()
        );

        String suffix = StringUtils.hasText(extension)
                ? "." + extension.toLowerCase(Locale.ROOT)
                : "";

        return target.prefix() + "/" + uuid + suffix;
    }

    private record MigrationTarget(
            String table,
            String idColumn,
            String valueColumn,
            String prefix
    ) {
    }
}
