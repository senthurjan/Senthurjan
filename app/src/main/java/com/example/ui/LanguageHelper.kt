package com.example.ui

enum class AppLanguage {
    ENGLISH,
    TAMIL
}

object LanguageHelper {
    private val translations = mapOf(
        AppLanguage.ENGLISH to mapOf(
            "app_title" to "School Gradebook",
            "app_sub" to "Academic Marks & Report Portal (பாடாசாலை புள்ளிகள்)",
            "student_portal" to "Student Portal",
            "teacher_portal" to "Teacher Panel",
            "enter_reg_num" to "Student Index Number",
            "reg_num_placeholder" to "e.g. REG-101 or 2026-001",
            "search" to "Check Report Card",
            "searching" to "Searching...",
            "save_pdf" to "Download PDF Report",
            "pdf_generated" to "Report PDF saved in Downloads!",
            "pdf_failed" to "Failed to generate PDF",
            "student_not_found" to "No student record found with this index number.",
            "teacher_auth" to "Teacher Authentication",
            "enter_pin" to "Enter Teacher PIN to Unlock",
            "pin_placeholder" to "••••",
            "pin_error" to "Incorrect PIN! Access denied.",
            "auth_success" to "Authenticated successfully!",
            "change_pin" to "Change PIN",
            "new_pin" to "New 4-Digit PIN",
            "pin_update_success" to "PIN updated successfully!",
            "current_pin_hint" to "PIN is '1234' by default",
            "back_to_login" to "Log Out",
            
            // Student Report Card
            "report_card" to "Student Academic Report",
            "student_name" to "Student Name",
            "student_index" to "Index / Reg No",
            "student_grade" to "Class / Grade",
            "subject" to "Subject",
            "term1" to "Term 1",
            "term2" to "Term 2",
            "term3" to "Term 3",
            "public_exam" to "Public Exam",
            "total" to "Total Score",
            "average" to "Average %",
            "performance" to "Grade/Status",
            "grade" to "Grade",
            
            // Subjects
            "lang_tamil" to "Mother Tongue/Tamil",
            "lang_english" to "English Language",
            "lang_math" to "Mathematics",
            "lang_science" to "Science & Tech",
            "lang_history" to "History",
            "lang_ict" to "ICT",
            
            // Teacher mode strings
            "all_students" to "Student Directory",
            "add_new_student" to "Register New Student",
            "edit_student_marks" to "Update Academics",
            "delete_student" to "Delete Record",
            "confirm_delete" to "Are you sure you want to delete this student?",
            "cancel" to "Cancel",
            "delete" to "Delete",
            "save" to "Save & Update",
            
            // Add Student form
            "name_label" to "Full Name",
            "index_label" to "Unique Index Code",
            "class_label" to "Class/Grade (e.g., Grade 10-A)",
            "enter_marks" to "Configure Student Marks",
            "academic_details" to "Academic Records",
            "student_added_msg" to "New student registered successfully!",
            "student_updated_msg" to "Marks updated successfully!"
        ),
        AppLanguage.TAMIL to mapOf(
            "app_title" to "பாடசாலை புள்ளி விபரம்",
            "app_sub" to "தவணை மற்றும் பொதுப் பரீட்சை முடிவுகள் போர்டல்",
            "student_portal" to "மாணவர் பகுதி",
            "teacher_portal" to "ஆசிரியர் பிரிவு",
            "enter_reg_num" to "மாணவர் பதிவிலக்கம் (Index)",
            "reg_num_placeholder" to "உதாரணம்: REG-101",
            "search" to "புள்ளிகளைப் பார்வையிடுக",
            "searching" to "தேடப்படுகிறது...",
            "save_pdf" to "PDF வடிவில் பதிவிறக்கவும்",
            "pdf_generated" to "புள்ளி அறிக்கை Downloads இல் சேமிக்கப்பட்டது!",
            "pdf_failed" to "PDF உருவாக்க முடியவில்லை",
            "student_not_found" to "இந்த பதிவிலக்கத்தைக் கொண்ட மாணவர் விபரம் இல்லை.",
            "teacher_auth" to "ஆசிரியர் உள்நுழைவு",
            "enter_pin" to "உள்நுழைய கடவுக்குறியீட்டை உள்ளிடவும்",
            "pin_placeholder" to "••••",
            "pin_error" to "தவறான கடவுக்குறியீடு! அனுமதி மறுக்கப்பட்டது.",
            "auth_success" to "உள்நுழைவு வெற்றியடைந்தது!",
            "change_pin" to "கடவுக்குறியீட்டை மாற்று",
            "new_pin" to "புதிய 4-இலக்க குறியீடு",
            "pin_update_success" to "கடவுக்குறியீடு வெற்றிகரமாக மாற்றப்பட்டது!",
            "current_pin_hint" to "ஆரம்ப கடவுக்குறியீடு '1234' ஆகும்",
            "back_to_login" to "வெளியேறு",
            
            // Student Report Card
            "report_card" to "மாணவரின் கல்வி புள்ளி அறிக்கை",
            "student_name" to "மாணவர் பெயர்",
            "student_index" to "பதிவிலக்கம்",
            "student_grade" to "வகுப்பு / தரம்",
            "subject" to "பாடம்",
            "term1" to "முதலாம் தவணை",
            "term2" to "இரண்டாம் தவணை",
            "term3" to "மூன்றாம் தவணை",
            "public_exam" to "பொதுப் பரீட்சை",
            "total" to "மொத்தப் புள்ளிகள்",
            "average" to "சராசரி மார்க்ஸ் %",
            "performance" to "மதிப்பீடு",
            "grade" to "தரம்",
            
            // Subjects
            "lang_tamil" to "தாய்மொழி (தமிழ்)",
            "lang_english" to "ஆங்கிலம்",
            "lang_math" to "கணிதம்",
            "lang_science" to "விஞ்ஞானம்",
            "lang_history" to "வரலாறு",
            "lang_ict" to "தகவல் தொழில்நுட்பம்",
            
            // Teacher mode strings
            "all_students" to "பதிவுசெய்யப்பட்ட மாணவர்கள்",
            "add_new_student" to "புதிய மாணவர் சேர்க்கை",
            "edit_student_marks" to "புள்ளிகளைப் புதுப்பித்தல்",
            "delete_student" to "மாணவர் பதிவை நீக்குக",
            "confirm_delete" to "இந்த மாணவர் பதிவை நிச்சயமாக நீக்க வேண்டுமா?",
            "cancel" to "இரத்து செய்க",
            "delete" to "நீக்குக",
            "save" to "சேமித்துப் புதுப்பி",
            
            // Add Student form
            "name_label" to "முழுப் பெயர்",
            "index_label" to "தனித்துவமான பதிவிலக்கம்",
            "class_label" to "வகுப்பு (உதா: தரம் 10-A)",
            "enter_marks" to "மாணவர் புள்ளிகளை உள்ளிடவும்",
            "academic_details" to "கல்வி விபரங்கள்",
            "student_added_msg" to "புதிய மாணவர் வெற்றிகரமாக பதியப்பட்டார்!",
            "student_updated_msg" to "புள்ளிகள் வெற்றிகரமாக மாற்றியமைக்கப்பட்டது!"
        )
    )

    fun getString(key: String, language: AppLanguage): String {
        return translations[language]?.get(key) ?: key
    }
}
