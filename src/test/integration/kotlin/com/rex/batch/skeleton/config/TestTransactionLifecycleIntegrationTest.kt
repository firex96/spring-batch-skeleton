package com.rex.batch.skeleton.config

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.transaction.TestTransaction
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 통합 스펙의 테스트 트랜잭션은 최상위 컨테이너(`Given`·`Context`) 단위로 걸린다 — `KotestIntegrationProjectConfig` 의
 * `SpringExtension(SpringTestLifecycleMode.Root)` 가 정한다. `Given` 본문의 쓰기(같은 매니저에 참여)도 롤백되는지 실제 행으로 확인한다.
 *
 * ```bash
 * ./gradlew integrationTest --tests "*.config.TestTransactionLifecycleIntegrationTest"
 * ```
 */
@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = [TestcontainersConfiguration.Initializer::class])
@Import(IntegrationTestConfiguration::class)
@org.springframework.boot.autoconfigure.EnableAutoConfiguration(
    exclude = [org.springframework.boot.quartz.autoconfigure.QuartzAutoConfiguration::class],
)
@Transactional(transactionManager = "mainTransactionManager")
class TestTransactionLifecycleIntegrationTest(
    // batchJdbcTemplate 이 @Primary 라 이름으로 고른다
    @param:Qualifier("mainJdbcTemplate") private val mainJdbcTemplate: JdbcTemplate,
) : BehaviorSpec() {
    init {
        // InstancePerLeaf — 말단마다 스펙 인스턴스가 새로 생기고 Given 이 다시 실행되므로 표식도 말단마다 다르다
        val marker = "tx-lifecycle-${UUID.randomUUID()}"

        fun countOf(value: String): Int =
            mainJdbcTemplate.queryForObject("SELECT COUNT(*) FROM sample WHERE name = ?", Int::class.java, value) ?: 0

        Given("최상위 컨테이너") {
            TestTransaction.isActive() shouldBe true
            TestTransaction.isFlaggedForRollback() shouldBe true
            mainJdbcTemplate.update("INSERT INTO sample (name) VALUES (?)", marker)

            Then("첫 번째 말단 — 같은 테스트 트랜잭션이라 Given 에서 쓴 행이 보인다") {
                TestTransaction.isActive() shouldBe true
                countOf(marker) shouldBe 1
            }

            Then("두 번째 말단 — 새로 만든 스펙 인스턴스에서도 같다") {
                TestTransaction.isActive() shouldBe true
                countOf(marker) shouldBe 1
            }
        }

        // 스펙 인스턴스가 끝난 뒤 — 테스트 트랜잭션 밖에서 그 말단의 Given 쓰기가 롤백됐는지 본다
        afterSpec {
            countOf(marker) shouldBe 0
        }
    }
}