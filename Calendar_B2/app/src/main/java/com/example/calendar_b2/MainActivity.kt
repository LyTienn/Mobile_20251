package com.example.calendar_b2

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var editFirstName: EditText
    private lateinit var editLastName: EditText
    private lateinit var radioGroupGender: RadioGroup
    private lateinit var labelGender: TextView
    private lateinit var editBirthday: EditText
    private lateinit var editAddress: EditText
    private lateinit var editEmail: EditText
    private lateinit var checkTerms: CheckBox
    private lateinit var btnSelectBirthday: Button
    private lateinit var btnRegister: Button

    private val defaultBackgroundColor = Color.parseColor("#EEEEEE")
    private val errorBackgroundColor = Color.parseColor("#FFCDD2")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editFirstName = findViewById(R.id.edit_first_name)
        editLastName = findViewById(R.id.edit_last_name)
        radioGroupGender = findViewById(R.id.radio_group_gender)
        labelGender = findViewById(R.id.label_gender)
        editBirthday = findViewById(R.id.edit_birthday)
        editAddress = findViewById(R.id.edit_address)
        editEmail = findViewById(R.id.edit_email)
        checkTerms = findViewById(R.id.check_terms)
        btnSelectBirthday = findViewById(R.id.btn_select_birthday)
        btnRegister = findViewById(R.id.btn_register)

        btnSelectBirthday.setOnClickListener {
            showDatePickerDialog()
        }

        btnRegister.setOnClickListener {
            if (validateForm()) {
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDatePickerDialog() {

        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { view, selectedYear, selectedMonth, selectedDayOfMonth ->
                val selectedDate = "$selectedDayOfMonth/${selectedMonth + 1}/$selectedYear"
                editBirthday.setText(selectedDate)
            },
            year,
            month,
            day
        )

        datePickerDialog.show()
    }

    private fun validateForm(): Boolean {
        var isValid = true
        isValid = validateEditText(editFirstName) && isValid
        isValid = validateEditText(editLastName) && isValid
        isValid = validateEditText(editBirthday) && isValid
        isValid = validateEditText(editAddress) && isValid
        isValid = validateEditText(editEmail) && isValid

        if (radioGroupGender.checkedRadioButtonId == -1) {
            isValid = false
            labelGender.setTextColor(Color.RED)
        } else {
            labelGender.setTextColor(Color.BLACK)
        }

        if (!checkTerms.isChecked) {
            isValid = false
            checkTerms.setTextColor(Color.RED)
        } else {
            checkTerms.setTextColor(Color.BLACK)
        }

        return isValid
    }

    private fun validateEditText(editText: EditText): Boolean {
        if (editText.text.toString().trim().isEmpty()) {
            editText.setBackgroundColor(errorBackgroundColor)
            return false
        } else {
            editText.setBackgroundColor(defaultBackgroundColor)
            return true
        }
    }
}