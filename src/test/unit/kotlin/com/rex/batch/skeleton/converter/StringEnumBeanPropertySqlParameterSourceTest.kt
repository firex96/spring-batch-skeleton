package com.rex.batch.skeleton.converter

import com.rex.batch.skeleton.enums.StringEnumFixture
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import java.sql.Types
import java.time.LocalDateTime

/** StringEnum 은 value·VARCHAR 로(이름 아님), 그 밖의 프로퍼티와 null 값은 그대로 바인딩한다. */
class StringEnumBeanPropertySqlParameterSourceTest : BehaviorSpec({
    data class Row(
        val id: Long,
        val status: StringEnumFixture,
        val previousStatus: StringEnumFixture?,
        val processedAt: LocalDateTime?,
    )

    Given("StringEnum·nullable StringEnum·일반 프로퍼티를 가진 빈") {
        val processedAt = LocalDateTime.of(2026, 12, 11, 0, 0)
        val source = StringEnumBeanPropertySqlParameterSource(Row(1L, StringEnumFixture.FIRST, null, processedAt))

        Then("StringEnum 은 value, null 은 null, 나머지는 원래 값") {
            source.getValue("status") shouldBe "first-value"
            source.getValue("previousStatus") shouldBe null
            source.getValue("id") shouldBe 1L
            source.getValue("processedAt") shouldBe processedAt
        }

        Then("StringEnum 프로퍼티는 null 이어도 VARCHAR") {
            source.getSqlType("status") shouldBe Types.VARCHAR
            source.getSqlType("previousStatus") shouldBe Types.VARCHAR
        }
    }
})