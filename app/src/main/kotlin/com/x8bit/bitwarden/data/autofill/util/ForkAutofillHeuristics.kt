@file:Suppress("TooManyFunctions")

package com.x8bit.bitwarden.data.autofill.util

import android.app.assist.AssistStructure
import com.x8bit.bitwarden.data.autofill.model.AutofillHint
import com.x8bit.bitwarden.data.autofill.model.AutofillView

private const val MIN_EXPIRATION_YEAR: Int = 2025
private const val MIN_PAST_YEAR_EXCLUSION: Int = 2020
private const val MIN_FUTURE_YEAR_OPTION_COUNT: Int = 3
private const val MAX_PRECEDING_LABEL_LENGTH: Int = 60
private const val ADJACENT_PASSWORD_WINDOW: Int = 2
private val FOUR_DIGIT_YEAR_REGEX: Regex = "\\b(19\\d{2}|20\\d{2})\\b".toRegex()

/**
 * Patterns matching 2FA / OTP / MFA / SMS / email verification codes so they are not
 * misclassified as card security codes (CVC/CVV) or login usernames.
 */
internal val OTP_OR_2FA_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:otp|totp|2fa|two[\\s_-]?factor|mfa|authenticator|" +
        "one[\\s_-]?time)(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:sms|email)[\\s_-]?(?:verification[\\s_-]?)?code(?:[^a-z]|$)",
).map { it.toRegex() }

/**
 * Patterns matching SMS/email-delivered codes that should NOT be filled with an authenticator TOTP.
 */
private val NON_TOTP_CHANNEL_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:sms|email|text[\\s_-]?message|phone)[\\s_-]?".toRegex(),
)

/**
 * Patterns matching authenticator / TOTP verification code fields (e.g., Cloudflare's
 * "Verification code", W3C `one-time-code`, `totp`, `2fa`).
 */
private val TOTP_FIELD_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:totp|otp|2fa|two[\\s_-]?factor|mfa|authenticator|" +
        "one[\\s_-]?time[\\s_-]?code|one[\\s_-]?time[\\s_-]?pass(?:word|code)?)(?:[^a-z]|$)",
    "(?i)^\\s*(?:verification[\\s_-]?code|auth(?:entication)?[\\s_-]?code|" +
        "6[\\s_-]?digit[\\s_-]?code)\\s*[:*]?\\s*$",
).map { it.toRegex() }

/**
 * Patterns matching non-expiration date fields (birth dates, valid-from, issue/start dates)
 * so they are not misclassified as credit card expiration fields.
 */
internal val IGNORED_CARD_EXP_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:valid[\\s_-]?from|start[\\s_-]?date|issue(?:d)?[\\s_-]?date)",
    "(?i)(?:^|[^a-z])(?:dob|date[\\s_-]?of[\\s_-]?birth|" +
        "birth[\\s_-]?(?:date|month|year))(?:[^a-z]|$)",
).map { it.toRegex() }

/**
 * Regex matching "city" while excluding common non-city English words ending in "-city"
 * (e.g., opacity, capacity, velocity, electricity, publicity, ethnicity).
 */
private val SAFE_CITY_REGEX: Regex = "(?i)(?<!(?:pa|ri|li|di|ni|lo))city".toRegex()

/**
 * Regex matching "state" while excluding "realestate" (e.g., real_estate).
 */
private val SAFE_STATE_REGEX: Regex = "(?i)(?<!reale)state".toRegex()

/**
 * Selects the focused [AutofillView] for partition resolution.
 *
 * Dual-classified email/phone fields appear as both [AutofillView.Login.Username] and
 * [AutofillView.Identity.Email]/[AutofillView.Identity.PhoneFull] with the same `autofillId`.
 * When the user focuses such a field:
 * - If a [AutofillView.Login.Password] is adjacent (within [ADJACENT_PASSWORD_WINDOW] distinct
 *   fields), prefer [AutofillView.Login.Username] so login/registration flows work normally.
 * - Otherwise, if no [AutofillView.Login.Password] is present on the page OR strong identity
 *   fields (name/address/etc.) exist, prefer the [AutofillView.Identity] view so the user is
 *   offered their Identity emails/phones instead of passwords.
 */
