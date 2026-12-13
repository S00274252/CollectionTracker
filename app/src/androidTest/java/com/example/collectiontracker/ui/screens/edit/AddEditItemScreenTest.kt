package com.example.collectiontracker.ui.screens.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.collectiontracker.ui.theme.CollectionTrackerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** UI tests for the Add/Edit form */
class AddEditItemScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** The last form state the UI reported, so tests can check what typing/clicking did. */
    private var latestForm = ItemFormState()

    /** Every change goes into a remembered state, so typed text appears on screen */
    private fun showForm(
        isNewItem: Boolean = false,      // Save changes button
        errors: FormErrors = FormErrors(),
        hasUnsavedChanges: Boolean = false,
        onSaveClick: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            var form by remember { mutableStateOf(ItemFormState()) }
            CollectionTrackerTheme {
                AddEditItemContent(
                    isNewItem = isNewItem,
                    formState = form,
                    errors = errors,
                    isLoading = false,
                    isSaving = false,
                    hasUnsavedChanges = hasUnsavedChanges,
                    onFormChange = {
                        form = it
                        latestForm = it
                    },
                    onSaveClick = onSaveClick,
                    onCancel = {},
                    onTakePhotoClick = {}
                )
            }
        }
    }

    @Test
    fun errors_areShownUnderFields() {
        showForm(errors = ItemFormState().validate())

        composeTestRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Category is required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Value is required").assertExists()
    }

    @Test
    fun typingName_updatesForm() {
        showForm()

        composeTestRule.onNodeWithText("Name *").performTextInput("Pikachu")

        composeTestRule.runOnIdle { assertEquals("Pikachu", latestForm.name) }
    }

    @Test
    fun categoryChip_fillsCategory() {
        showForm()

        composeTestRule.onNodeWithText("Vinyl").performClick()

        composeTestRule.runOnIdle { assertEquals("Vinyl", latestForm.category) }
    }

    @Test
    fun saveButton_callsOnSave() {
        var saveClicked = false
        showForm(onSaveClick = { saveClicked = true })

        composeTestRule.onNodeWithText("Save changes").performScrollTo().performClick()

        assertTrue(saveClicked)
    }

    @Test
    fun cancelWithUnsavedChanges_showsDiscardDialog() {
        showForm(hasUnsavedChanges = true)

        composeTestRule.onNodeWithText("Cancel").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Discard changes?").assertIsDisplayed()
    }
}