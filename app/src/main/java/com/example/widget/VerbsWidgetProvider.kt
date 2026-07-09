@file:Suppress("RestrictedApi")
package com.example.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.action.actionStartService
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.R
import com.example.data.database.AppDatabase
import com.example.data.repository.LanguageRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date
import androidx.core.content.edit

class VerbsWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val database = AppDatabase.getDatabase(context, CoroutineScope(Dispatchers.IO))
        val repository = LanguageRepository(database.verbDao(), database.progressDao(), database.linkingWordDao())
        
        val sharedPrefs = context.getSharedPreferences("english_learner_prefs", Context.MODE_PRIVATE)
        val selectedCategory = sharedPrefs.getString("selected_category", "General") ?: "General"
        
        // Use local cached data to avoid slow network Firestore requests on widget rebuilds
        val dailyPack = repository.getCachedDailyPack(selectedCategory, Date())
        val verbs = dailyPack.verbs
        
        // Retrieve current page index from SharedPreferences
        val currentIndex = sharedPrefs.getInt("widget_index_verbs", 0)

        provideContent {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ImageProvider(R.drawable.widget_background_verbs))
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Arrow (Previous)
                Box(
                    modifier = GlanceModifier
                        .fillMaxHeight()
                        .width(32.dp)
                        .clickable(actionRunCallback<NavigateVerbsCallback>(
                            actionParametersOf(NavigateVerbsCallback.DirectionKey to "prev")
                        )),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFA5B4FC)),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Center Content Card
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (verbs.isEmpty()) {
                        Box(
                            modifier = GlanceModifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cargando...",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF94A3B8)),
                                    fontSize = 13.sp
                                )
                            )
                        }
                    } else {
                        // Ensure safe index mapping
                        val safeIndex = if (currentIndex >= verbs.size) 0 else currentIndex
                        val verb = verbs[safeIndex]!!
                        val circledNumbers = listOf("①", "②", "③", "④", "⑤")
                        val currentNumStr = if (safeIndex < circledNumbers.size) circledNumbers[safeIndex] else "${safeIndex + 1}"

                        // Top Row (Circle Index & Volume Speaker Icon)
                        Row(
                            modifier = GlanceModifier.fillMaxWidth().padding(bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentNumStr,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFE0E7FF)),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = GlanceModifier.defaultWeight())
                            // Speaker icon clickable to speak Spanish translation
                            Box(
                                modifier = GlanceModifier
                                    .padding(4.dp)
                                    .clickable(actionStartService(
                                        Intent(context, TtsService::class.java).apply {
                                            putExtra("text", verb.spanish)
                                        }
                                    ))
                            ) {
                                Text(
                                    text = "🔊",
                                    style = TextStyle(
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }

                        // Verb forms and translation
                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = verb.present,
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            )
                            Text(
                                text = verb.past,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFE2E8F0)),
                                    fontSize = 13.sp
                                )
                            )
                            Text(
                                text = verb.participle,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFE2E8F0)),
                                    fontSize = 13.sp
                                )
                            )
                            Text(
                                text = "${verb.spanish} (${verb.pronunciation})",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFA5B4FC)),
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.sp
                                ),
                                modifier = GlanceModifier.padding(top = 2.dp)
                            )
                            
                            if (verb.exampleEnglish.isNotEmpty()) {
                                Text(
                                    text = verb.exampleEnglish,
                                    style = TextStyle(
                                        color = ColorProvider(Color(0xFF94A3B8)),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = GlanceModifier.padding(top = 4.dp),
                                    maxLines = 1
                                )
                            }
                        }

                        // Bottom Pagination Indicator Dots
                        Row(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = GlanceModifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            for (i in 0 until verbs.size) {
                                val isActive = i == safeIndex
                                val dotText = if (isActive) "●" else "○"
                                val dotColor = if (isActive) Color.White else Color(0xFF475569)
                                Text(
                                    text = "$dotText ",
                                    style = TextStyle(
                                        color = ColorProvider(dotColor),
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Right Arrow (Next)
                Box(
                    modifier = GlanceModifier
                        .fillMaxHeight()
                        .width(32.dp)
                        .clickable(actionRunCallback<NavigateVerbsCallback>(
                            actionParametersOf(NavigateVerbsCallback.DirectionKey to "next")
                        )),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "›",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFA5B4FC)),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

class NavigateVerbsCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val direction = parameters[DirectionKey] ?: return
        val sharedPrefs = context.getSharedPreferences("english_learner_prefs", Context.MODE_PRIVATE)
        val currentIndex = sharedPrefs.getInt("widget_index_verbs", 0)

        val database = AppDatabase.getDatabase(context, CoroutineScope(Dispatchers.IO))
        val repository = LanguageRepository(database.verbDao(), database.progressDao(), database.linkingWordDao())
        val selectedCategory = sharedPrefs.getString("selected_category", "General") ?: "General"
        
        // Use fast cached query to avoid locking thread with network calls on action click
        val size = repository.getCachedDailyPack(selectedCategory, Date()).verbs.size.coerceAtLeast(1)

        val newIndex = if (direction == "next") {
            (currentIndex + 1) % size
        } else {
            (currentIndex - 1 + size) % size
        }

        // Save synchronously using commit=true to avoid race conditions during recomposition
        sharedPrefs.edit(commit = true) { putInt("widget_index_verbs", newIndex) }
        
        VerbsWidget().update(context, glanceId)
    }

    companion object {
        val DirectionKey = ActionParameters.Key<String>("direction")
    }
}

class VerbsWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VerbsWidget()
}
