package com.vpgh.dms.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vpgh.dms.model.dto.response.AiUsageDailyProjection;
import com.vpgh.dms.model.dto.response.AiUsageUserProjection;
import com.vpgh.dms.model.entity.DocumentSummary;

public interface DocumentSummarizeRepository extends JpaRepository<DocumentSummary, UUID> {

    Optional<DocumentSummary> findFirstByDocumentIdOrderByCreatedAtDesc(UUID documentId);

    // The usage JSON has the same shape as in chat_messages, so the sums are shared.

    @Query(value = "SELECT " + ChatMessageRepository.USAGE_DAY + " AS day, COALESCE(m.model_name, '') AS model, "
            + ChatMessageRepository.USAGE_SUMS
            + " FROM document_summaries m WHERE m.usage IS NOT NULL AND m.created_at >= :since"
            + " GROUP BY 1, 2 ORDER BY 1 DESC, 2", nativeQuery = true)
    List<AiUsageDailyProjection> sumUsageByDayAndModel(@Param("tz") String timeZone,
            @Param("since") Instant since);

    @Query(value = """
            SELECT u.id AS userId, u.email AS email,
                   TRIM(CONCAT(u.last_name, ' ', u.first_name)) AS name,
                   COALESCE(m.model_name, '') AS model,
            """ + ChatMessageRepository.USAGE_SUMS + """
            FROM document_summaries m
            JOIN users u ON u.id = m.created_by
            WHERE m.usage IS NOT NULL AND m.created_at >= :since
            GROUP BY u.id, u.email, u.last_name, u.first_name, m.model_name
            """, nativeQuery = true)
    List<AiUsageUserProjection> sumUsageByUserAndModel(@Param("since") Instant since);
}
