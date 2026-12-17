@file:Suppress("TooManyFunctions")

package com.x8bit.bitwarden.data.autofill.util

import android.util.Pair
import android.view.ViewStructure.HtmlInfo
import androidx.annotation.VisibleForTesting
import com.x8bit.bitwarden.data.autofill.model.FillAssistRules

private const val HTML_ATTR_ID = "id"
private const val HTML_ATTR_NAME = "name"
private const val HTML_ATTR_TYPE = "type"
private const val HTML_ATTR_ROLE = "role"

/**
 * Whether this [HtmlInfo] represents a password field.
 */
fun HtmlInfo?.isPasswordField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_PASSWORD_HINTS)

/**
 * Whether this [HtmlInfo] represents a username field.
 */
fun HtmlInfo?.isUsernameField(): Boolean = isInputField &&
    !hints().any { it.isOtpOr2faHint() } &&
    hints().containsAnyTerms(SUPPORTED_RAW_USERNAME_HINTS)

/**
 * Whether this [HtmlInfo] represents a TOTP / 2FA verification code field.
 */
fun HtmlInfo?.isTotpField(): Boolean = isInputField &&
    hints().any { it.isTotpCodeHint() }

/**
 * Whether this [HtmlInfo] represents a cardholder name field.
 */
fun HtmlInfo?.isCardholderNameField(): Boolean = isInputField &&
    !hints().containsIgnoredCardHints() &&
    hints().containsAnyPatterns(SUPPORTED_RAW_CARDHOLDER_NAME_HINT_PATTERNS)

/**
 * Whether this [HtmlInfo] represents a card number field.
 */
fun HtmlInfo?.isCardNumberField(): Boolean = isInputField &&
    !hints().containsIgnoredCardHints() &&
    hints().containsAnyPatterns(SUPPORTED_RAW_CARD_NUMBER_HINT_PATTERNS)

/**
 * Whether this [HtmlInfo] represents a card expiration month field.
 */
fun HtmlInfo?.isCardExpirationMonthField(): Boolean = isInputField &&
    !hints().containsIgnoredCardHints() &&
    !hints().any { it.isIgnoredCardExpHint() } &&
    hints().containsAnyPatterns(SUPPORTED_RAW_CARD_EXP_MONTH_HINT_PATTERNS)

/**
 * Whether this [HtmlInfo] represents a card expiration year field.
 */
fun HtmlInfo?.isCardExpirationYearField(): Boolean = isInputField &&
    !hints().containsIgnoredCardHints() &&
    !hints().any { it.isIgnoredCardExpHint() } &&
    hints().containsAnyPatterns(SUPPORTED_RAW_CARD_EXP_YEAR_HINT_PATTERNS)

/**
 * Whether this [HtmlInfo] represents a card expiration date field.
 */
fun HtmlInfo?.isCardExpirationDateField(): Boolean = isInputField &&
    !hints().containsIgnoredCardHints() &&
    !hints().any { it.isIgnoredCardExpHint() } &&
    hints().containsAnyPatterns(SUPPORTED_RAW_CARD_EXP_DATE_HINT_PATTERNS)

/**
 * Whether this [HtmlInfo] represents a card security code field.
 */
fun HtmlInfo?.isCardSecurityCodeField(): Boolean = isInputField &&
    !hints().containsIgnoredCardHints() &&
    !hints().any { it.isOtpOr2faHint() } &&
    hints().containsAnyPatterns(SUPPORTED_RAW_CARD_SECURITY_CODE_HINT_PATTERNS)

/**
 * Whether this [HtmlInfo] represents a card brand field.
 */
fun HtmlInfo?.isCardBrandField(): Boolean = isInputField &&
    !hints().containsIgnoredCardHints() &&
    hints().containsAnyTerms(SUPPORTED_RAW_CARD_BRAND_HINTS)

/**
 * Whether this [HtmlInfo] represents an email field.
 */
fun HtmlInfo?.isEmailField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_EMAIL_HINTS)

/**
 * Whether this [HtmlInfo] represents a full person name field.
 */
fun HtmlInfo?.isPersonNameFullField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_FULL_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_PERSON_NAME_FULL_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a person name prefix field.
 */
fun HtmlInfo?.isPersonNamePrefixField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_PREFIX_HINTS)

/**
 * Whether this [HtmlInfo] represents a given (first) name field.
 */
fun HtmlInfo?.isPersonNameGivenField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_GIVEN_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_PERSON_NAME_GIVEN_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a middle name field.
 */
fun HtmlInfo?.isPersonNameMiddleField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_MIDDLE_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_PERSON_NAME_MIDDLE_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a family (last) name field.
 */
