package com.rex.batch.skeleton.converter

import com.rex.batch.skeleton.enums.SampleStatus
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

/** 샘플 상태 JPA 변환기 — 컬럼 문자열(value)로만 읽는다(미등록 값은 예외). JDBC 읽기는 공용 `StringEnumReadingConverterFactory`. */
class SampleStatusConverterTest : BehaviorSpec({
    val jpa = SampleStatusConverter()

    Given("SampleStatus 네 값") {
        Then("컬럼 문자열과 왕복한다") {
            SampleStatus.entries.forEach { status ->
                jpa.convertToDatabaseColumn(status) shouldBe status.value
                jpa.convertToEntityAttribute(status.value) shouldBe status
            }
        }
    }

    Given("등록되지 않은 컬럼 문자열") {
        Then("IllegalArgumentException") {
            shouldThrow<IllegalArgumentException> { jpa.convertToEntityAttribute("UNKNOWN") }
        }
    }
})