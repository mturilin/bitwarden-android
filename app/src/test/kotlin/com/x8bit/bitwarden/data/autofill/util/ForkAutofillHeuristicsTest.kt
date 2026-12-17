package com.x8bit.bitwarden.data.autofill.util

import android.view.View
import android.view.autofill.AutofillId
import com.x8bit.bitwarden.data.autofill.model.AutofillHint
import com.x8bit.bitwarden.data.autofill.model.AutofillView
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ForkAutofillHeuristicsTest {

    @Test
    fun `isOtpOr2faHint should match 2FA, OTP, SMS, and email verification codes`() {
        listOf(
            "otp_verification_code",
            "mfa_security_code",
            "sms_verification_code",
            "email_verification_code",
            "email_code",
            "Authenticator security code",
            "Enter 2FA code",
        ).forEach { hint ->
            assertTrue(hint.isOtpOr2faHint(), "Expected OTP/2FA match for: $hint")
        }

        listOf(
            "security_code",
            "card_verification_code",
            "cvv",
            "email",
        ).forEach { hint ->
            assertFalse(hint.isOtpOr2faHint(), "Expected no OTP/2FA match for: $hint")
        }
    }

    @Test
    fun `isIgnoredCardExpHint should match valid_from and birth dates`() {
        assertTrue("Valid from (MM/YY)".isIgnoredCardExpHint())
        assertTrue("start_date".isIgnoredCardExpHint())
        assertTrue("birth_month".isIgnoredCardExpHint())
        assertTrue("date_of_birth".isIgnoredCardExpHint())

        assertFalse("expiration_date".isIgnoredCardExpHint())
        assertFalse("MM/YY".isIgnoredCardExpHint())
    }

    @Test
    fun `matchesSafeLocalityHint and matchesSafeRegionHint should avoid substring traps`() {
        assertTrue("city".matchesSafeLocalityHint())
        assertTrue("addresshomecity".matchesSafeLocalityHint())
        assertTrue("town".matchesSafeLocalityHint())
        assertTrue("suburb".matchesSafeLocalityHint())
        assertFalse("opacity".matchesSafeLocalityHint())
        assertFalse("capacity".matchesSafeLocalityHint())
        assertFalse("velocity".matchesSafeLocalityHint())
        assertFalse("electricity".matchesSafeLocalityHint())

        assertTrue("state".matchesSafeRegionHint())
        assertTrue("addresshomestate".matchesSafeRegionHint())
        assertTrue("province".matchesSafeRegionHint())
        assertFalse("realestate".matchesSafeRegionHint())
    }

    @Test
    fun `isFutureExpirationYearOptions should detect expiration year selects and reject DOB`() {
        assertTrue(
            isFutureExpirationYearOptions(
                listOf("Year", "2026", "2027", "2028", "2029", "2030"),
            ),
        )
        assertFalse(
            isFutureExpirationYearOptions(
                listOf("Year", "1990", "1991", "1992", "1993", "1994"),
            ),
        )
        assertFalse(
            isFutureExpirationYearOptions(
                listOf("Year", "1980", "2026", "2027", "2028"),
            ),
        )
    }

    @Test
    fun `classifyFromPrecedingLabel should classify opaque inputs and respect anti-clues`() {
        assertEquals(
            AutofillHint.Card.NUMBER,
            classifyFromPrecedingLabel("Card Number", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Card.EXPIRATION_DATE,
            classifyFromPrecedingLabel("Expiration Date (MM/YY)", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Card.SECURITY_CODE,
            classifyFromPrecedingLabel("Security Code (CVV)", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Card.CARDHOLDER,
            classifyFromPrecedingLabel("Name on Card", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Identity.PERSON_NAME_GIVEN,
            classifyFromPrecedingLabel("First Name", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Identity.ADDRESS_STREET,
            classifyFromPrecedingLabel("Street Address", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Identity.POSTAL_CODE,
            classifyFromPrecedingLabel("Postal Code", isIdentityAutofillEnabled = true),
        )
        assertNull(
            classifyFromPrecedingLabel("Health Card Number", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Login.TOTP,
            classifyFromPrecedingLabel("Verification code", isIdentityAutofillEnabled = true),
        )
        assertEquals(
            AutofillHint.Login.TOTP,
            classifyFromPrecedingLabel("2FA Verification Code", isIdentityAutofillEnabled = true),
        )
        assertNull(
            classifyFromPrecedingLabel("SMS Verification Code", isIdentityAutofillEnabled = true),
        )
    }

    @Test
    fun `isTotpCodeHint matches authenticator TOTP hints and excludes SMS, email, and card CVV`() {
        listOf(
            "Verification code",
            "one-time-code",
            "totp",
            "otp_code",
            "2fa_code",
            "Authenticator code",
            "6-digit code",
        ).forEach { hint ->
            assertTrue(hint.isTotpCodeHint(), "Expected TOTP match for: $hint")
        }

        listOf(
            "sms_verification_code",
            "email_verification_code",
            "card_verification_code",
            "security_code",
            "cvv",
        ).forEach { hint ->
            assertFalse(hint.isTotpCodeHint(), "Expected no TOTP match for: $hint")
        }
    }

    @Test
    fun `selectFocusedAutofillViewOrNull prefers Identity for email when no adjacent password`() {
        val nameId: AutofillId = mockk()
        val emailId: AutofillId = mockk()
        val emailData = testViewData(id = emailId, isFocused = true)
        val identityEmail = AutofillView.Identity.Email(data = emailData)
        val views = listOf(
            AutofillView.Identity.PersonNameFull(data = testViewData(id = nameId)),
            AutofillView.Login.Username(data = emailData),
            identityEmail,
        )

        assertEquals(identityEmail, views.selectFocusedAutofillViewOrNull())
    }

    @Test
    fun `selectFocusedAutofillViewOrNull prefers Login for email adjacent to password`() {
        val emailId: AutofillId = mockk()
        val passwordId: AutofillId = mockk()
        val emailData = testViewData(id = emailId, isFocused = true)
        val loginUsername = AutofillView.Login.Username(data = emailData)
        val views = listOf(
            loginUsername,
            AutofillView.Identity.Email(data = emailData),
            AutofillView.Login.Password(data = testViewData(id = passwordId)),
        )

        assertEquals(loginUsername, views.selectFocusedAutofillViewOrNull())
    }

    @Test
    fun `selectFocusedAutofillViewOrNull prefers Identity for standalone email without password`() {
        val emailId: AutofillId = mockk()
        val emailData = testViewData(id = emailId, isFocused = true)
        val identityEmail = AutofillView.Identity.Email(data = emailData)
        val views = listOf(
            AutofillView.Login.Username(data = emailData),
            identityEmail,
        )

        assertEquals(identityEmail, views.selectFocusedAutofillViewOrNull())
    }

    private fun testViewData(
        id: AutofillId,
        isFocused: Boolean = false,
    ): AutofillView.Data = AutofillView.Data(
        autofillId = id,
        autofillOptions = emptyList(),
        autofillType = View.AUTOFILL_TYPE_TEXT,
        isFocused = isFocused,
        textValue = null,
        hasPasswordTerms = false,
        website = "https://example.com",
    )
}