fun HtmlInfo?.isPersonNameFamilyField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_FAMILY_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_PERSON_NAME_FAMILY_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a full postal address field.
 */
fun HtmlInfo?.isPostalAddressFullField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_POSTAL_ADDRESS_FULL_HINTS)

/**
 * Whether this [HtmlInfo] represents a street address field.
 */
fun HtmlInfo?.isAddressStreetField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_ADDRESS_STREET_HINTS) ||
            hints().containsAnyTermsPreservingDigits(
                SUPPORTED_RAW_ADDRESS_STREET_ALPHANUMERIC_HINTS,
            ) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_ADDRESS_STREET_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents an extended/secondary address (e.g. apartment, suite, unit)
 * field.
 */
fun HtmlInfo?.isAddressExtendedField(): Boolean = isInputField &&
    (
        hints().containsAnyTermsPreservingDigits(SUPPORTED_RAW_ADDRESS_EXTENDED_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_ADDRESS_EXTENDED_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a locality (city) field.
 */
fun HtmlInfo?.isAddressLocalityField(): Boolean = isInputField &&
    (
        hints().any { it.toLowerCaseAndStripNonAlpha().matchesSafeLocalityHint() } ||
            hints().containsAnyTermsPreservingDigits(
                SUPPORTED_RAW_ADDRESS_LOCALITY_ALPHANUMERIC_HINTS,
            )
    )

/**
 * Whether this [HtmlInfo] represents a region (state/province) field.
 */
fun HtmlInfo?.isAddressRegionField(): Boolean = isInputField &&
    (
        hints().any { it.toLowerCaseAndStripNonAlpha().matchesSafeRegionHint() } ||
            hints().containsAnyTermsPreservingDigits(
                SUPPORTED_RAW_ADDRESS_REGION_ALPHANUMERIC_HINTS,
            )
    )

/**
 * Whether this [HtmlInfo] represents a country field.
 */
fun HtmlInfo?.isAddressCountryField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_ADDRESS_COUNTRY_HINTS)

/**
 * Whether this [HtmlInfo] represents a postal code field.
 */
fun HtmlInfo?.isPostalCodeField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_POSTAL_CODE_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_POSTAL_CODE_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a phone number field.
 */
fun HtmlInfo?.isPhoneField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_PHONE_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_PHONE_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a company field.
 */
fun HtmlInfo?.isCompanyField(): Boolean = isInputField &&
    (
        hints().containsAnyTerms(SUPPORTED_RAW_COMPANY_HINTS) ||
            hints().equalsAnyTerms(SUPPORTED_EXACT_COMPANY_HINTS)
    )

/**
 * Whether this [HtmlInfo] represents a social security number field.
 */
fun HtmlInfo?.isSsnField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_SSN_HINTS)

/**
 * Whether this [HtmlInfo] represents a passport number field.
 */
fun HtmlInfo?.isPassportNumberField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_PASSPORT_HINTS)

/**
 * Whether this [HtmlInfo] represents a license number field.
 */
fun HtmlInfo?.isLicenseNumberField(): Boolean = isInputField &&
    hints().containsAnyTerms(SUPPORTED_RAW_LICENSE_HINTS)

/**
 * Attributes that can be used as hints to determine the type of data the associated node expects.
 *
 * @see IGNORED_RAW_HINTS
 * @see SUPPORTED_HTML_ATTRIBUTE_HINTS
 * @see SUPPORTED_EXACT_HTML_ATTRIBUTE_HINTS
 */
fun HtmlInfo?.hints(): List<String> = this
    ?.attributes
    ?.map { it.first to it.second }
    ?.let(::extractHtmlAttributeHints)
    .orEmpty()

/**
 * Extracts supported, non-ignored HTML attribute values from [attributes].
 */
@VisibleForTesting
internal fun extractHtmlAttributeHints(
    attributes: List<kotlin.Pair<String, String?>>,
): List<String> = attributes
    .filter { (key, value) ->
        value != null &&
            !value.containsIgnoredRawHints() &&
            key.isSupportedHtmlAttributeHint() &&
            // HTML `type="tel"` is commonly used on mobile solely to show a numeric keypad
            // (for card numbers, CVCs, ZIP codes, OTPs), not only for phone numbers.
            !(
                key.equals(HTML_ATTR_TYPE, ignoreCase = true) &&
                    value.equals("tel", ignoreCase = true)
            )
    }
    .mapNotNull { it.second }

/**
 * Whether this [HtmlInfo] represents an input, select, or textarea form field.
 */
val HtmlInfo?.isInputField: Boolean get() = this?.tag in SUPPORTED_INPUT_TAGS