internal fun List<AutofillView>.selectFocusedAutofillViewOrNull(): AutofillView? {
    val focusedViews = filter { it.data.isFocused }
    if (focusedViews.isNotEmpty()) {
        val focusedNonIdentity = focusedViews.firstOrNull { it !is AutofillView.Identity }
        val focusedIdentity = focusedViews.firstOrNull { it is AutofillView.Identity }
        if (focusedNonIdentity is AutofillView.Login.Username &&
            focusedIdentity != null &&
            focusedNonIdentity.data.autofillId == focusedIdentity.data.autofillId
        ) {
            val hasAdjacentPassword = hasAdjacentPasswordField(focusedNonIdentity.data.autofillId)
            val hasAnyPassword = any { it is AutofillView.Login.Password }
            val hasStrongIdentity = any {
                it is AutofillView.Identity &&
                    it !is AutofillView.Identity.Email &&
                    it !is AutofillView.Identity.PhoneFull
            }
            if (!hasAdjacentPassword && (!hasAnyPassword || hasStrongIdentity)) {
                return focusedIdentity
            }
        }
        return focusedNonIdentity ?: focusedIdentity
    }
    return firstOrNull { it !is AutofillView.Identity } ?: firstOrNull()
}

private fun List<AutofillView>.hasAdjacentPasswordField(targetId: Any): Boolean {
    val distinctIds = map { it.data.autofillId }.distinct()
    val targetIndex = distinctIds.indexOf(targetId)
    if (targetIndex == -1) return false
    val passwordIds = filterIsInstance<AutofillView.Login.Password>()
        .map { it.data.autofillId }
        .toSet()
    return distinctIds.indices.any { index ->
        kotlin.math.abs(index - targetIndex) <= ADJACENT_PASSWORD_WINDOW &&
            distinctIds[index] in passwordIds
    }
}

/**
 * Updates the tracked preceding sibling label as children are traversed.
 */
internal fun AssistStructure.ViewNode.updatePrecedingLabel(current: String?): String? {
    val tag = htmlInfo?.tag
    if (tag == "input" || tag == "select" || tag == "textarea") return null
    val labelText = text?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    return labelText ?: current
}

/**
 * Returns `true` if this string represents an OTP / 2FA / MFA / SMS / email verification code.
 */
internal fun String.isOtpOr2faHint(): Boolean = matchesAnyExpressions(OTP_OR_2FA_HINT_PATTERNS)

/**
 * Returns `true` if this string represents an authenticator-app TOTP field (excluding SMS/email
 * verification codes and payment card verification codes).
 */
internal fun String.isTotpCodeHint(): Boolean =
    !matchesAnyExpressions(NON_TOTP_CHANNEL_PATTERNS) &&
        !matchesAnyExpressions(IGNORED_CARD_HINT_PATTERNS) &&
        matchesAnyExpressions(TOTP_FIELD_HINT_PATTERNS)

/**
 * Returns `true` if this string represents a non-expiration date such as DOB or valid-from.
 */
internal fun String.isIgnoredCardExpHint(): Boolean =
    matchesAnyExpressions(IGNORED_CARD_EXP_HINT_PATTERNS)

/**
 * Returns `true` if this alpha-only string matches a locality (city) term without
 * false-positiving on words like "opacity", "capacity", or "velocity".
 */
internal fun String.matchesSafeLocalityHint(): Boolean =
    SAFE_CITY_REGEX.containsMatchIn(this) ||
        containsAnyTerms(SUPPORTED_RAW_ADDRESS_LOCALITY_NON_CITY_HINTS)

/**
 * Returns `true` if this alpha-only string matches a region (state/province) term without
 * false-positiving on words like "real_estate".
 */
internal fun String.matchesSafeRegionHint(): Boolean =
    SAFE_STATE_REGEX.containsMatchIn(this) ||
        containsAnyTerms(SUPPORTED_RAW_ADDRESS_REGION_NON_STATE_HINTS)

/**
 * Returns `true` if [autofillOptions] looks like a card expiration year dropdown (at least 3
 * future 4-digit years and no past years before [MIN_PAST_YEAR_EXCLUSION], excluding birth-year
 * selectors).
 */
internal fun isFutureExpirationYearOptions(autofillOptions: List<String>): Boolean {
    if (autofillOptions.size < MIN_FUTURE_YEAR_OPTION_COUNT) return false
    val years = autofillOptions.mapNotNull { option ->
        FOUR_DIGIT_YEAR_REGEX.find(option)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }
    if (years.size < MIN_FUTURE_YEAR_OPTION_COUNT) return false
    val minYear = years.minOrNull() ?: return false
    val futureCount = years.count { it >= MIN_EXPIRATION_YEAR }
    return minYear >= MIN_PAST_YEAR_EXCLUSION && futureCount >= MIN_FUTURE_YEAR_OPTION_COUNT
}

/**
 * Fallback classification using a short preceding sibling label (e.g., `<label>Card Number</label>`
 * immediately before an opaque `<input>`). Only invoked when the input itself has no direct hints.
 */
