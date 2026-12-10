package com.rex.batch.skeleton.persistence.jdbc.service.main

import com.rex.batch.skeleton.dto.SampleDto
import com.rex.batch.skeleton.mapper.SampleMapper
import com.rex.batch.skeleton.persistence.jdbc.repository.main.SampleJdbcRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 샘플 JDBC 엔티티 서비스
 *
 * SQL 은 [SampleJdbcRepository] 에 있고, 이 서비스는 리포지토리 호출·트랜잭션·DTO 변환만 한다.
 */
@Transactional(readOnly = true, transactionManager = "mainTransactionManager")
@Service
class SampleJdbcEntityService(
    private val sampleJdbcRepository: SampleJdbcRepository,
    private val mapper: SampleMapper,
) {
    /**
     * ID로 샘플 조회
     */
    fun get(id: Long): SampleDto? =
        sampleJdbcRepository.findById(id).orElse(null)?.let {
            mapper.toDto(it)
        }

    /**
     * 상태별 샘플 조회
     */
    fun getAllByStatus(status: String): List<SampleDto> =
        sampleJdbcRepository.findAllByStatus(status).let {
            mapper.jdbcEntitiesToDtoList(it)
        }

    /**
     * 처리 대상 샘플 ID 목록 조회
     */
    fun getPendingSampleIds(): List<Long> = sampleJdbcRepository.findAllPendingId(STATUS_PENDING)

    /**
     * 처리 완료 상태 일괄 업데이트
     */
    @Transactional(transactionManager = "mainTransactionManager")
    fun updateStatusToCompleted(ids: List<Long>): Int {
        if (ids.isEmpty()) return 0

        return sampleJdbcRepository.updateAllStatusByIdIn(ids, STATUS_COMPLETED)
    }

    companion object {
        private const val STATUS_PENDING = "PENDING"
        private const val STATUS_COMPLETED = "COMPLETED"
    }
}