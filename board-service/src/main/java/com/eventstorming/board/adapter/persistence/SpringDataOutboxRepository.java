package com.eventstorming.board.adapter.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface SpringDataOutboxRepository extends JpaRepository<OutboxEntity, String> {

    @Query("""
            select message from OutboxEntity message
            where ((message.status = :pending and message.nextAttemptAt <= :now)
                or (message.status = :processing and message.lockedUntil <= :now))
            order by message.createdAt, message.id
            """)
    List<OutboxEntity> findNextMessages(@Param("now") Instant now,
                                        @Param("pending") OutboxEntity.Status pending,
                                        @Param("processing") OutboxEntity.Status processing,
                                        Pageable pageable);

    @Modifying
    @Query("""
            update OutboxEntity message
            set message.status = :processing,
                message.leaseToken = :leaseToken,
                message.lockedUntil = :lockedUntil
            where message.id = :id
              and ((message.status = :pending and message.nextAttemptAt <= :now)
                or (message.status = :processing and message.lockedUntil <= :now))
            """)
    int claim(@Param("id") String id,
              @Param("now") Instant now,
              @Param("lockedUntil") Instant lockedUntil,
              @Param("leaseToken") String leaseToken,
              @Param("pending") OutboxEntity.Status pending,
              @Param("processing") OutboxEntity.Status processing);

    @Modifying
    @Query("""
            update OutboxEntity message
            set message.status = :published,
                message.publishedAt = :publishedAt,
                message.leaseToken = null,
                message.lockedUntil = null,
                message.lastError = null
            where message.id = :id
              and message.status = :processing
              and message.leaseToken = :leaseToken
            """)
    int markPublished(@Param("id") String id,
                      @Param("leaseToken") String leaseToken,
                      @Param("published") OutboxEntity.Status published,
                      @Param("processing") OutboxEntity.Status processing,
                      @Param("publishedAt") Instant publishedAt);

    @Modifying
    @Query("""
            update OutboxEntity message
            set message.status = :pending,
                message.attempts = message.attempts + 1,
                message.nextAttemptAt = :nextAttemptAt,
                message.leaseToken = null,
                message.lockedUntil = null,
                message.lastError = :lastError
            where message.id = :id
              and message.status = :processing
              and message.leaseToken = :leaseToken
            """)
    int scheduleRetry(@Param("id") String id,
                      @Param("leaseToken") String leaseToken,
                      @Param("pending") OutboxEntity.Status pending,
                      @Param("processing") OutboxEntity.Status processing,
                      @Param("nextAttemptAt") Instant nextAttemptAt,
                      @Param("lastError") String lastError);
}
