package com.example.nasabahcompose.ui.nasabah.components.commons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.nasabahcompose.R

@Composable
fun MyNavbarBar(navController: NavController, username: String) {
    val items = listOf(
        BottomMenuItem("Home", painterResource(R.drawable.ic_home), "home"),
        BottomMenuItem("History", painterResource(R.drawable.ic_history), "history"),
        BottomMenuItem("Ask", painterResource(R.drawable.ic_ask), "ask"),
        BottomMenuItem("User", painterResource(R.drawable.ic_user), "user")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(), // Tambahkan padding untuk navigation bar
        color = Color.White,
        shadowElevation = 12.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route

                BottomNavItem(
                    item = item,
                    isSelected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            navController.navigate(item.route) {
                                launchSingleTop = true
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    item: BottomMenuItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = interactionSource,
                indication = rememberRipple(bounded = true, radius = 40.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            Icon(
                painter = item.icon,
                contentDescription = item.label,
                tint = if (isSelected) Color(0xFF1A4AC3) else Color(0xFF9CA3AF),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) Color(0xFF1A4AC3) else Color(0xFF9CA3AF),
                maxLines = 1
            )
        }
    }
}

data class BottomMenuItem(val label: String, val icon: Painter, val route: String)

@Composable
fun prepareBottomMenu(): List<BottomMenuItem> {
    return listOf(
        BottomMenuItem("Home", painterResource(R.drawable.ic_home), "home"),
        BottomMenuItem("History", painterResource(R.drawable.ic_history), "history"),
        BottomMenuItem("Ask", painterResource(R.drawable.ic_ask), "ask"),
        BottomMenuItem("User", painterResource(R.drawable.ic_user), "user")
    )
}