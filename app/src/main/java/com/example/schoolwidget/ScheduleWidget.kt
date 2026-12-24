package com.example.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Color
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    private fun toMinutes(s: String): Int {
        val p = s.split(":").map { it.toInt() }
        return p[0] * 60 + p[1]
    }
    private fun fmtMinutes(total: Int): String {
        val m = maxOf(0, total)
        return if (m >= 60) "${m / 60} ч ${m % 60} мин" else "$m мин"
    }

    private fun updateWidget(context: Context, mgr: AppWidgetManager, id: Int) {
        val now = Calendar.getInstance()
        val curMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        var dow = now.get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.SUNDAY) dow = 7 else dow -= 1
        val day = ScheduleData.schedule[dow] ?: emptyList()

        var current: Lesson? = null
        var currentIdx = -1
        var next: Lesson? = null
        for ((i, l) in day.withIndex()) {
            val s = toMinutes(l.start); val e = toMinutes(l.end)
            if (curMin in s until e) { current = l; currentIdx = i }
            if (curMin < s && next == null) next = l
        }
        var isBreak = false
        if (current == null && next != null) {
            val ni = day.indexOf(next!!)
            if (ni > 0) {
                val prevEnd = toMinutes(day[ni - 1].end)
                if (curMin >= prevEnd && curMin < toMinutes(next!!.start)) isBreak = true
            }
        }

        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        val df = SimpleDateFormat("EEEE, d MMM", Locale("ru"))
        views.setTextViewText(R.id.dateText, df.format(now.time).replaceFirstChar { it.uppercase() })
        views.setTextViewText(R.id.badgeText, when {
            current != null -> "СЕЙЧАС"
            isBreak -> "ПЕРЕМЕНА"
            else -> ""
        })
        views.setTextColor(R.id.badgeText, if (current != null) Color.parseColor("#4ade80") else Color.parseColor("#4da3ff"))

        if (current != null) {
            views.setTextViewText(R.id.titleText, current.name)
            views.setTextViewText(R.id.subtitleText, "каб. ${current.room} · урок ${currentIdx + 1} из ${day.size}")
            val s = toMinutes(current.start); val e = toMinutes(current.end)
            val ratio = ((curMin - s).toFloat() / (e - s)).coerceIn(0f, 1f)
            views.setTextViewText(R.id.detailText, "${(ratio * 100).toInt()}% · осталось ${fmtMinutes(e - curMin)}")
            views.setTextViewText(R.id.bellText, if (next != null) "Звонок через ${fmtMinutes(e - curMin)} · далее: ${next!!.name}" else "Звонок через ${fmtMinutes(e - curMin)}")
            views.setTextColor(R.id.bellText, if (e - curMin <= 5) Color.parseColor("#f87171") else Color.WHITE)
        } else if (next != null) {
            if (isBreak) {
                views.setTextViewText(R.id.titleText, "🔔 Перемена")
                views.setTextViewText(R.id.subtitleText, "Далее: ${next!!.name}")
                views.setTextViewText(R.id.detailText, "каб. ${next!!.room} · ${next!!.start}")
                views.setTextViewText(R.id.bellText, "До начала через ${fmtMinutes(toMinutes(next!!.start) - curMin)}")
            } else {
                views.setTextViewText(R.id.titleText, next!!.name)
                views.setTextViewText(R.id.subtitleText, "каб. ${next!!.room}")
                views.setTextViewText(R.id.detailText, "${next!!.start} – ${next!!.end}")
                views.setTextViewText(R.id.bellText, "До начала через ${fmtMinutes(toMinutes(next!!.start) - curMin)}")
            }
            views.setTextColor(R.id.bellText, Color.WHITE)
        } else {
            views.setTextViewText(R.id.titleText, "Уроки закончились 🎉")
            views.setTextViewText(R.id.subtitleText, "Хорошего отдыха!")
            views.setTextViewText(R.id.detailText, "")
            views.setTextViewText(R.id.bellText, "")
        }

        mgr.updateAppWidget(id, views)
    }
}
