package com.bominventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bominventory.domain.model.ComponentCategory
import com.bominventory.ui.theme.*

@Composable
fun CategoryChip(
    category: ComponentCategory,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, text) = when (category) {
        ComponentCategory.RESISTOR -> CategoryResistor to "Résistance"
        ComponentCategory.CAPACITOR -> CategoryCapacitor to "Condensateur"
        ComponentCategory.INDUCTOR -> CategoryInductor to "Inductance"
        ComponentCategory.DIODE -> CategoryDiode to "Diode"
        ComponentCategory.TRANSISTOR -> CategoryTransistor to "Transistor"
        ComponentCategory.IC -> CategoryIC to "IC"
        ComponentCategory.CONNECTOR -> CategoryConnector to "Connecteur"
        ComponentCategory.CRYSTAL -> CategoryCrystal to "Cristal"
        ComponentCategory.LED -> CategoryLED to "LED"
        ComponentCategory.SWITCH -> CategoryOther to "Interrupteur"
        ComponentCategory.FUSE -> CategoryOther to "Fusible"
        ComponentCategory.RELAY -> CategoryOther to "Relais"
        ComponentCategory.SENSOR -> CategoryOther to "Capteur"
        ComponentCategory.MODULE -> CategoryOther to "Module"
        ComponentCategory.OTHER -> CategoryOther to "Autre"
    }
    
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
