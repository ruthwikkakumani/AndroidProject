package com.findit.campus

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.test.platform.app.InstrumentationRegistry
import com.findit.campus.data.local.ConversationSummary
import com.findit.campus.data.local.MessageEntity
import com.findit.campus.data.local.ThreadEntity
import com.findit.campus.model.Item
import com.findit.campus.model.ItemStatus
import com.findit.campus.model.ItemType
import com.findit.campus.ui.auth.LoginScreen
import com.findit.campus.ui.auth.WelcomeScreen
import com.findit.campus.ui.chat.ChatActions
import com.findit.campus.ui.chat.ChatContent
import com.findit.campus.ui.chat.ChatUiState
import com.findit.campus.ui.chat.InboxContent
import com.findit.campus.ui.detail.ItemDetailBody
import com.findit.campus.ui.home.DiscoverScreen
import com.findit.campus.ui.home.HomeUiState
import com.findit.campus.ui.map.MapScreen
import com.findit.campus.ui.map.MapUiState
import com.findit.campus.ui.mine.MineScreen
import com.findit.campus.ui.mine.MineUiState
import com.findit.campus.ui.navigation.CampusNavigationBar
import com.findit.campus.ui.post.PostForm
import com.findit.campus.ui.post.PostScreen
import com.findit.campus.ui.post.PostUiState
import com.findit.campus.ui.scan.ScanScreen
import com.findit.campus.ui.scan.ScanUiState
import com.findit.campus.ui.theme.FindItTheme
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Renders the main screens in light and dark for design review. Not a behavior test. */
class DesignShotsTest {
    @get:Rule val rule = createComposeRule()