/**
 * Whether this [HtmlInfo] matches the given [FillAssistRules.SelectorClause].
 *
 * This function is untestable as [HtmlInfo] contains [android.util.Pair] which requires
 * instrumentation testing.
 */
internal fun HtmlInfo.matchesSelectorClause(clause: FillAssistRules.SelectorClause): Boolean {
    // A clause with no usable constraint must not match every node with the same tag.
    if (clause.isUnconstrained) return false
    if (clause.tag != null && clause.tag != tag) return false
    val attrs = attributes ?: return clause.hasNoAttributeConstraints

    return matchesAttr(attrs, clause.id, HTML_ATTR_ID) &&
        matchesAttr(attrs, clause.name, HTML_ATTR_NAME) &&
        matchesAttr(attrs, clause.type, HTML_ATTR_TYPE) &&
        matchesAttr(attrs, clause.role, HTML_ATTR_ROLE)
}

/**
 * Whether this [FillAssistRules.SelectorClause] has no tag or attribute constraint, and would
 * therefore vacuously match every node if not explicitly rejected.
 */
private val FillAssistRules.SelectorClause.isUnconstrained: Boolean
    get() = tag == null && hasNoAttributeConstraints

/**
 * Whether this [FillAssistRules.SelectorClause] has no `id`/`name`/`type`/`role` constraint.
 */
private val FillAssistRules.SelectorClause.hasNoAttributeConstraints: Boolean
    get() = id == null && name == null && type == null && role == null

/**
 * Whether [value] is unconstrained, or [attrs] contains an attribute named [key] with [value].
 */
private fun matchesAttr(
    attrs: List<Pair<String, String>>,
    value: String?,
    key: String,
): Boolean = value == null || attrs.any { it.first == key && it.second == value }

/**
 * Checks if the list of strings contains any non-payment card hint (e.g. gift or loyalty card).
 */
private fun List<String>.containsIgnoredCardHints(): Boolean = this
    .containsAnyPatterns(IGNORED_CARD_HINT_PATTERNS)

/**
 * Checks if the list of strings contains any match for the specified patterns.
 */
private fun List<String>.containsAnyPatterns(patterns: List<Regex>): Boolean = this
    .any { string -> patterns.any { pattern -> pattern.containsMatchIn(string) } }

/**
 * Checks if the list of strings contains any of the specified terms.
 */
private fun List<String>.containsAnyTerms(terms: List<String>): Boolean =
    this.any { string ->
        string
            .toLowerCaseAndStripNonAlpha()
            .containsAnyTerms(terms)
    }

/**
 * Checks if the list of strings, normalized digit-preserving, contains any of the [terms].
 */
private fun List<String>.containsAnyTermsPreservingDigits(terms: List<String>): Boolean =
    this.any { string ->
        string
            .toLowerCaseAndStripNonAlphanumeric()
            .containsAnyTerms(terms)
    }

/**
 * Checks if any string in the list, once normalized digit-preserving, is exactly equal to one of
 * the [terms]. Used for terms too generic to match safely as a substring (e.g. "address" -- see
 * [SUPPORTED_EXACT_ADDRESS_STREET_HINTS]).
 */
private fun List<String>.equalsAnyTerms(terms: List<String>): Boolean =
    this.any { string -> string.toLowerCaseAndStripNonAlphanumeric() in terms }

/**
 * Whether this attribute key is a supported HTML autofill hint key.
 */
private fun String.isSupportedHtmlAttributeHint(): Boolean =
    this.containsAnyTerms(
        terms = SUPPORTED_HTML_ATTRIBUTE_HINTS,
        ignoreCase = true,
    ) ||
        SUPPORTED_EXACT_HTML_ATTRIBUTE_HINTS.any { this.equals(it, ignoreCase = true) }

/**
 * HTML tags that represent fillable form controls.
 */
private val SUPPORTED_INPUT_TAGS: Set<String> = setOf(
    "input",
    "select",
    "textarea",
)

/**
 * The supported attribute keys whose value can represent an autofill hint.
 *
 * Matched as substrings of the attribute name, so `autofill` and `hint` also admit the
 * browser-supplied `*-autofill-hints` attributes.
 */
private val SUPPORTED_HTML_ATTRIBUTE_HINTS: List<String> = listOf(
    "name",
    "label",
    "type",
    "hint",
    "autofill",
    "placeholder",
    "autocomplete",
)

/**
 * Attribute keys matched exactly (case-insensitive) so short keys like `id` do not match
 * unrelated attributes such as `width`, `hidden`, or `aria-invalid`.
 */
private val SUPPORTED_EXACT_HTML_ATTRIBUTE_HINTS: List<String> = listOf(
    "id",
)
