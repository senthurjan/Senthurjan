package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Student
import com.example.data.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudentRepository
    val allStudents: StateFlow<List<Student>>

    // Selected App Language
    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    // Portal Mode: TRUE for Student Portal, FALSE for Teacher Panel
    private val _isStudentTab = MutableStateFlow(true)
    val isStudentTab: StateFlow<Boolean> = _isStudentTab.asStateFlow()

    // --- STUDENT PORTAL STATE ---
    private val _studentSearchQuery = MutableStateFlow("")
    val studentSearchQuery: StateFlow<String> = _studentSearchQuery.asStateFlow()

    private val _searchedStudentResult = MutableStateFlow<Student?>(null)
    val searchedStudentResult: StateFlow<Student?> = _searchedStudentResult.asStateFlow()

    private val _hasSearched = MutableStateFlow(false)
    val hasSearched: StateFlow<Boolean> = _hasSearched.asStateFlow()

    // --- TEACHER PANEL AUTH STATE ---
    private val _teacherPinInput = MutableStateFlow("")
    val teacherPinInput: StateFlow<String> = _teacherPinInput.asStateFlow()

    private val _isTeacherAuth = MutableStateFlow(false)
    val isTeacherAuth: StateFlow<Boolean> = _isTeacherAuth.asStateFlow()

    private val _authError = MutableStateFlow(false)
    val authError: StateFlow<Boolean> = _authError.asStateFlow()

    // --- TEACHER EDITING STATE ---
    private val _editingStudent = MutableStateFlow<Student?>(null) // null means adding a new student
    val editingStudent: StateFlow<Student?> = _editingStudent.asStateFlow()

    // Temporary form inputs for Student (to binding with text fields)
    val formIndexNumber = MutableStateFlow("")
    val formName = MutableStateFlow("")
    val formGradeClass = MutableStateFlow("")

    // Term 1 Marks Form inputs
    val formT1Language = MutableStateFlow("")
    val formT1English = MutableStateFlow("")
    val formT1Math = MutableStateFlow("")
    val formT1Science = MutableStateFlow("")
    val formT1History = MutableStateFlow("")
    val formT1Ict = MutableStateFlow("")

    // Term 2 Marks Form inputs
    val formT2Language = MutableStateFlow("")
    val formT2English = MutableStateFlow("")
    val formT2Math = MutableStateFlow("")
    val formT2Science = MutableStateFlow("")
    val formT2History = MutableStateFlow("")
    val formT2Ict = MutableStateFlow("")

    // Term 3 Marks Form inputs
    val formT3Language = MutableStateFlow("")
    val formT3English = MutableStateFlow("")
    val formT3Math = MutableStateFlow("")
    val formT3Science = MutableStateFlow("")
    val formT3History = MutableStateFlow("")
    val formT3Ict = MutableStateFlow("")

    // Public Exam Marks Form inputs
    val formFinalLanguage = MutableStateFlow("")
    val formFinalEnglish = MutableStateFlow("")
    val formFinalMath = MutableStateFlow("")
    val formFinalScience = MutableStateFlow("")
    val formFinalHistory = MutableStateFlow("")
    val formFinalIct = MutableStateFlow("")

    // Show/Hide forms
    private val _showStudentForm = MutableStateFlow(false)
    val showStudentForm: StateFlow<Boolean> = _showStudentForm.asStateFlow()

    // PIN Preferences
    private val sharedPrefs = application.getSharedPreferences("gradebook_prefs", Context.MODE_PRIVATE)

    init {
        val studentDao = AppDatabase.getDatabase(application).studentDao()
        repository = StudentRepository(studentDao)
        allStudents = repository.allStudents.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Populate sample students if empty to show functionality immediately
        viewModelScope.launch {
            repository.allStudents.collect { list ->
                if (list.isEmpty()) {
                    insertSampleData()
                }
            }
        }
    }

    private suspend fun insertSampleData() {
        val student1 = Student(
            indexNumber = "REG-101",
            name = "Senthur Vithu",
            gradeClass = "Grade 11-A",
            t1Language = 78, t1English = 85, t1Math = 92, t1Science = 88, t1History = 74, t1Ict = 95,
            t2Language = 82, t2English = 88, t2Math = 95, t2Science = 90, t2History = 80, t2Ict = 97,
            t3Language = 85, t3English = 90, t3Math = 98, t3Science = 94, t3History = 82, t3Ict = 99,
            finalLanguage = 84, finalEnglish = 92, finalMath = 96, finalScience = 93, finalHistory = 81, finalIct = 98
        )
        val student2 = Student(
            indexNumber = "REG-102",
            name = "Kumaran Selva",
            gradeClass = "Grade 10-B",
            t1Language = 65, t1English = 70, t1Math = 80, t1Science = 72, t1History = 60, t1Ict = 78,
            t2Language = 70, t2English = 75, t2Math = 84, t2Science = 78, t2History = 66, t2Ict = 82,
            t3Language = 74, t3English = 78, t3Math = 88, t3Science = 82, t3History = 70, t3Ict = 85,
            finalLanguage = 72, finalEnglish = 76, finalMath = 85, finalScience = 80, finalHistory = 68, finalIct = 83
        )
        repository.insertStudent(student1)
        repository.insertStudent(student2)
    }

    // Toggle Language
    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.ENGLISH) AppLanguage.TAMIL else AppLanguage.ENGLISH
    }

    // Toggle Tabs
    fun selectTab(studentTab: Boolean) {
        _isStudentTab.value = studentTab
    }

    // --- Student Portal Actions ---
    fun updateSearchQuery(query: String) {
        _studentSearchQuery.value = query
    }

    fun searchStudent() {
        if (_studentSearchQuery.value.trim().isEmpty()) return
        viewModelScope.launch {
            val student = repository.getStudentByIndexOneShot(_studentSearchQuery.value.trim().uppercase())
            _searchedStudentResult.value = student
            _hasSearched.value = true
        }
    }

    fun clearStudentSearch() {
        _studentSearchQuery.value = ""
        _searchedStudentResult.value = null
        _hasSearched.value = false
    }

    // --- Teacher Portal Settings & Auth ---
    fun updatePinInput(pin: String) {
        _teacherPinInput.value = pin
    }

    fun authenticateTeacher(): Boolean {
        val currentPin = sharedPrefs.getString("admin_pin", "1234") ?: "1234"
        if (_teacherPinInput.value == currentPin) {
            _isTeacherAuth.value = true
            _authError.value = false
            return true
        } else {
            _authError.value = true
            return false
        }
    }

    fun updatePin(newPin: String) {
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            sharedPrefs.edit().putString("admin_pin", newPin).apply()
        }
    }

    fun logoutTeacher() {
        _isTeacherAuth.value = false
        _teacherPinInput.value = ""
        _authError.value = false
        _showStudentForm.value = false
        _editingStudent.value = null
    }

    // --- Teacher Actions - Add/Update Core Form Logic ---
    fun openAddStudentForm() {
        _editingStudent.value = null
        // Clear all form records
        formIndexNumber.value = ""
        formName.value = ""
        formGradeClass.value = ""

        clearFormMarks()
        _showStudentForm.value = true
    }

    fun openEditStudentForm(student: Student) {
        _editingStudent.value = student
        
        formIndexNumber.value = student.indexNumber
        formName.value = student.name
        formGradeClass.value = student.gradeClass

        // Term 1
        formT1Language.value = student.t1Language.toString()
        formT1English.value = student.t1English.toString()
        formT1Math.value = student.t1Math.toString()
        formT1Science.value = student.t1Science.toString()
        formT1History.value = student.t1History.toString()
        formT1Ict.value = student.t1Ict.toString()

        // Term 2
        formT2Language.value = student.t2Language.toString()
        formT2English.value = student.t2English.toString()
        formT2Math.value = student.t2Math.toString()
        formT2Science.value = student.t2Science.toString()
        formT2History.value = student.t2History.toString()
        formT2Ict.value = student.t2Ict.toString()

        // Term 3
        formT3Language.value = student.t3Language.toString()
        formT3English.value = student.t3English.toString()
        formT3Math.value = student.t3Math.toString()
        formT3Science.value = student.t3Science.toString()
        formT3History.value = student.t3History.toString()
        formT3Ict.value = student.t3Ict.toString()

        // Final Exam
        formFinalLanguage.value = student.finalLanguage.toString()
        formFinalEnglish.value = student.finalEnglish.toString()
        formFinalMath.value = student.finalMath.toString()
        formFinalScience.value = student.finalScience.toString()
        formFinalHistory.value = student.finalHistory.toString()
        formFinalIct.value = student.finalIct.toString()

        _showStudentForm.value = true
    }

    fun hideStudentForm() {
        _showStudentForm.value = false
        _editingStudent.value = null
    }

    private fun clearFormMarks() {
        val emptyVal = "0"
        formT1Language.value = emptyVal; formT1English.value = emptyVal; formT1Math.value = emptyVal
        formT1Science.value = emptyVal; formT1History.value = emptyVal; formT1Ict.value = emptyVal

        formT2Language.value = emptyVal; formT2English.value = emptyVal; formT2Math.value = emptyVal
        formT2Science.value = emptyVal; formT2History.value = emptyVal; formT2Ict.value = emptyVal

        formT3Language.value = emptyVal; formT3English.value = emptyVal; formT3Math.value = emptyVal
        formT3Science.value = emptyVal; formT3History.value = emptyVal; formT3Ict.value = emptyVal

        formFinalLanguage.value = emptyVal; formFinalEnglish.value = emptyVal; formFinalMath.value = emptyVal
        formFinalScience.value = emptyVal; formFinalHistory.value = emptyVal; formFinalIct.value = emptyVal
    }

    fun saveStudent() {
        val index = formIndexNumber.value.trim().uppercase()
        val name = formName.value.trim()
        val gradeClass = formGradeClass.value.trim()

        if (index.isEmpty() || name.isEmpty() || gradeClass.isEmpty()) return

        val studentObj = Student(
            indexNumber = index,
            name = name,
            gradeClass = gradeClass,

            // Term 1
            t1Language = formT1Language.value.toIntOrNull() ?: 0,
            t1English = formT1English.value.toIntOrNull() ?: 0,
            t1Math = formT1Math.value.toIntOrNull() ?: 0,
            t1Science = formT1Science.value.toIntOrNull() ?: 0,
            t1History = formT1History.value.toIntOrNull() ?: 0,
            t1Ict = formT1Ict.value.toIntOrNull() ?: 0,

            // Term 2
            t2Language = formT2Language.value.toIntOrNull() ?: 0,
            t2English = formT2English.value.toIntOrNull() ?: 0,
            t2Math = formT2Math.value.toIntOrNull() ?: 0,
            t2Science = formT2Science.value.toIntOrNull() ?: 0,
            t2History = formT2History.value.toIntOrNull() ?: 0,
            t2Ict = formT2Ict.value.toIntOrNull() ?: 0,

            // Term 3
            t3Language = formT3Language.value.toIntOrNull() ?: 0,
            t3English = formT3English.value.toIntOrNull() ?: 0,
            t3Math = formT3Math.value.toIntOrNull() ?: 0,
            t3Science = formT3Science.value.toIntOrNull() ?: 0,
            t3History = formT3History.value.toIntOrNull() ?: 0,
            t3Ict = formT3Ict.value.toIntOrNull() ?: 0,

            // Public Exam
            finalLanguage = formFinalLanguage.value.toIntOrNull() ?: 0,
            finalEnglish = formFinalEnglish.value.toIntOrNull() ?: 0,
            finalMath = formFinalMath.value.toIntOrNull() ?: 0,
            finalScience = formFinalScience.value.toIntOrNull() ?: 0,
            finalHistory = formFinalHistory.value.toIntOrNull() ?: 0,
            finalIct = formFinalIct.value.toIntOrNull() ?: 0
        )

        viewModelScope.launch {
            repository.insertStudent(studentObj)
            // If we are currently viewing this student in Student Portal, update the UI search results!
            if (_searchedStudentResult.value?.indexNumber == index) {
                _searchedStudentResult.value = studentObj
            }
            hideStudentForm()
        }
    }

    fun deleteStudent(indexNumber: String) {
        viewModelScope.launch {
            repository.deleteStudentByIndex(indexNumber)
            if (_searchedStudentResult.value?.indexNumber == indexNumber) {
                _searchedStudentResult.value = null
            }
        }
    }

    // Generate and share PDF Report
    fun generateAndSharePdf(context: Context, student: Student) {
        val file = PdfExporter.exportToPdfAndShare(context, student, _language.value)
        if (file != null) {
            PdfExporter.triggerSharePdf(context, file)
        }
    }
}
