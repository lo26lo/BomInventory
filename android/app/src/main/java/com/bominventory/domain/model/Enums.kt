package com.bominventory.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ComponentCategory {
    RESISTOR,
    CAPACITOR,
    INDUCTOR,
    DIODE,
    TRANSISTOR,
    IC,
    CONNECTOR,
    CRYSTAL,
    LED,
    SWITCH,
    FUSE,
    RELAY,
    SENSOR,
    MODULE,
    OTHER
}

@Serializable
enum class Supplier {
    DIGIKEY,
    MOUSER,
    LCSC,
    ALIEXPRESS,
    OTHER
}

@Serializable
enum class SyncStatus {
    SYNCED,
    PENDING,
    CONFLICT
}

@Serializable
enum class ProjectStatus {
    IN_PROGRESS,
    COMPLETED,
    PAUSED,
    CANCELLED
}
