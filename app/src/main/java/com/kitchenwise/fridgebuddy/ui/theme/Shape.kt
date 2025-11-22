package com.kitchenwise.fridgebuddy.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Shape configuration used by Material components across the app.
val AppShapes = Shapes(
    // Small shapes used for chips and small controls.
    small = RoundedCornerShape(8.dp),
    // Medium shapes used for cards and lists.
    medium = RoundedCornerShape(16.dp),
    // Large shapes used for bottom sheets and full width surfaces.
    large = RoundedCornerShape(28.dp)
)