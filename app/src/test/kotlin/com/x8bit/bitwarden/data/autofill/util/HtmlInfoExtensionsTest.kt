package com.x8bit.bitwarden.data.autofill.util

import android.view.ViewStructure.HtmlInfo
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HtmlInfoExtensionsTest {
    @Test
    fun `isInputField should return true when tag is 'input', 'select', or 'textarea'`() {
        listOf("input", "select", "textarea").forEach { tagValue ->
            val htmlInfo: HtmlInfo = mockk {
                every { tag } returns tagValue
            }

            assertTrue(htmlInfo.isInputField, "Expected isInputField=true for tag=$tagValue")
        }
    }

    @Test
    fun `isInputField should return false when tag is not a form input tag`() {
        val htmlInfo: HtmlInfo = mockk {
            every { tag } returns "not input"
        }

        val actual = htmlInfo.isInputField

        assertFalse(actual)
    }

    @Test
    fun `extractHtmlAttributeHints should include id, placeholder, and autocomplete attributes`() {
        val attributes = listOf(
            "id" to "credit_card_number",
            "placeholder" to "XXXX XXXX XXXX XXXX",
            "autocomplete" to "cc-number",
            "name" to "CCNo",
            "aria-label" to "Credit Card Number",
            "ua-autofill-hints" to "CREDIT_CARD_NUMBER",
            "width" to "100",
            "hidden" to "false",
            "aria-invalid" to "false",
            "class" to "form-control",
            "type" to "tel",
        )

        val actual = extractHtmlAttributeHints(attributes)

        assertEquals(
            listOf(
                "credit_card_number",
                "XXXX XXXX XXXX XXXX",
                "cc-number",
                "CCNo",
                "Credit Card Number",
                "CREDIT_CARD_NUMBER",
            ),
            actual,
        )
    }

    @Test
    fun `extractHtmlAttributeHints should ignore search and edit hints but keep credit hints`() {
        val attributes = listOf(
            "id" to "credit_card_number",
            "name" to "creditCardNumber",
            "placeholder" to "Credit Card Number",
            "id" to "search_input",
            "name" to "edit_text",
            "placeholder" to "Find item",
            "name" to "recipient_email",
            "name" to null,
        )

        val actual = extractHtmlAttributeHints(attributes)

        assertEquals(
            listOf(
                "credit_card_number",
                "creditCardNumber",
                "Credit Card Number",
            ),
            actual,
        )
    }

    @Test
    fun `isCardNumberField should match common card number ids, names, and placeholders`() {
        mockkStatic(HtmlInfo::hints)
        try {
            val matchingHints = listOf(
                "credit_card_number",
                "creditCardNumber",
                "addCreditCardNumber",
                "cardNumber",
                "card-number",
                "CCNo",
                "cc_num",
                "cardnum",
                "cc_pan",
                "card_pan",
                "Card #",
                "Credit Card",
                "cc",
                "XXXX XXXX XXXX XXXX",
                "0000 0000 0000 0000",
                "•••• •••• •••• ••••",
                "Enter your credit card number",
                "Card Number *",
            )
            matchingHints.forEach { hint ->
                val htmlInfo: HtmlInfo = mockk {
                    every { tag } returns "input"
                    every { hints() } returns listOf(hint)
                }
                assertTrue(htmlInfo.isCardNumberField(), "Expected card number match for: $hint")
            }

            val nonMatchingHints = listOf(
                "account_number",
                "phone_number",
                "credit_card_cvv",
                "credit_card_name",
                "gift_card_number",
                "loyalty_card_number",
                "123-456-7890",
            )
            nonMatchingHints.forEach { hint ->
                val htmlInfo: HtmlInfo = mockk {
                    every { tag } returns "input"
                    every { hints() } returns listOf(hint)
                }
                assertFalse(
                    htmlInfo.isCardNumberField(),
                    "Expected no card number match for: $hint",
                )
            }
        } finally {
            unmockkStatic(HtmlInfo::hints)
        }
    }

    @Test
    fun `select tag should be detected for card expiration and address region fields`() {
        mockkStatic(HtmlInfo::hints)
        try {
            val expMonthSelect: HtmlInfo = mockk {
                every { tag } returns "select"
                every { hints() } returns listOf("ccmonth")
            }
            val expYearSelect: HtmlInfo = mockk {
                every { tag } returns "select"
                every { hints() } returns listOf("ccyear")
            }
            val regionSelect: HtmlInfo = mockk {
                every { tag } returns "select"
                every { hints() } returns listOf("address-level1")
            }
            val localityInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("address-level2")
            }

            assertTrue(expMonthSelect.isCardExpirationMonthField())
            assertTrue(expYearSelect.isCardExpirationYearField())
            assertTrue(regionSelect.isAddressRegionField())
            assertTrue(localityInput.isAddressLocalityField())
        } finally {
            unmockkStatic(HtmlInfo::hints)
        }
    }

    @Test
    fun `identity exact hints should match short forms without colliding on substrings`() {
        mockkStatic(HtmlInfo::hints)
        try {
            val fnameInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("fname")
            }
            val filenameInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("filename")
            }
            val lnameInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("lname")
            }
            val aptInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("apt")
            }
            val captchaInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("captcha")
            }
            val telInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("tel")
            }
            val postalInput: HtmlInfo = mockk {
                every { tag } returns "input"
                every { hints() } returns listOf("postal")
            }

            assertTrue(fnameInput.isPersonNameGivenField())
            assertFalse(filenameInput.isPersonNameGivenField())
            assertTrue(lnameInput.isPersonNameFamilyField())
            assertTrue(aptInput.isAddressExtendedField())
            assertFalse(captchaInput.isAddressExtendedField())
            assertTrue(telInput.isPhoneField())
            assertTrue(postalInput.isPostalCodeField())
        } finally {
            unmockkStatic(HtmlInfo::hints)
        }
    }
}