internal fun classifyFromPrecedingLabel(
    label: String?,
    isIdentityAutofillEnabled: Boolean,
): AutofillHint? {
    val trimmed = label
        ?.trim()
        ?.takeIf { it.isNotEmpty() && it.length <= MAX_PRECEDING_LABEL_LENGTH }
        ?: return null
    if (trimmed.containsIgnoredRawHints()) return null
    if (trimmed.isTotpCodeHint()) return AutofillHint.Login.TOTP
    if (trimmed.isOtpOr2faHint()) return null

    classifyCardFromLabel(trimmed)?.let { return it }
    if (!isIdentityAutofillEnabled) return null
    return classifyIdentityFromLabel(trimmed)
}

private fun classifyCardFromLabel(label: String): AutofillHint.Card? {
    if (label.matchesAnyExpressions(IGNORED_CARD_HINT_PATTERNS)) return null
    val isIgnoredExp = label.isIgnoredCardExpHint()
    return when {
        !isIgnoredExp && label.matchesAnyExpressions(SUPPORTED_RAW_CARD_EXP_MONTH_HINT_PATTERNS) ->
            AutofillHint.Card.EXPIRATION_MONTH

        !isIgnoredExp && label.matchesAnyExpressions(SUPPORTED_RAW_CARD_EXP_YEAR_HINT_PATTERNS) ->
            AutofillHint.Card.EXPIRATION_YEAR

        !isIgnoredExp && label.matchesAnyExpressions(SUPPORTED_RAW_CARD_EXP_DATE_HINT_PATTERNS) ->
            AutofillHint.Card.EXPIRATION_DATE

        label.matchesAnyExpressions(SUPPORTED_RAW_CARD_NUMBER_HINT_PATTERNS) ->
            AutofillHint.Card.NUMBER

        label.matchesAnyExpressions(SUPPORTED_RAW_CARD_SECURITY_CODE_HINT_PATTERNS) ->
            AutofillHint.Card.SECURITY_CODE

        label.matchesAnyExpressions(SUPPORTED_RAW_CARDHOLDER_NAME_HINT_PATTERNS) ->
            AutofillHint.Card.CARDHOLDER

        else -> null
    }
}

@Suppress("CyclomaticComplexMethod")
private fun classifyIdentityFromLabel(label: String): AutofillHint.Identity? {
    val alpha = label.toLowerCaseAndStripNonAlpha()
    val alnum = label.toLowerCaseAndStripNonAlphanumeric()
    return when {
        alpha.containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_GIVEN_HINTS) ||
            alnum in SUPPORTED_EXACT_PERSON_NAME_GIVEN_HINTS ->
            AutofillHint.Identity.PERSON_NAME_GIVEN

        alpha.containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_FAMILY_HINTS) ||
            alnum in SUPPORTED_EXACT_PERSON_NAME_FAMILY_HINTS ->
            AutofillHint.Identity.PERSON_NAME_FAMILY

        alpha.containsAnyTerms(SUPPORTED_RAW_PERSON_NAME_FULL_HINTS) ||
            alnum in SUPPORTED_EXACT_PERSON_NAME_FULL_HINTS ->
            AutofillHint.Identity.PERSON_NAME_FULL

        alnum.containsAnyTerms(SUPPORTED_RAW_ADDRESS_EXTENDED_HINTS) ||
            alnum in SUPPORTED_EXACT_ADDRESS_EXTENDED_HINTS ->
            AutofillHint.Identity.ADDRESS_EXTENDED

        alpha.containsAnyTerms(SUPPORTED_RAW_ADDRESS_STREET_HINTS) ||
            alnum.containsAnyTerms(SUPPORTED_RAW_ADDRESS_STREET_ALPHANUMERIC_HINTS) ||
            alnum in SUPPORTED_EXACT_ADDRESS_STREET_HINTS ->
            AutofillHint.Identity.ADDRESS_STREET

        alpha.matchesSafeLocalityHint() -> AutofillHint.Identity.ADDRESS_LOCALITY
        alpha.matchesSafeRegionHint() -> AutofillHint.Identity.ADDRESS_REGION
        alpha.containsAnyTerms(SUPPORTED_RAW_ADDRESS_COUNTRY_HINTS) ->
            AutofillHint.Identity.ADDRESS_COUNTRY

        alpha.containsAnyTerms(SUPPORTED_RAW_POSTAL_CODE_HINTS) ||
            alnum in SUPPORTED_EXACT_POSTAL_CODE_HINTS ->
            AutofillHint.Identity.POSTAL_CODE

        alpha.containsAnyTerms(SUPPORTED_RAW_COMPANY_HINTS) ||
            alnum in SUPPORTED_EXACT_COMPANY_HINTS ->
            AutofillHint.Identity.COMPANY

        else -> null
    }
}
