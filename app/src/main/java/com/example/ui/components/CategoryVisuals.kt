package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.CategoryId
import com.example.ui.theme.AccentAmberRed
import com.example.ui.theme.AccentAmberRedSoft
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCoralSoft
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentEmeraldSoft
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentGoldSoft
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentIndigoSoft
import com.example.ui.theme.AccentOcean
import com.example.ui.theme.AccentOceanSoft
import com.example.ui.theme.AccentOlive
import com.example.ui.theme.AccentOliveSoft
import com.example.ui.theme.AccentPlum
import com.example.ui.theme.AccentPlumSoft
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealSoft

data class CategoryVisual(
    val icon: ImageVector,
    val accent: Color,
    val container: Color,
)

@Composable
fun categoryVisualFor(categoryId: CategoryId, darkTheme: Boolean): CategoryVisual {
    return when (categoryId) {
        CategoryId.GREETINGS -> {
            val accent = if (darkTheme) AccentTealSoft else AccentTeal
            CategoryVisual(
                icon = Icons.Rounded.Forum,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
        CategoryId.WORKPLACE -> {
            val accent = if (darkTheme) AccentGoldSoft else AccentGold
            CategoryVisual(
                icon = Icons.Rounded.Factory,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.14f),
            )
        }
        CategoryId.HOSPITAL -> {
            val accent = if (darkTheme) AccentCoralSoft else AccentCoral
            CategoryVisual(
                icon = Icons.Rounded.LocalHospital,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
        CategoryId.SHOPPING -> {
            val accent = if (darkTheme) AccentEmeraldSoft else AccentEmerald
            CategoryVisual(
                icon = Icons.Rounded.Storefront,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
        CategoryId.TRANSPORT -> {
            val accent = if (darkTheme) AccentOceanSoft else AccentOcean
            CategoryVisual(
                icon = Icons.Rounded.DirectionsBus,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
        CategoryId.EMERGENCY -> {
            val accent = if (darkTheme) AccentAmberRedSoft else AccentAmberRed
            CategoryVisual(
                icon = Icons.Rounded.Shield,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
        CategoryId.BANKING -> {
            val accent = if (darkTheme) AccentIndigoSoft else AccentIndigo
            CategoryVisual(
                icon = Icons.Rounded.AccountBalance,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
        CategoryId.HOUSING -> {
            val accent = if (darkTheme) AccentOliveSoft else AccentOlive
            CategoryVisual(
                icon = Icons.Rounded.HomeWork,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
        CategoryId.PHONE_DELIVERY -> {
            val accent = if (darkTheme) AccentPlumSoft else AccentPlum
            CategoryVisual(
                icon = Icons.Rounded.PhoneAndroid,
                accent = accent,
                container = accent.copy(alpha = if (darkTheme) 0.18f else 0.12f),
            )
        }
    }
}
