package com.example.schoolwidget

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(android.R.layout.simple_list_item_1)
        findViewById<android.widget.TextView>(android.R.id.text1).text =
            "Виджет установлен.\nДобавь его на рабочий стол: долгое нажатие → Виджеты → «Школьный виджет».\n\nРасписание вшито в код (ScheduleData.kt)."
    }
}
