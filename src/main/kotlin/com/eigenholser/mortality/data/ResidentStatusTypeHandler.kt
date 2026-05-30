package com.eigenholser.mortality.data

import org.beanio.types.TypeConversionException
import org.beanio.types.TypeHandler

class ResidentStatusTypeHandler : TypeHandler {
    override fun parse(value: String): ResidentStatus? =
        run { ResidentStatus from value.toInt() }

    override fun format(value: Any): String =
        runCatching { (value as ResidentStatus).code.toString() }
            .recoverCatching { throw TypeConversionException("Unable to format: $value") }
            .getOrThrow()

    override fun getType(): Class<*> = ResidentStatus::class.java
}