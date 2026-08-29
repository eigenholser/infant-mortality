package com.eigenholser.mortality

import com.eigenholser.mortality.data.*
import org.beanio.StreamFactory
import org.beanio.builder.FixedLengthParserBuilder
import org.beanio.builder.StreamBuilder
import java.io.File
import java.io.InputStreamReader

fun main() {
    val dataset = listOf(
        "VS15MORT.DUSMCPUB",
        "VS16MORT.DUSMCPUB",
        "VS17MORT.DUSMCPUB",
        "Mort2018US.PubUse.txt",
        "VS19MORT.DUSMCPUB_r20210304",
        "VS20MORT.DUSMCPUB_r20220105",
        "VS21MORT.DUSMCPUB_r20230320.txt",
        "VS22MORT.DUSMCPUB_r20240307",
        "VS23MORT.DUSMCPUB_r20241030",
        "VS24MORT.DUSMCPUB_r20251208",
    )

    val dataroot = System.getenv("MORTALITY_DATAROOT")

    dataset
        .forEach { ds ->
            var totalRecordCount = 0
            val filename = "$dataroot/$ds"
            val beanReader = beanReader(filename)
            val count = generateSequence {
                (beanReader.read() as? MortalityMultipleCodPublicUse)
                    ?.also { totalRecordCount = beanReader.lineNumber }
            }
                .filter { it.detailAge.lessThanTwelveMonths() }
                .count()

            println(ds)
            println("Filtered mortality: $count")
            println("Total mortality: $totalRecordCount")
        }
}

fun DetailAge.lessThanFiveYears() =
    listOf(
        number < 5 && timeUnitOfMeasure == TimeUnitOfMeasure.YEAR,
        number <= 12 && timeUnitOfMeasure == TimeUnitOfMeasure.MONTH,
        number <= 27 && timeUnitOfMeasure == TimeUnitOfMeasure.DAY,
        number <= 24 && timeUnitOfMeasure == TimeUnitOfMeasure.HOUR,
        number <= 60 && timeUnitOfMeasure == TimeUnitOfMeasure.MINUTE,
    )
        .any { it }

fun DetailAge.lessThanTwelveMonths() =
    listOf(
        number <= 1 && timeUnitOfMeasure == TimeUnitOfMeasure.YEAR,
        number <= 12 && timeUnitOfMeasure == TimeUnitOfMeasure.MONTH,
        number <= 27 && timeUnitOfMeasure == TimeUnitOfMeasure.DAY,
        number <= 24 && timeUnitOfMeasure == TimeUnitOfMeasure.HOUR,
        number <= 60 && timeUnitOfMeasure == TimeUnitOfMeasure.MINUTE,
    )
        .any { it }

fun DetailAge.lessThanEqualSixMonths() =
    listOf(
        number <= 6 && timeUnitOfMeasure == TimeUnitOfMeasure.MONTH,
        number <= 27 && timeUnitOfMeasure == TimeUnitOfMeasure.DAY,
        number <= 24 && timeUnitOfMeasure == TimeUnitOfMeasure.HOUR,
        number <= 60 && timeUnitOfMeasure == TimeUnitOfMeasure.MINUTE,
    )
        .any { it }

fun regionOfInterest(month: Int) = listOf(3, 4, 5, 6).contains(month)

fun streamBuilder(): StreamBuilder =
    StreamBuilder("MORTALITY")
        .format("fixedlength")
        .parser(FixedLengthParserBuilder())
        .ignoreUnidentifiedRecords()
        .addTypeHandler(RecordType::class.java, RecordTypeTypeHandler())
        .addTypeHandler(ResidentStatus::class.java, ResidentStatusTypeHandler())
        .addTypeHandler(Education::class.java, EducationTypeHandler())
        .addTypeHandler(Gender::class.java, GenderTypeHandler())
        .addTypeHandler(DetailAge::class.java, DetailAgeTypeHandler())
        .addRecord(MortalityMultipleCodPublicUse::class.java)

private fun beanReader(filename: String) =
    StreamFactory.newInstance()
        .run {
            define(streamBuilder())
            createReader("MORTALITY", InputStreamReader(File(filename).inputStream()))
        }
        .apply { setErrorHandler { println(it) } }
