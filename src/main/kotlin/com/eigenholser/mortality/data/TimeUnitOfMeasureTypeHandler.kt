package com.eigenholser.mortality.data

import org.beanio.types.TypeConversionException
import org.beanio.types.TypeHandler

class TimeUnitOfMeasureTypeHandler : TypeHandler {
    override fun parse(value: String): TimeUnitOfMeasure =
        runCatching { TimeUnitOfMeasure from value.toInt() }
            .mapCatching { it ?: throw TypeConversionException("Unable to parse: $value") }
            .getOrThrow()

    override fun format(value: Any): String =
        runCatching { (value as TimeUnitOfMeasure).code.toString() }
            .recoverCatching { throw TypeConversionException("Unable to format: $value") }
            .getOrThrow()

    override fun getType(): Class<*> = TimeUnitOfMeasure::class.java
}