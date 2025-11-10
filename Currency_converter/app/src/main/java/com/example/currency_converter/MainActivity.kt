package com.example.currency_converter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {
    // Sử dụng lateinit để không cần gán null ban đầu
    private lateinit var spFrom: Spinner
    private lateinit var spTo: Spinner
    private lateinit var edtFrom: EditText
    private lateinit var edtTo: EditText

    private val currency = arrayOf(
        "USD", "EUR", "JPY", "GBP", "AUD",
        "CAD", "CHF", "CNY", "KRW", "VND"
    )

    // Tỉ giá cố định dựa theo 1 USD
    private val rate = doubleArrayOf(
        1.0,    // USD
        0.92,   // EUR
        155.0,  // JPY
        0.79,   // GBP
        1.52,   // AUD
        1.37,   // CAD
        0.91,   // CHF
        7.12,   // CNY
        1340.0, // KRW
        25400.0 // VND
    )

    private var typing: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ánh xạ view
        spFrom = findViewById(R.id.spFrom)
        spTo = findViewById(R.id.spTo)
        edtFrom = findViewById(R.id.edtFrom)
        edtTo = findViewById(R.id.edtTo)

        // Sử dụng android.R.layout... vì đã bỏ import android.R ở trên
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currency)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Cú pháp Kotlin: sử dụng .adapter thay vì .setAdapter()
        spFrom.adapter = adapter
        spTo.adapter = adapter

        edtFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (typing) return
                typing = true
                convertMoney()
                typing = false
            }
        })

        val changeListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                convertMoney()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spFrom.onItemSelectedListener = changeListener
        spTo.onItemSelectedListener = changeListener
    }

    private fun convertMoney() {
        val txt = edtFrom.text.toString()
        if (txt.isEmpty()) {
            edtTo.setText("")
            return
        }

        // Thêm try-catch để tránh crash nếu người dùng nhập ký tự lạ (dù đã set inputType number)
        try {
            val value = txt.toDouble()
            val from = spFrom.selectedItemPosition
            val to = spTo.selectedItemPosition

            val result = (value / rate[from]) * rate[to]

            // Thêm Locale.US để tránh lỗi cảnh báo về định dạng vùng miền
            edtTo.setText(String.format(Locale.US, "%.4f", result))
        } catch (e: NumberFormatException) {
            edtTo.setText("")
        }
    }
}