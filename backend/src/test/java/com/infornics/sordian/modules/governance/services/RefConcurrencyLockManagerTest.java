package com.infornics.sordian.modules.governance.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RefConcurrencyLockManagerTest {

    @Mock
    private GitRepositoryRepository gitRepositoryRepository;

    @InjectMocks
    private RefConcurrencyLockManager lockManager;

    @Test
    void withRefLock_sameRef_serializesConcurrentExecution() throws Exception {
        UUID repoId = UUID.randomUUID();
        AtomicInteger activeCount = new AtomicInteger(0);
        AtomicInteger maxConcurrent = new AtomicInteger(0);
        CountDownLatch startLatch = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<String> f1 = pool.submit(() -> {
            startLatch.await();
            return lockManager.withRefLock(repoId, "refs/heads/main", () -> {
                int current = activeCount.incrementAndGet();
                maxConcurrent.updateAndGet(m -> Math.max(m, current));
                try {
                    Thread.sleep(60);
                } catch (InterruptedException ignored) {
                }
                activeCount.decrementAndGet();
                return "done-1";
            });
        });

        Future<String> f2 = pool.submit(() -> {
            startLatch.await();
            return lockManager.withRefLock(repoId, "refs/heads/main", () -> {
                int current = activeCount.incrementAndGet();
                maxConcurrent.updateAndGet(m -> Math.max(m, current));
                try {
                    Thread.sleep(60);
                } catch (InterruptedException ignored) {
                }
                activeCount.decrementAndGet();
                return "done-2";
            });
        });

        startLatch.countDown();
        assertThat(f1.get()).isEqualTo("done-1");
        assertThat(f2.get()).isEqualTo("done-2");
        assertThat(maxConcurrent.get()).isEqualTo(1);
        verify(gitRepositoryRepository, org.mockito.Mockito.times(2)).findByIdForUpdate(repoId);
        pool.shutdown();
    }
}