    @Test fun captureMainScreens() {
        val now = System.currentTimeMillis()
        val lost = item(81, ItemType.LOST, "Navy bottle", "Bottles", "Library", "Matte navy bottle with a white sticker.", now - 3_600_000)
        val found = item(82, ItemType.FOUND, "Silver key ring", "Keys", "Block 34", "Three keys on a plain ring.", now - 7_200_000)
        val bag = item(83, ItemType.LOST, "Black backpack", "Bags", "Cafeteria", "Small black backpack, front pocket.", now - 86_400_000)
        val home = HomeUiState(items = listOf(lost, found, bag), loading = false, type = ItemType.LOST)
        var frame by mutableStateOf("welcome" to false)
        rule.setContent {
            val (name, dark) = frame
            val scaffolded = name == "login" || name == "chat" || name == "detail" || name == "report"
            FindItTheme(darkTheme = dark) {
                Surface(Modifier.fillMaxSize().then(if (scaffolded) Modifier else Modifier.statusBarsPadding())) {
                    when (name) {
                        "welcome" -> WelcomeScreen({}, {})
                        "login" -> LoginScreen({}, { _, _ -> }, {}, {}, error = null)
                        "home" -> HomeShell("discover", home)
                        "home-found-empty" -> HomeShell("discover", HomeUiState(loading = false, type = ItemType.FOUND), "Lovely Professional University — Phagwara")
                        "profile" -> Profile(listOf(lost, found.copy(status = ItemStatus.REUNITED)))
                        "messages" -> Messages(now)
                        "chat" -> Conversation(lost, now)
                        "detail" -> ItemDetailBody(lost.copy(hasCoordinates = false), emptyList(), { _ -> }, {}, {}, viewerId = 7)
                        "report" -> Report(name == "report" && !dark)
                        "scan" -> ScanScreen(ScanUiState(), { _ -> }, { _ -> }, { _ -> }, { _ -> })
                        "map" -> MapScreen(MapUiState(items = listOf(lost.copy(hasCoordinates = false))), { _ -> }, { _ -> }, { _ -> }, {}, { _ -> }, { _ -> }, { _ -> })
                    }
                }
            }
        }
        listOf("welcome", "login", "home", "home-found-empty", "profile", "messages", "chat", "detail", "report", "scan", "map").forEach { name ->
            listOf(false, true).forEach { dark ->
                frame = name to dark
                rule.waitForIdle()
                val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
                val folder = File(InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null), "design-shots")
                folder.mkdirs()
                File(folder, "$name-${if (dark) "dark" else "light"}.png").outputStream().use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            }
        }
    }

    @Composable
    private fun HomeShell(route: String, state: HomeUiState, displayCampus: String = "City College") {
        Column(Modifier.fillMaxSize()) {
            DiscoverScreen(
                state, false,
                onQuery = { _ -> }, onType = { _ -> }, onOpenOnly = { _ -> }, onCategory = { _ -> }, onClear = {},
                onOpenItem = { _ -> }, onSelect = { _ -> }, onReunite = { _ -> }, onDelete = { _ -> },
                displayName = "Rhea Kapoor", campusName = displayCampus, viewerId = 7,
                onFound = { _ -> }, onPostFound = {}, onPostLost = {}, unreadCount = 2,
                modifier = Modifier.weight(1f),
            )
            CampusNavigationBar(route, unread = 2) {}
        }
    }

    @Composable
    private fun Profile(items: List<Item>) {
        Column(Modifier.fillMaxSize()) {
            MineScreen(
                MineUiState(items = items, loading = false, syncNote = ""),
                onOpen = { _ -> }, accountName = "Rhea Kapoor", campusName = "City College",
                modifier = Modifier.weight(1f), email = "rhea@citycollege.edu",
            )
            CampusNavigationBar("mine") {}
        }
    }

    @Composable
    private fun Messages(now: Long) {
        Column(Modifier.fillMaxSize()) {
            InboxContent(
                conversations = listOf(
                    ConversationSummary(4, 81, "Navy bottle", "Arun Mehta", null, "I think I have this. Blue sticker?", now - 120_000, 1, false, false, false, false),
                ),
                notifications = emptyList(),
                onOpen = { _ -> },
                onMarkRead = {},
                modifier = Modifier.weight(1f),
            )
            CampusNavigationBar("inbox", unread = 1) {}
        }
    }

    @Composable
    private fun Conversation(report: Item, now: Long) {
        val thread = ThreadEntity(4, report.id, 7, 9, "OPEN", now - 600_000)
        ChatContent(
            ChatUiState(
                thread = thread, item = report, personName = "Arun Mehta", viewerId = 7, loading = false, onlineAccount = true,
                messages = listOf(
                    MessageEntity(1, 4, 9, "I think I have this. Blue sticker on the cap?", null, now - 180_000),
                    MessageEntity(2, 4, 7, "Yes. Can we meet at the library desk?", null, now - 60_000),
                ),
            ),
            ChatActions({ _ -> }, {}, {}, { _ -> }, { _ -> }, { _ -> }, { _ -> }, { _ -> }, {}, {}, {}),
            onBack = {},
        )
    }

    @Composable
    private fun Report(lost: Boolean) {
        PostScreen(
            PostUiState(form = PostForm(type = if (lost) ItemType.LOST else ItemType.FOUND, title = "Navy bottle", description = "Matte navy bottle with a white sticker.", category = "Bottles", zoneName = "Library")),
            onType = { _ -> }, onTitle = { _ -> }, onDescription = { _ -> }, onCategory = { _ -> }, onWhen = { _ -> },
            onContact = { _ -> }, onPlaceName = { _ -> }, onPrivateDetail = { _ -> }, onUseLocation = {},
            onPhoto = { _ -> }, onClearPhoto = {}, onSave = { _ -> }, onDismissDuplicate = {}, onViewDuplicate = { _ -> },
            onConsumeMessage = {}, onBack = {},
        )
    }

    private fun item(id: Long, type: ItemType, title: String, category: String, zone: String, description: String, at: Long) = Item(
        id = id, title = title, description = description, category = category, type = type,
        zoneName = zone, createdAt = at, ownerId = 4, hasCoordinates = false,
    )
}
