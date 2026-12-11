package com.rex.batch.skeleton.persistence.jdbc.service.main

import com.rex.batch.skeleton.enums.SampleStatus
import com.rex.batch.skeleton.mapper.SampleMapper
import com.rex.batch.skeleton.persistence.jdbc.repository.main.SampleJdbcRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

/**
 * [SampleJdbcEntityService] 가 SQL 없이 [SampleJdbcRepository] 에 위임하는지 — 빈 ID 목록은 리포지토리를 부르지 않는다(`IN ()` 회피).
 */
class SampleJdbcEntityServiceUnitTest : BehaviorSpec({
    val repository = mockk<SampleJdbcRepository>()
    val service = SampleJdbcEntityService(repository, mockk<SampleMapper>())

    Given("빈 ID 목록") {
        When("updateStatusToCompleted 를 부르면") {
            val updated = service.updateStatusToCompleted(emptyList())

            Then("0 이고 리포지토리를 부르지 않는다") {
                updated shouldBe 0
                verify(exactly = 0) { repository.updateAllStatusByIdIn(any(), any()) }
            }
        }
    }

    Given("ID 두 개") {
        every { repository.updateAllStatusByIdIn(listOf(1L, 2L), SampleStatus.COMPLETED) } returns 2

        When("updateStatusToCompleted 를 부르면") {
            val updated = service.updateStatusToCompleted(listOf(1L, 2L))

            Then("COMPLETED 로 바꾼 행 수를 돌려준다") {
                updated shouldBe 2
            }
        }
    }

    Given("처리 대상 조회") {
        every { repository.findAllPendingId(SampleStatus.PENDING) } returns listOf(3L, 4L)

        When("getAllPendingId 를 부르면") {
            Then("PENDING 상태로 리포지토리에 묻는다") {
                service.getAllPendingId() shouldBe listOf(3L, 4L)
            }
        }
    }
})