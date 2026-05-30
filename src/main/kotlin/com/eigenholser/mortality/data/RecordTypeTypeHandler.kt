package com.eigenholser.mortality.data

import org.beanio.types.TypeConversionException
import org.beanio.types.TypeHandler

class RecordTypeTypeHandler : TypeHandler {
    override fun parse(value: String): RecordType? =
        run {
            value
                .takeIf { it.isNotBlank() }
                ?.let { RecordType from it.toInt() }
        }

    override fun format(value: Any): String =
        runCatching { (value as RecordType).code.toString() }
            .recoverCatching { throw TypeConversionException("Unable to format: $value") }
            .getOrThrow()

    override fun getType(): Class<*> = RecordType::class.java
}