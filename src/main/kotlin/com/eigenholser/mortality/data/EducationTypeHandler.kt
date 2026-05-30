package com.eigenholser.mortality.data

import org.beanio.types.TypeConversionException
import org.beanio.types.TypeHandler

class EducationTypeHandler : TypeHandler {
    override fun parse(value: String): Education? =
        run {
            value
                .takeIf { it.isNotBlank() }
                ?.let { Education from value.toInt() }
        }

    override fun format(value: Any): String =
        runCatching { (value as Education).code.toString() }
            .recoverCatching { throw TypeConversionException("Unable to format: $value") }
            .getOrThrow()

    override fun getType(): Class<*> = Education::class.java
}