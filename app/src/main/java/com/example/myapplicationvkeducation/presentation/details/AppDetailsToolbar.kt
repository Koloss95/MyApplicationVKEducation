package com.example.myapplicationvkeducation.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder

@Composable
fun AppDetailsToolbar(
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    isInWishlist: Boolean,
    onWishlistClick: () -> Unit,
    wishlistEnabled: Boolean,
    shareEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Назад",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Row {
            IconButton(
                onClick = onWishlistClick,
                enabled = wishlistEnabled
            ) {
                Icon(
                    imageVector = if (isInWishlist) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = if (isInWishlist) {
                        "Убрать из понравившихся"
                    } else {
                        "Добавить в понравившиеся"
                    }
                )
            }

            IconButton(onClick = onShareClick, enabled = shareEnabled) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Поделиться",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
