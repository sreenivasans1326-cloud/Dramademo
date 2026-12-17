package com.example.dramademo

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Episode(val number: Int, val title: String)
data class Series(val title: String, val blurb: String, val episodes: List<Episode>)

val sampleSeries = listOf(
    Series("The Lighthouse Keeper", "A quiet island hides a loud secret.",
        (1..8).map { Episode(it, "Episode $it") }),
    Series("Monsoon Mornings", "Two rivals share one tiny cafe.",
        (1..6).map { Episode(it, "Episode $it") }),
    Series("Clockwork Heist", "A crew, a vault, and a ticking plan.",
        (1..10).map { Episode(it, "Episode $it") }),
)

const val FREE_EPISODES = 3

class EntitlementStore(context: Context) {
    private val prefs = context.getSharedPreferences("entitlements", Context.MODE_PRIVATE)

    var isPremium: Boolean
        get() = prefs.getBoolean("premium", true)
        set(value) = prefs.edit().putBoolean("premium", value).apply()

    fun canWatch(episode: Episode): Boolean = isPremium || episode.number <= FREE_EPISODES
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = EntitlementStore(applicationContext)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) { App(store) }
            }
        }
    }
}

@Composable
fun App(store: EntitlementStore) {
    var premium by remember { mutableStateOf(store.isPremium) }
    var status by remember { mutableStateOf("Tap an episode to play") }

    Column(Modifier.padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("DramaDemo", style = MaterialTheme.typography.headlineMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Premium  ")
                Switch(checked = premium, onCheckedChange = {
                    premium = it
                    store.isPremium = it
                })
            }
        }
        Text(status, Modifier.padding(vertical = 8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sampleSeries) { series ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(series.title, style = MaterialTheme.typography.titleLarge)
                        Text(series.blurb, style = MaterialTheme.typography.bodyMedium)
                        series.episodes.forEach { ep ->
                            val unlocked = premium || ep.number <= FREE_EPISODES
                            Text(
                                text = (if (unlocked) "▶ " else "🔒 ") + ep.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        status = if (unlocked)
                                            "Playing ${series.title} - ${ep.title}"
                                        else
                                            "${ep.title} is locked. Turn on Premium."
                                    }
                                    .padding(vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
