package com.rex.batch.skeleton.converter

import com.rex.batch.skeleton.enums.SampleStatus
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

/** 샘플 상태 변환기 — 컬럼 문자열은 StringEnumUtil.fromValue 로만 읽는다(미등록 값은 예외). */
class SampleStatusConverterTest : BehaviorSpec({
    val jpa = SampleStatusConverter()
    val jdbcReading = SampleStatusReadingConverter()

    Given("SampleStatus 네 값") {
        Then("JPA 변환기와 JDBC 읽기 변환기가 컬럼 문자열과 왕복한다") {
            SampleStatus.entries.forEach { status ->
                jpa.convertToDatabaseColumn(status) shouldBe status.value
                jpa.convertToEntityAttribute(status.value) shouldBe status
                jdbcReading.convert(status.value) shouldBe status
            }
        }
    }

    Given("등록되지 않은 컬럼 문자열") {
        Then("두 변환기 모두 IllegalArgumentException") {
            shouldThrow<IllegalArgumentException> { jpa.convertToEntityAttribute("UNKNOWN") }
            shouldThrow<IllegalArgumentException> { jdbcReading.convert("UNKNOWN") }
        }
    }
})