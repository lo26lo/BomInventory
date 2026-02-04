package com.bominventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.bominventory.domain.model.SyncStatus
import com.bominventory.ui.theme.ConflictColor
import com.bominventory.ui.theme.PendingColor
import com.bominventory.ui.theme.SyncedColor

@Composable
fun SyncStatusIndicator(
    status: SyncStatus,
    modifier: Modifier = Modifier
) {
    val color = when (status) {
        SyncStatus.SYNCED -> SyncedColor
        SyncStatus.PENDING -> PendingColor
        SyncStatus.CONFLICT -> ConflictColor
    }
    
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}
