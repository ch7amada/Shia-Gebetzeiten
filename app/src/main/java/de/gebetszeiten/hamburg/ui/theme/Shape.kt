package de.gebetszeiten.hamburg.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val GebetszeitenShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val HeroShape = RoundedCornerShape(
    topStart = 36.dp,
    topEnd = 36.dp,
    bottomStart = 36.dp,
    bottomEnd = 12.dp
)

object SegmentedListShapes {
    val Top = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
    val Middle = RoundedCornerShape(8.dp)
    val Bottom = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    val Single = RoundedCornerShape(24.dp)
    val Active = RoundedCornerShape(20.dp)

    fun forIndex(index: Int, total: Int): RoundedCornerShape = when {
        total <= 1 -> Single
        index == 0 -> Top
        index == total - 1 -> Bottom
        else -> Middle
    }
}
