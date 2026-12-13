package de.gebetszeiten.hamburg.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val GebetszeitenShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object SegmentedListShapes {
    val Top = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    val Middle = RoundedCornerShape(6.dp)
    val Bottom = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    val Single = RoundedCornerShape(20.dp)
    val Active = RoundedCornerShape(16.dp)

    fun forIndex(index: Int, total: Int): RoundedCornerShape = when {
        total <= 1 -> Single
        index == 0 -> Top
        index == total - 1 -> Bottom
        else -> Middle
    }
}
