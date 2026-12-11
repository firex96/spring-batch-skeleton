package com.rex.batch.skeleton.enums

import com.fasterxml.jackson.annotation.JsonValue

/** 샘플 처리 상태 — 값은 `sample.status` 컬럼 문자열(`db/manual/create-main.sql`). */
enum class SampleStatus(
    @JsonValue
    override val value: String,
) : StringEnum {
    PENDING("PENDING"),
    PROCESSING("PROCESSING"),
    COMPLETED("COMPLETED"),
    FAILED("FAILED"),
}