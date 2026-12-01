package com.villagemanager.coc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VillageApp() }
    }
}

private data class Upgrade(val name: String, val level: String, val time: String, val status: String)
private val upgrades = listOf(
    Upgrade("Town Hall", "Level 12", "—", "Completed"),
    Upgrade("Archer Tower", "Level 10 → 11", "2d 6h", "Planned"),
    Upgrade("Laboratory", "Level 8 → 9", "1d 12h", "Planned"),
    Upgrade("Gold Storage", "Level 11 → 12", "8h", "Planned")
)

@Composable
fun VillageApp() {
    var tab by remember { mutableStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme()) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Dashboard") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.Build, null) }, label = { Text("Planner") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Group, null) }, label = { Text("Builders") })
                    NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.History, null) }, label = { Text("Activity") })
                }
            }
        ) { padding ->
            when(tab) {
                0 -> Dashboard(Modifier.padding(padding))
                1 -> Planner(Modifier.padding(padding))
                2 -> Builders(Modifier.padding(padding))
                else -> ActivityPage(Modifier.padding(padding))
            }
        }
    }
}

@Composable
fun Dashboard(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Village overview", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Text("Your progress at a glance", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item {
            Card {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Town Hall", style = MaterialTheme.typography.titleMedium)
                    Text("Level 12", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(progress = { 0.65f }, modifier = Modifier.fillMaxWidth())
                    Text("Village profile is demo data. Update it in future versions.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("Resources", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ResourceCard("Gold", "5.2M", Modifier.weight(1f))
                ResourceCard("Elixir", "4.8M", Modifier.weight(1f))
            }
        }
        item { ResourceCard("Dark Elixir", "62K", Modifier.fillMaxWidth()) }
        item { Text("Next priorities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        item { PriorityRow("Laboratory", "Keep research progressing") }
        item { PriorityRow("Archer Tower", "Upgrade planned") }
    }
}

@Composable
fun ResourceCard(name: String, amount: String, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.padding(16.dp)) {
        Text(name, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Text(amount, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    } }
}
@Composable fun PriorityRow(title: String, desc: String) {
    Card { Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Flag, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Column { Text(title, fontWeight = FontWeight.SemiBold); Text(desc, style = MaterialTheme.typography.bodySmall) }
    } }
}
@Composable fun Planner(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Upgrade planner", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Text("Track and organize upgrades manually.") }
        items(upgrades) { u ->
            Card { Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(u.name, fontWeight = FontWeight.Bold)
                Text(u.level)
                Text("Duration: ${u.time}", style = MaterialTheme.typography.bodySmall)
                Text(u.status, color = MaterialTheme.colorScheme.primary)
            } }
        }
        item { Text("Planning data is illustrative and can be customized.", style = MaterialTheme.typography.bodySmall) }
    }
}
@Composable fun Builders(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Builders", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card { Column(Modifier.padding(18.dp)) {
            Text("Builder availability", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text("5 builders • demo status")
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { 0.4f }, modifier = Modifier.fillMaxWidth())
            Text("2 assigned • 3 available (sample data)")
        } }
        Text("Builder assignments will be editable in a later phase.")
    }
}
@Composable fun ActivityPage(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Activity", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card { Column(Modifier.padding(16.dp)) {
            Text("Project initialized", fontWeight = FontWeight.SemiBold)
            Text("Your activity timeline will appear here.")
        } }
    }
}
