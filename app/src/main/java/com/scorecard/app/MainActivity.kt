package com.scorecard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF087F5B)
private val DarkGreen = Color(0xFF075A43)
private val Blue = Color(0xFF2D66B3)
private val Amber = Color(0xFFF7B84B)
private val Ink = Color(0xFF17221E)
private val Surface = Color(0xFFF4F7F5)

data class Match(
    val sport: String,
    val league: String,
    val status: String,
    val teamA: String,
    val teamB: String,
    val scoreA: String,
    val scoreB: String,
    val detailA: String = "",
    val detailB: String = "",
    val time: String = ""
)

data class Player(
    val name: String,
    val team: String,
    val stat: String,
    val label: String,
    val initials: String,
    val sport: String
)

object DemoData {
    val live = listOf(
        Match("Cricket", "T20 World Cup", "LIVE • 14.2 OVERS", "IND", "AUS",
            "186/4", "92/3", "R. Sharma 74*", "M. Marsh 41"),
        Match("Football", "Premier League", "67'", "ARS", "LIV",
            "2", "1", "Bukayo Saka 28'", "Mohamed Salah 61'")
    )
    val upcoming = listOf(
        Match("Cricket", "ODI Series", "Tomorrow • 14:00", "ENG", "NZ", "", "", time = "Tomorrow, 14:00"),
        Match("Football", "La Liga", "Today • 22:30", "FCB", "ATM", "", "", time = "Today, 22:30"),
        Match("Cricket", "T20 League", "Sat • 19:30", "CSK", "MI", "", "", time = "Sat, 19:30")
    )
    val players = listOf(
        Player("Virat Kohli", "India", "82.1", "ODI Average", "VK", "Cricket"),
        Player("Mohammed Shami", "India", "29", "Test Wickets", "MS", "Cricket"),
        Player("Mohamed Salah", "Liverpool", "28", "Goals", "MS", "Football"),
        Player("Bukayo Saka", "Arsenal", "16", "Goals", "BS", "Football")
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Green,
                    secondary = Blue,
                    background = Surface,
                    surface = Surface
                )
            ) { ScorecardApp() }
        }
    }
}

@Composable
fun ScorecardApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    Scaffold(
        containerColor = Surface,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val tabs = listOf(
                    Triple("Home", Icons.Default.Home, 0),
                    Triple("Matches", Icons.Default.SportsSoccer, 1),
                    Triple("Stats", Icons.Default.BarChart, 2),
                    Triple("Players", Icons.Default.Person, 3)
                )
                tabs.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Green,
                            selectedTextColor = Green,
                            indicatorColor = Color(0xFFE0F1EB)
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> HomeScreen(Modifier.padding(padding))
            1 -> MatchesScreen(Modifier.padding(padding))
            2 -> StatsScreen(Modifier.padding(padding))
            3 -> PlayersScreen(Modifier.padding(padding))
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(subtitle, fontSize = 13.sp, color = Color(0xFF718078))
        }
        Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp) {
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications", tint = Green)
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Header("Good morning", "Thursday, 11 December") }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("Live now", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                Spacer(Modifier.height(10.dp))
                DemoData.live.forEach { MatchCard(it); Spacer(Modifier.height(10.dp)) }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Upcoming", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                    Text("View all", fontSize = 13.sp, color = Green, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                DemoData.upcoming.take(2).forEach { UpcomingRow(it) }
            }
        }
    }
}

@Composable
private fun MatchCard(match: Match) {
    val accent = if (match.sport == "Cricket") Green else Blue
    Card(colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(match.league.uppercase(), fontSize = 11.sp, color = Color(0xFF7A8680),
                    fontWeight = FontWeight.Bold)
                Surface(color = Color(0xFFE8F4EF), shape = RoundedCornerShape(20.dp)) {
                    Text(match.status, Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        fontSize = 10.sp, color = accent, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            MatchTeamRow(match.teamA, match.scoreA, match.detailA, accent)
            Spacer(Modifier.height(10.dp))
            MatchTeamRow(match.teamB, match.scoreB, match.detailB, accent)
        }
    }
}

@Composable
private fun MatchTeamRow(team: String, score: String, detail: String, accent: Color) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center) {
                Text(team.take(2), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(team, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Ink)
                if (detail.isNotEmpty()) Text(detail, fontSize = 11.sp, color = Color(0xFF87918C))
            }
        }
        Text(score, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Ink)
    }
}

@Composable
private fun UpcomingRow(match: Match) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), Arrangement.SpaceBetween,
            Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(Surface),
                    contentAlignment = Alignment.Center) {
                    Icon(if (match.sport == "Cricket") Icons.Default.SportsCricket else Icons.Default.SportsSoccer,
                        contentDescription = null, tint = Green)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("${match.teamA} vs ${match.teamB}", fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp, color = Ink)
                    Text(match.league, fontSize = 11.sp, color = Color(0xFF87918C))
                }
            }
            Text(match.time, fontSize = 11.sp, color = Green, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End)
        }
    }
}

@Composable
private fun MatchesScreen(modifier: Modifier = Modifier) {
    var sport by remember { mutableStateOf("All") }
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Header("Matches", "Live scores & fixtures") }
        item {
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Cricket", "Football").forEach {
                    FilterChip(selected = sport == it, onClick = { sport = it }, label = { Text(it) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Green, selectedLabelColor = Color.White))
                }
            }
        }
        item { Text("LIVE", Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Green) }
        items(DemoData.live.filter { sport == "All" || it.sport == sport }) { MatchCard(it) }
        item { Text("UPCOMING", Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF87918C)) }
        items(DemoData.upcoming.filter { sport == "All" || it.sport == sport }) { UpcomingRow(it) }
    }
}

@Composable
private fun StatsScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header("Statistics", "Team and tournament insights") }
        item {
            Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkGreen),
                shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Top run scorer", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Virat Kohli", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        StatValue("Runs", "765")
                        StatValue("Average", "95.62")
                        StatValue("Strike rate", "97.83")
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text("Competition leaders", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                Spacer(Modifier.height(8.dp))
                LeaderRow(1, "Mohammed Shami", "29 wickets")
                LeaderRow(2, "Adam Zampa", "23 wickets")
                LeaderRow(3, "Daryl Mitchell", "552 runs")
            }
        }
    }
}

@Composable
private fun StatValue(label: String, value: String) {
    Column {
        Text(value, color = Amber, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
    }
}

@Composable
private fun LeaderRow(rank: Int, name: String, stat: String) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("$rank", Modifier.width(28.dp), fontWeight = FontWeight.Bold, color = Green)
            Text(name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = Ink)
            Text(stat, fontSize = 12.sp, color = Color(0xFF87918C))
        }
    }
}

@Composable
private fun PlayersScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Header("Players", "Profiles and key statistics") }
        item {
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = true, onClick = {}, label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Green, selectedLabelColor = Color.White))
                FilterChip(selected = false, onClick = {}, label = { Text("Cricket") })
                FilterChip(selected = false, onClick = {}, label = { Text("Football") })
            }
        }
        item { Spacer(Modifier.height(4.dp)) }
        items(DemoData.players) { PlayerCard(it) }
    }
}

@Composable
private fun PlayerCard(player: Player) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Green),
                contentAlignment = Alignment.Center) {
                Text(player.initials, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(player.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                Text("${player.team} • ${player.sport}", fontSize = 11.sp, color = Color(0xFF87918C))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(player.stat, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Green)
                Text(player.label, fontSize = 9.sp, color = Color(0xFF87918C), textAlign = TextAlign.End)
            }
        }
    }
}
