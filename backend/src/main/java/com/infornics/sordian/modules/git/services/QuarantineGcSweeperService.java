package com.infornics.sordian.modules.git.services;

import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Periodically sweeps expired quarantine directories older than 1 hour
 * and logs disk capacity warnings when usage exceeds 80%.
 */
@Slf4j
@Service
public class QuarantineGcSweeperService {

    private static final Duration DEFAULT_MAX_AGE = Duration.ofHours(1);
    private static final double DISK_WARN_THRESHOLD_PERCENT = 80.0;

    @Value("${sordian.quarantine.root:/tmp/sordian-quarantine}")
    private String quarantineRootPath;

    @Scheduled(fixedRateString = "${sordian.quarantine.gc-interval-ms:900000}")
    public void sweepExpiredQuarantineDirs() {
        sweep(Path.of(quarantineRootPath), DEFAULT_MAX_AGE);
    }

    public int sweep(Path quarantineRoot, Duration maxAge) {
        if (!Files.exists(quarantineRoot) || !Files.isDirectory(quarantineRoot)) {
            return 0;
        }

        Instant cutoff = Instant.now().minus(maxAge);
        int deletedCount = 0;

        try (Stream<Path> entries = Files.list(quarantineRoot)) {
            for (Path entry : entries.toList()) {
                try {
                    Instant lastModified = Files.getLastModifiedTime(entry).toInstant();
                    if (lastModified.isBefore(cutoff)) {
                        deleteRecursively(entry);
                        deletedCount++;
                    }
                } catch (IOException e) {
                    log.warn("Failed to sweep quarantine entry {}: {}", entry, e.getMessage());
                }
            }
        } catch (IOException e) {
            log.warn("Failed to list quarantine root {}: {}", quarantineRoot, e.getMessage());
        }

        checkDiskQuota(quarantineRoot);
        if (deletedCount > 0) {
            log.info("Quarantine GC swept {} expired directory(ies) from {}", deletedCount, quarantineRoot);
        }
        return deletedCount;
    }

    private void checkDiskQuota(Path quarantineRoot) {
        try {
            FileStore store = Files.getFileStore(quarantineRoot);
            long total = store.getTotalSpace();
            long usable = store.getUsableSpace();
            if (total > 0) {
                double usedPercent = ((double) (total - usable) / total) * 100.0;
                if (usedPercent > DISK_WARN_THRESHOLD_PERCENT) {
                    log.warn("Quarantine disk usage high: {}% used at {}",
                            String.format("%.1f", usedPercent), quarantineRoot);
                } else {
                    log.debug("Quarantine disk usage: {}% used at {}",
                            String.format("%.1f", usedPercent), quarantineRoot);
                }
            }
        } catch (IOException e) {
            log.debug("Could not read disk quota for {}: {}", quarantineRoot, e.getMessage());
        }
    }

    private void deleteRecursively(Path root) throws IOException {
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(p);
            }
        }
    }
}
