package com.raspisanie.app

import android.Manifest
import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(t: String, size: Float = 15f, color: Int = 0xFFCFD6EE.toInt()): TextView {
        val v = TextView(this)
        v.text = t
        v.textSize = size
        v.setTextColor(color)
        v.setPadding(0, dp(14), 0, dp(6))
        return v
    }

    private fun button(t: String, onClick: () -> Unit): Button {
        val b = Button(this)
        b.text = t
        b.setOnClickListener { onClick() }
        return b
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(16), dp(28), dp(16), dp(32))

        val sched = EditText(this)
        sched.setText(Store.text(this))
        sched.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        sched.minLines = 8
        sched.gravity = Gravity.TOP or Gravity.START
        sched.setTextColor(Color.WHITE)

        val rem = EditText(this)
        rem.inputType = InputType.TYPE_CLASS_NUMBER
        rem.setText(Store.remind(this).toString())
        rem.setTextColor(Color.WHITE)

        val wk = CheckBox(this)
        wk.text = "Показывать карточку «Выходные» в субботу и воскресенье"
        wk.isChecked = Store.weekend(this)
        wk.setTextColor(Color.WHITE)

        root.addView(label("Расписание", 26f, Color.WHITE))
        root.addView(label("Одна строка — один урок: время, название, кабинет. Например: 08:30-09:10 Алгебра 201. С понедельника по пятницу расписание одинаковое."))
        root.addView(sched)
        root.addView(label("Напоминание за сколько минут до урока (0 — выключить)"))
        root.addView(rem)
        root.addView(wk)
        root.addView(button("Сохранить") {
            Store.setText(this, sched.text.toString())
            Store.setRemind(this, (rem.text.toString().toIntOrNull() ?: 2).coerceIn(0, 60))
            Store.setWeekend(this, wk.isChecked)
            Planner.refresh(this)
            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Разрешить уведомления") {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            } else {
                Toast.makeText(this, "Уведомления уже разрешены", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(button("Проверить уведомление") {
            val l = Store.lessons(this).firstOrNull()
            val m = Store.remind(this)
            Notifier.show(this, l?.name ?: "Алгебра", l?.room ?: "201", if (m > 0) m else 2)
        })
        root.addView(label("Виджет: долгое нажатие на главном экране, затем «Виджеты» и «Расписание»."))
        root.addView(label("Если напоминания не приходят, в настройках телефона разреши приложению работать в фоне без ограничений батареи."))

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(0xFF0B1020.toInt())
        scroll.isFillViewport = true
        scroll.addView(root)
        setContentView(scroll)

        Planner.refresh(this)
    }
}
