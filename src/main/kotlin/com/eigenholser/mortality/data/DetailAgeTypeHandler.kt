package com.eigenholser.mortality.data

import org.beanio.types.TypeConversionException
import org.beanio.types.TypeHandler

class DetailAgeTypeHandler : TypeHandler {
    override fun parse(value: String): DetailAge =
        runCatching {
            val unit = value.toList()[0].toString().toInt()
            DetailAge(
                timeUnitOfMeasure = TimeUnitOfMeasure from unit,
                number = value.toList().drop(1).joinToString("").toInt()
            )
        }
            .mapCatching { it ?: throw TypeConversionException("Unable to parse: $value") }
            .getOrThrow()

    override fun format(value: Any): String =
        runCatching {
            value
                .let { it as DetailAge }
                .let { it.timeUnitOfMeasure.code.toString() + it.number.toString().padStart(3, '0') }
        }
            .recoverCatching { throw TypeConversionException("Unable to format: $value") }
            .getOrThrow()

    override fun getType(): Class<*> = DetailAge::class.java
}