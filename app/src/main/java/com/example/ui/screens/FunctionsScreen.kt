package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.IntentHelpers
import com.example.ui.navigation.CompassRoute
import com.example.ui.navigation.CurriculumRoute
import com.example.ui.navigation.GamesRoute
import com.example.ui.navigation.GpaRoute
import com.example.ui.navigation.RequestsRoute
import com.example.ui.navigation.TestsRoute
import com.example.ui.navigation.TimerRoute
import com.example.ui.strings.s
import com.example.ui.theme.LocalUnecPalette

@Composable
fun FunctionsScreen(onNavigate: (Any) -> Unit) {
    DirectoryList {
        heading("functionsStudy")
        websiteEntry("navStudyDesk", Icons.Rounded.Bookmarks, "/#/functions")
        entry("navTests", Icons.Rounded.Quiz) { onNavigate(TestsRoute()) }
        entry("navGpa", Icons.Rounded.Calculate) { onNavigate(GpaRoute) }
        entry("navPlan", Icons.Rounded.EventNote) { onNavigate(CurriculumRoute) }
        entry("navCompass", Icons.Rounded.Explore) { onNavigate(CompassRoute) }
        entry("navRequests", Icons.Rounded.Forum) { onNavigate(RequestsRoute) }
        entry("navTimer", Icons.Rounded.Timer) { onNavigate(TimerRoute) }

        heading("functionsCampus")
        entry("navGames", Icons.Rounded.SportsEsports) { onNavigate(GamesRoute) }
        websiteEntry("navStudentPlus", Icons.Rounded.Wallet, "/#/student-plus")
        websiteEntry("navCareer", Icons.Rounded.Work, "/#/career")
        websiteEntry("navOnlineDashboard", Icons.Rounded.Person, "/#/dashboard")
    }
}

@Composable
fun GamesScreen(onOpenUnepoly: () -> Unit) {
    DirectoryList {
        item(key = "unepoly") {
            MoreRowItem(
                Icons.Rounded.Casino, "Unepoly", onOpenUnepoly,
                testTag = "unepoly", subtitle = s("unepolyOffline")
            )
        }
        websiteEntry("gamesRingEscape", Icons.Rounded.SportsEsports, "/#/games/ring-escape")
        websiteEntry("gamesTowerDescent", Icons.Rounded.SportsEsports, "/#/games/tower-descent")
        websiteEntry("gamesSemesterDefense", Icons.Rounded.SportsEsports, "/games/semester-defense/")
        websiteEntry("gamesArena", Icons.Rounded.SportsEsports, "/#/games/records")
    }
}

@Composable
private fun DirectoryList(content: LazyListScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

private fun LazyListScope.heading(key: String) {
    item(key = key) {
        Text(
            s(key),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = LocalUnecPalette.current.accent2
        )
    }
}

private fun LazyListScope.entry(key: String, icon: ImageVector, onOpen: () -> Unit) {
    item(key = key) {
        MoreRowItem(icon, s(key), onOpen, testTag = key)
    }
}

private fun LazyListScope.websiteEntry(key: String, icon: ImageVector, path: String) {
    item(key = key) {
        val context = LocalContext.current
        MoreRowItem(
            icon, s(key), { IntentHelpers.openUrl(context, "https://unecstudentshub.com$path") },
            testTag = key, subtitle = s("opensInBrowser")
        )
    }
}
