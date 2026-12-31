package com.swordfish.lemuroid.lib.achievements

import com.swordfish.lemuroid.lib.library.SystemID

/** Maps Lemuroid systems to the identifiers in rcheevos' rc_systems.h. */
object RetroAchievementsSystems {
    private val discExtensions = setOf("cue", "chd", "ccd", "m3u")

    fun getSystemId(
        systemId: SystemID,
        fileName: String,
    ): Int? =
        when (systemId) {
            SystemID.GENESIS -> 1
            SystemID.N64 -> 2
            SystemID.SNES -> 3
            SystemID.GB -> 4
            SystemID.GBA -> 5
            SystemID.GBC -> 6
            SystemID.NES -> 7
            SystemID.PC_ENGINE ->
                if (fileName.substringAfterLast('.').lowercase() in discExtensions) 76 else 8
            SystemID.SEGACD -> 9
            SystemID.SMS -> 11
            SystemID.PSX -> 12
            SystemID.LYNX -> 13
            SystemID.NGP, SystemID.NGC -> 14
            SystemID.GG -> 15
            SystemID.GCN -> 16
            SystemID.NDS -> 18
            SystemID.PS2 -> 21
            SystemID.ATARI2600 -> 25
            SystemID.FBNEO, SystemID.MAME2003PLUS -> 27
            SystemID.PSP -> 41
            SystemID.ATARI7800 -> 51
            SystemID.WS, SystemID.WSC -> 53
            // Identification of these systems is not supported.
            SystemID.DOS, SystemID.NINTENDO_3DS -> null
        }
}
