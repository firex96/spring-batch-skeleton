package com.rex.batch.skeleton.converter

import com.rex.batch.skeleton.enums.StringEnum
import org.springframework.beans.BeanUtils
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource
import java.sql.Types

/**
 * 빈 프로퍼티를 이름 파라미터로 바인딩하되 StringEnum 은 컬럼 문자열(`value`)·`VARCHAR` 로 바꾼다(null 도 VARCHAR).
 * `NamedParameterJdbcTemplate`·`JdbcBatchItemWriter` 바인딩에는 Spring Data 변환기가 적용되지 않아 이것을 쓴다.
 */
class StringEnumBeanPropertySqlParameterSource(
    bean: Any,
) : BeanPropertySqlParameterSource(bean) {
    init {
        BeanUtils
            .getPropertyDescriptors(bean.javaClass)
            .filter { it.propertyType?.let(StringEnum::class.java::isAssignableFrom) == true }
            .forEach { registerSqlType(it.name, Types.VARCHAR) }
    }

    override fun getValue(paramName: String): Any? = super.getValue(paramName).let { if (it is StringEnum) it.value else it }
}