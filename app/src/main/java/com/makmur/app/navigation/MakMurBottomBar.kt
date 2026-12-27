package com.makmur.app.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.ui.theme.InkFaint
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.Pink
import com.makmur.app.ui.theme.PinkStrong
import com.makmur.app.ui.theme.White

// Empat menu utama sesuai SRS 4.1. needsAccount berarti Guest akan ditawari login dulu.
enum class MainTab(
    val route: String,
    val label: String,
    val needsAccount: Boolean,
    @param:DrawableRes val icon: Int
) {
    HOME("home", "Home", false, R.drawable.ic_home),
    CATEGORY("category", "Kategori", false, R.drawable.ic_grid),
    FAVORITES("favorites", "Favorit", true, R.drawable.ic_heart),
    PROFILE("profile", "Profil", true, R.drawable.ic_user)
}

@Composable
fun MakMurBottomBar(current: String?, onSelect: (MainTab) -> Unit) {
    Column {
        HorizontalDivider()
        NavigationBar(containerColor = White, tonalElevation = 0.dp) {
            MainTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = current == tab.route,
                    onClick = { onSelect(tab) },
                    // Label sudah dibacakan, jadi ikon tidak perlu deskripsi sendiri.
                    icon = { Icon(painterResource(tab.icon), contentDescription = null, modifier = Modifier.size(24.dp)) },
                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Pink, selectedTextColor = PinkStrong, indicatorColor = Color.Transparent,
                        unselectedIconColor = InkFaint, unselectedTextColor = InkSoft
                    )
                )
            }
        }
    }
}
