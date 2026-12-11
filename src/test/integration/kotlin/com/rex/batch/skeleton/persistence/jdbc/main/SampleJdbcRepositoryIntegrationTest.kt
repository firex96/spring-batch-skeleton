package com.rex.batch.skeleton.persistence.jdbc.main

import com.rex.batch.skeleton.config.IntegrationTestConfiguration
import com.rex.batch.skeleton.config.TestcontainersConfiguration
import com.rex.batch.skeleton.enums.SampleStatus
import com.rex.batch.skeleton.persistence.jdbc.repository.main.SampleJdbcRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.transaction.annotation.Transactional

/**
 * SampleJdbcRepository 의 `@Query`·`@Modifying @Query` 를 실제 MySQL(Testcontainers)에서 실행한다 — SQL·바인드·데이터소스 배선을 함께 확인한다.
 */
@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = [TestcontainersConfiguration.Initializer::class])
@Import(IntegrationTestConfiguration::class)
@org.springframework.boot.autoconfigure.EnableAutoConfiguration(
    exclude = [org.springframework.boot.quartz.autoconfigure.QuartzAutoConfiguration::class],
)
@Transactional(transactionManager = "mainTransactionManager")
class SampleJdbcRepositoryIntegrationTest(
    private val repository: SampleJdbcRepository,
    // batchJdbcTemplate 이 @Primary 라 이름으로 고른다
    @param:Qualifier("mainJdbcTemplate") private val jdbcTemplate: JdbcTemplate,
) : BehaviorSpec({
    fun insertSample(name: String, status: String, processed: Boolean, createdAt: String): Long {
        jdbcTemplate.update(
            "INSERT INTO sample (name, status, processed_at, created_at, updated_at) VALUES (?, ?, ${if (processed) "NOW(6)" else "NULL"}, ?, NOW(6))",
            name,
            status,
            createdAt,
        )
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long::class.java) ?: error("LAST_INSERT_ID 없음")
    }

    Given("처리 전 PENDING 둘(생성 역순), 처리된 PENDING 하나, COMPLETED 하나") {
        val later = insertSample("jdbc-repository-later", "PENDING", processed = false, createdAt = "2001-01-02 00:00:00")
        val earlier = insertSample("jdbc-repository-earlier", "PENDING", processed = false, createdAt = "2001-01-01 00:00:00")
        val processed = insertSample("jdbc-repository-processed", "PENDING", processed = true, createdAt = "2001-01-01 00:00:00")
        val completed = insertSample("jdbc-repository-completed", "COMPLETED", processed = false, createdAt = "2001-01-01 00:00:00")

        When("findAllPendingId 로 조회하면") {
            val ids = repository.findAllPendingId(SampleStatus.PENDING)

            Then("처리 전 PENDING 만 생성 순으로 돌려준다") {
                // 넣은 네 건 가운데 순서까지 정확히 이 둘 — 처리된 PENDING·COMPLETED 는 빠진다
                ids.filter { it in listOf(later, earlier, processed, completed) } shouldBe listOf(earlier, later)
            }
        }

        When("updateAllStatusByIdIn 으로 두 건을 COMPLETED 로 바꾸면") {
            val updated = repository.updateAllStatusByIdIn(listOf(earlier, later), SampleStatus.COMPLETED)

            Then("바뀐 행 수가 2 이고 상태·처리 시각이 남는다") {
                updated shouldBe 2
                listOf(earlier, later).forEach { id ->
                    val row = jdbcTemplate.queryForMap("SELECT status, processed_at FROM sample WHERE id = ?", id)
                    row["status"] shouldBe "COMPLETED"
                    row["processed_at"].shouldNotBeNull()
                }
            }
        }
    }

    Given("조건에 맞는 행이 없는 상태") {
        When("행이 없는 상태로 조회하고 없는 ID 를 갱신하면") {
            Then("빈 목록과 0") {
                repository.findAllPendingId(SampleStatus.FAILED).shouldBeEmpty()
                repository.updateAllStatusByIdIn(listOf(-1L), SampleStatus.COMPLETED) shouldBe 0
            }
        }
    }
})