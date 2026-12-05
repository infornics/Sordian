package com.infornics.sordian.modules.governance.services;

import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serializes concurrent push transactions targeting the same repository ref
 * using both in-JVM per-ref locks and PostgreSQL row-level {@code SELECT ... FOR UPDATE}.
 */
@Service
@RequiredArgsConstructor
public class RefConcurrencyLockManager {

    private final GitRepositoryRepository gitRepositoryRepository;
    private final ConcurrentHashMap<String, ReentrantLock> refLocks = new ConcurrentHashMap<>();

    @Transactional
    public <T> T withRefLock(UUID repositoryId, String refName, Supplier<T> action) {
        String lockKey = repositoryId + ":" + refName;
        ReentrantLock lock = refLocks.computeIfAbsent(lockKey, k -> new ReentrantLock());
        lock.lock();
        try {
            if (repositoryId != null) {
                gitRepositoryRepository.findByIdForUpdate(repositoryId);
            }
            return action.get();
        } finally {
            lock.unlock();
        }
    }
}
