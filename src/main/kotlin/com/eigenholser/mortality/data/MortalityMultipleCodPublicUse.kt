package com.eigenholser.mortality.data

import org.beanio.annotation.Field
import org.beanio.annotation.Record
import org.beanio.builder.Align

private const val ZERO_PAD = '0'.code

@Record
data class MortalityMultipleCodPublicUse(
    @Field(name = "reservedPositions1", at = 0, length = 18, required = false)
    val reservedPositions1: String?,

    @Field(name = "recordType", at = 18, length = 1, required = false)
    val recordType: RecordType?,

    @Field(name = "residentStatus", at = 19, length = 1, required = false)
    val residentStatus: ResidentStatus?,

    @Field(name = "reservedPositions2", at = 20, length = 42, required = false)
    val reservedPositions2: String?,

    @Field(name = "education", at = 62, length = 1, required = false)
    val education: Education?,

    @Field(name = "educationReportingFlag", at = 63, length = 1, required = true)
    val educationReportingFlag: Int,

    @Field(name = "monthOfDeath", at = 64, length = 2, required = true, align = Align.RIGHT, padding = ZERO_PAD)
    val monthOfDeath: Int,

    @Field(name = "reservedPositions3", at = 66, length = 2, required = false)
    val reservedPositions3: String?,

    @Field(name = "gender", at = 68, length = 1, required = true)
    val gender: Gender,

    @Field(name = "detailAge", at = 69, length = 4, required = true)
    val detailAge: DetailAge,

    @Field(name = "ageSubstitutionFlag", at = 73, length = 1, required = false)
    val ageSubstitutionFlag: String?,

    @Field(name = "ageRecode52", at = 74, length = 2, required = true)
    val ageRecode52: String, // TODO: This does not appear to be useful as enum class.

    @Field(name = "ageRecode27", at = 76, length = 2, required = true)
    val ageRecode27: String, // TODO: Same thing

    @Field(name = "ageRecode12", at = 78, length = 2, required = true)
    val ageRecode12: String,

    @Field(name = "remainderOfRecord", at = 80, length = 409, required = false)
    val remainderOfRecord: String? // TODO: This is a big damn record! I only care about age at the moment!
)

enum class RecordType(val code: Int) {
    RESIDENT(code = 1),
    NONRESIDENT(code = 2);

    companion object {
        private val items = entries.associateBy { it.code }
        infix fun from(code: Int): RecordType? = items[code]
    }
}

enum class ResidentStatus(val code: Int) {
    RESIDENTS(code = 1),
    INTRASTATE_NONRESIDENTS(code = 2),
    INTERSTATE_NONRESIDENTS(code = 3),
    FOREIGN_RESIDENTS(code = 4);

    companion object {
        private val items = entries.associateBy { it.code }
        infix fun from(code: Int): ResidentStatus? = items[code]
    }
}

enum class Education(val code: Int) {
    EIGHTH_GRADE(code = 1),
    HIGH_SCHOOL_NO_DIPLOMA(code = 2),
    HIGH_SCHOOL_GRADUATE(code = 3),
    COLLEGE_CREDIT_NO_DEGREE(code = 4),
    ASSOCIATE_DEGREE(code = 5),
    BACHELORS_DEGREE(code = 6),
    MASTERS_DEGREE(code = 7),
    DOCTORATE_DEGREE(code = 8),
    UNKNOWN(code = 9);

    companion object {
        private val items = entries.associateBy { it.code }
        infix fun from(code: Int): Education? = items[code]
    }
}

enum class Gender(val code: String) {
    FEMALE(code = "F"),
    MALE(code = "M");

    companion object {
        private val items = entries.associateBy { it.code }
        infix fun from(code: String): Gender? = items[code]
    }
}

enum class TimeUnitOfMeasure(val code: Int) {
    YEAR(code = 1),
    MONTH(code = 2),
    DAY(code = 4),
    HOUR(code = 5),
    MINUTE(code = 6),
    UNKNOWN(code = 9);

    companion object {
        private val items = entries.associateBy { it.code }
        infix fun from(code: Int): TimeUnitOfMeasure = items[code] ?: throw IllegalArgumentException("Time unit required")
    }
}

data class DetailAge(
    val timeUnitOfMeasure: TimeUnitOfMeasure,
    val number: Int
)