package com.rex.batch.skeleton.persistence.jdbc.repository.main

import com.rex.batch.skeleton.enums.SampleStatus
import com.rex.batch.skeleton.persistence.jdbc.entity.main.SampleJdbcEntity
import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * 샘플 JDBC 리포지토리 — Spring Data JDBC 가 실행하는 인터페이스 형태(`.claude/rules/conventions.md` 「데이터베이스」 4).
 * 파생 메서드로 안 되는 조회·변경은 `@Query`(변경은 `@Modifying`)로 두고 바인드 이름은 `@Param` 의 대문자 스네이크다.
 */
@Repository
interface SampleJdbcRepository : CrudRepository<SampleJdbcEntity, Long> {
    /**
     * 상태별 샘플 조회
     */
    fun findAllByStatus(status: SampleStatus): List<SampleJdbcEntity>

    /** 아직 처리하지 않은 [status] 샘플 ID — 생성 순. */
    @Query(
        """
SELECT  smp.id
FROM    sample AS smp
WHERE   smp.status = :STATUS
AND     smp.processed_at IS NULL
ORDER BY smp.created_at ASC
;
        """,
    )
    fun findAllPendingId(
        @Param("STATUS") status: SampleStatus,
    ): List<Long>

    /** [ids] 의 상태를 [status] 로 바꾸고 처리 시각을 남긴다 — 바뀐 행 수. 빈 목록은 호출하지 않는다(`IN ()`). */
    @Modifying
    @Query(
        """
UPDATE  sample AS smp
SET     smp.status = :STATUS,
        smp.processed_at = NOW(),
        smp.updated_at = NOW()
WHERE   smp.id IN (:IDS)
;
        """,
    )
    fun updateAllStatusByIdIn(
        @Param("IDS") ids: List<Long>,
        @Param("STATUS") status: SampleStatus,
    ): Int
}