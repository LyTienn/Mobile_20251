package com.example.constraintlayout_b1

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.view.View

class MainActivity : AppCompatActivity(), View.OnClickListener {

    private var tvDisplay: TextView? = null
    private var operand1 = 0
    private var operand2 = 0
    private var operator: Char = ' '
    private var isNewOperand = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)

        val btnIds = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv,
            R.id.btnEq, R.id.btnC, R.id.btnCE, R.id.btnBS
        )

        for (id in btnIds) {
            findViewById<Button>(id).setOnClickListener(this)
        }
    }

    override fun onClick(v: View?) {
        val btn = v as Button
        val text = btn.text.toString()

        when (text) {
            "C" -> {
                operand1 = 0
                operand2 = 0
                operator = ' '
                tvDisplay?.text = "0"
                isNewOperand = true
            }
            "CE" -> {
                tvDisplay?.text = "0"
            }
            "BS" -> {
                val current = tvDisplay?.text.toString()
                if (current.isNotEmpty()) tvDisplay?.text = current.dropLast(1)
            }
            "+", "-", "x", "/" -> {
                operand1 = tvDisplay?.text.toString().toInt()
                operator = text[0]
                isNewOperand = true
            }
            "=" -> {
                operand2 = tvDisplay?.text.toString().toInt()
                val result = when (operator) {
                    '+' -> operand1 + operand2
                    '-' -> operand1 - operand2
                    'x' -> operand1 * operand2
                    '/' -> if (operand2 != 0) operand1 / operand2 else 0
                    else -> 0
                }
                tvDisplay?.text = result.toString()
                isNewOperand = true
            }
            else -> { // Các nút số
                if (isNewOperand) {
                    tvDisplay?.text = text
                    isNewOperand = false
                } else {
                    tvDisplay?.append(text)
                }
            }
        }
    }
}
