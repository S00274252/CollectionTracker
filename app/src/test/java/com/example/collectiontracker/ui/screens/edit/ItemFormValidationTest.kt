package com.example.collectiontracker.ui.screens.edit

import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.data.local.ItemCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests the pure form functions: validate(), toValueOrNull(), toItem(), toFormState() */
class ItemFormValidationTest {

    private val validForm = ItemFormState(
        name = "Charizard",
        category = "Trading cards",
        value = "350",
        condition = ItemCondition.GOOD
    )

    @Test
    fun validate_emptyForm_reportsAllRequiredFields() {
        val errors = ItemFormState().validate()

        assertEquals("Name is required", errors.name)
        assertEquals("Category is required", errors.category)
        assertEquals("Value is required", errors.value)
        assertTrue(errors.hasErrors)
    }

    @Test
    fun validate_completeForm_hasNoErrors() {
        val errors = validForm.validate()

        assertNull(errors.name)
        assertNull(errors.category)
        assertNull(errors.value)
        assertFalse(errors.hasErrors)
    }

    @Test
    fun validate_textInValue_reportsNumberError() {
        val errors = validForm.copy(value = "abc").validate()
        assertEquals("Enter a number, e.g. 25.50", errors.value)
    }

    @Test
    fun validate_negativeValue_reportsNegativeError() {
        val errors = validForm.copy(value = "-5").validate()
        assertEquals("Value can't be negative", errors.value)
    }

    @Test
    fun toValueOrNull_acceptsDotAndCommaDecimals() {
        assertEquals(25.5, "25.50".toValueOrNull()!!, 0.0001)
        assertEquals(25.5, "25,50".toValueOrNull()!!, 0.0001)   // European style
        assertEquals(7.0, "  7  ".toValueOrNull()!!, 0.0001)    // spaces trimmed
        assertNull("".toValueOrNull())
        assertNull("abc".toValueOrNull())
    }

    @Test
    fun toFormState_wholeNumber_hasNoDecimalPart() {
        val whole = CollectionItem(name = "A", category = "B", value = 350.0, condition = ItemCondition.MINT)
        val decimal = whole.copy(value = 799.99)

        assertEquals("350", whole.toFormState().value)
        assertEquals("799.99", decimal.toFormState().value)
    }

    @Test
    fun toItem_trimsTextAndParsesValue() {
        val item = ItemFormState(
            name = "  Pikachu  ",
            category = " Trading cards ",
            value = "12,50",
            condition = ItemCondition.MINT,
            notes = "  promo  "
        ).toItem(id = 7, dateAdded = 1000L)

        assertNotNull(item)
        assertEquals(7L, item.id)
        assertEquals("Pikachu", item.name)
        assertEquals("Trading cards", item.category)
        assertEquals(12.5, item.value, 0.0001)
        assertEquals("promo", item.notes)
        assertEquals(1000L, item.dateAdded)
    }
}