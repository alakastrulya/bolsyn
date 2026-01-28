package com.example.myapplication3

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.myapplication3.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventCalendarWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        CoroutineScope(Dispatchers.Main).launch {
            val tasks = withContext(Dispatchers.IO) {
                DatabaseHelper.getDatabase(context).taskDao().getAll().first()
            }

            val upcomingTask = tasks.minByOrNull { it.dueDate }

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_event_calendar).apply {
                    if (upcomingTask != null) {
                        setTextViewText(R.id.widgetTaskName, upcomingTask.name)
                        val dateFormat = SimpleDateFormat("d MMM, HH:mm", Locale.getDefault())
                        setTextViewText(R.id.widgetTaskDate, dateFormat.format(Date(upcomingTask.dueDate)))
                        setViewVisibility(R.id.taskContainer, View.VISIBLE)
                    } else {
                        setTextViewText(R.id.widgetTaskName, context.getString(R.string.no_tasks))
                        setTextViewText(R.id.widgetTaskDate, context.getString(R.string.all_calm))
                        setViewVisibility(R.id.taskContainer, View.VISIBLE)
                    }


                    val intent = Intent(context, MainActivity::class.java)
                    val pendingIntent = PendingIntent.getActivity(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    setOnClickPendingIntent(R.id.widgetTitle, pendingIntent)

                    setOnClickPendingIntent(R.id.taskContainer, pendingIntent)
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }

    companion object {
        fun updateWidget(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, EventCalendarWidget::class.java)
            val ids = appWidgetManager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                EventCalendarWidget().onUpdate(context, appWidgetManager, ids)
            }
        }
    }
}