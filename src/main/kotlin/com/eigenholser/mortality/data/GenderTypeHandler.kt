package com.eigenholser.mortality.data

import org.beanio.types.TypeConversionException
import org.beanio.types.TypeHandler

class GenderTypeHandler : TypeHandler {
    override fun parse(value: String): Gender =
        runCatching { Gender from value }
            .mapCatching { it ?: throw TypeConversionException("Unable to parse: $value") }
            .getOrThrow()

    override fun format(value: Any): String =
        runCatching { (value as Gender).code }
            .recoverCatching { throw TypeConversionException("Unable to format: $value") }
            .getOrThrow()

    override fun getType(): Class<*> = Gender::class.java
}