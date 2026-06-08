package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey val indexNumber: String, // Register/Index Number (e.g. "REG101")
    val name: String,
    val gradeClass: String,

    // Term 1 Marks
    val t1Language: Int = 0,
    val t1English: Int = 0,
    val t1Math: Int = 0,
    val t1Science: Int = 0,
    val t1History: Int = 0,
    val t1Ict: Int = 0,

    // Term 2 Marks
    val t2Language: Int = 0,
    val t2English: Int = 0,
    val t2Math: Int = 0,
    val t2Science: Int = 0,
    val t2History: Int = 0,
    val t2Ict: Int = 0,

    // Term 3 Marks
    val t3Language: Int = 0,
    val t3English: Int = 0,
    val t3Math: Int = 0,
    val t3Science: Int = 0,
    val t3History: Int = 0,
    val t3Ict: Int = 0,

    // Public Exam / Final Term Marks
    val finalLanguage: Int = 0,
    val finalEnglish: Int = 0,
    val finalMath: Int = 0,
    val finalScience: Int = 0,
    val finalHistory: Int = 0,
    val finalIct: Int = 0
) {
    // Helper to compute total and average markers
    fun getTerm1Total(): Int = t1Language + t1English + t1Math + t1Science + t1History + t1Ict
    fun getTerm2Total(): Int = t2Language + t2English + t2Math + t2Science + t2History + t2Ict
    fun getTerm3Total(): Int = t3Language + t3English + t3Math + t3Science + t3History + t3Ict
    fun getFinalTotal(): Int = finalLanguage + finalEnglish + finalMath + finalScience + finalHistory + finalIct

    fun getTerm1Avg(): Double = getTerm1Total() / 6.0
    fun getTerm2Avg(): Double = getTerm2Total() / 6.0
    fun getTerm3Avg(): Double = getTerm3Total() / 6.0
    fun getFinalAvg(): Double = getFinalTotal() / 6.0
}
