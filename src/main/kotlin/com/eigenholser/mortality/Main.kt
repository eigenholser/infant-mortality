package com.eigenholser.mortality

import com.eigenholser.mortality.data.*
import org.beanio.StreamFactory
import org.beanio.builder.FixedLengthParserBuilder
import org.beanio.builder.StreamBuilder
import java.io.File
import java.io.InputStreamReader

fun main() {
    val dataset = "VS24MORT.DUSMCPUB_r20251208"
    val home = System.getenv("HOME")
    val filename = "$home/Projects/SUID/mortality-multiple-cause/$dataset"
    val beanReader = beanReader(filename)

    var totalRecordCount = 0
    val count = generateSequence {
        (beanReader.read() as? MortalityMultipleCodPublicUse)
            ?.also { totalRecordCount = beanReader.lineNumber }
    }
        .filter { regionOfInterest(it.monthOfDeath) && it.detailAge.lessThanEqualSixMonths() }
        .count()

    println(dataset)
    println("Filtered mortality: $count")
    println("Total mortality: $totalRecordCount")
}

fun DetailAge.lessThanFiveYears() = number < 5 && timeUnitOfMeasure == TimeUnitOfMeasure.YEAR
fun DetailAge.lessThanTwelveMonths() = number <= 12 && timeUnitOfMeasure == TimeUnitOfMeasure.MONTH
fun DetailAge.lessThanEqualSixMonths() = number <= 6 && timeUnitOfMeasure == TimeUnitOfMeasure.MONTH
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
