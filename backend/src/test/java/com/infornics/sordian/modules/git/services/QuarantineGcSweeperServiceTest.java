package com.infornics.sordian.modules.git.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class QuarantineGcSweeperServiceTest {

    private final QuarantineGcSweeperService sweeper = new QuarantineGcSweeperService();

    @Test
    void sweep_deletesExpiredDirsAndKeepsFreshDirs(@TempDir Path tempDir) throws Exception {
        Path expiredDir = Files.createDirectory(tempDir.resolve("push-old"));
        Files.writeString(expiredDir.resolve("pack.tmp"), "old-data");
        Files.setLastModifiedTime(expiredDir, FileTime.from(Instant.now().minus(Duration.ofHours(2))));

        Path freshDir = Files.createDirectory(tempDir.resolve("push-fresh"));
        Files.writeString(freshDir.resolve("pack.tmp"), "fresh-data");

        int deleted = sweeper.sweep(tempDir, Duration.ofHours(1));

        assertThat(deleted).isEqualTo(1);
        assertThat(Files.exists(expiredDir)).isFalse();
        assertThat(Files.exists(freshDir)).isTrue();
    }
}
