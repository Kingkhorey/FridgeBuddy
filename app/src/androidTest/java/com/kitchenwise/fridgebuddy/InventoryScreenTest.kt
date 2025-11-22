package com.kitchenwise.fridgebuddy

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kitchenwise.fridgebuddy.ui.screen.inventory.InventoryScreen
import com.kitchenwise.fridgebuddy.ui.screen.inventory.InventoryViewModel
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Unit test that ensures the InventoryScreen composable
 * from the main source set is callable.
 */
class InventoryScreenUsageTest {

    @Test
    fun inventoryScreen_functionReference_isAvailable() {
        val screenRef: @Composable (
            onItemClick: (Long) -> Unit,
            onAddItemClick: () -> Unit,
            modifier: Modifier,
            viewModel: InventoryViewModel
        ) -> Unit = ::InventoryScreen

        assertNotNull(screenRef)
    }
}