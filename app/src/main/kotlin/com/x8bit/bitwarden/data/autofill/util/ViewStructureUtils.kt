package com.x8bit.bitwarden.data.autofill.util

/**
 * The set of raw autofill hints that should be ignored.
 */
val IGNORED_RAW_HINTS: List<String> = listOf(
    "search",
    "find",
    "recipient",
    "edit",
)

/**
 * Regex patterns for [IGNORED_RAW_HINTS] that avoid false positives where "edit" appears inside
 * another word such as "credit" (e.g., "credit_card_number").
 */
val IGNORED_RAW_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)search".toRegex(),
    "(?i)find".toRegex(),
    "(?i)recipient".toRegex(),
    "(?i)(?<![a-z])edit".toRegex(),
)

/**
 * The supported password autofill hints.
 */
val SUPPORTED_RAW_PASSWORD_HINTS: List<String> = listOf(
    "password",
    "pswd",
)

/**
 * The supported raw autofill hints.
 */
val SUPPORTED_RAW_USERNAME_HINTS: List<String> = listOf(
    "email",
    "phone",
    "username",
)

/**
 * Patterns matching non-payment cards (gift, loyalty, reward, member, health, insurance, library,
 * student, ID cards) so they are not misclassified as credit card fields.
 */
val IGNORED_CARD_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:gift|loyalty|reward|member|promo|coupon|health|insurance|library|student|national|" +
        "employee|access)[\\s_-]?card",
    "(?i)(?:^|[^a-z])id[\\s_-]?card",
).map { it.toRegex() }

/**
 * Matches common patterns for cardholder name hints.
 * - `\b(?i)`: Case-insensitive word boundary to ensure we match whole words.
 * - `(?:credit[\\s_-])?`: Optionally matches "credit" followed by a space, underscore, or hyphen.
 * - `(?:cc|card)[\\s_-](?:name|cardholder).*`: Matches "cc" or "card" followed by a space,
 * underscore, or hyphen, then "name" or "cardholder", and finally any characters. This covers
 * variations like "cc name", "card_cardholder", "credit-card-name something else".
 * - `|`: OR operator, allowing for an alternative pattern.
 * - `name[\\s_-]on[\\s_-]card`: Matches "name" followed by a space, underscore, or hyphen, then
 * "on", another space, underscore, or hyphen, and finally "card". This covers phrases like "name on
 * card" or "name_on_card".
 * - `\b`: Word boundary to ensure we match whole words.
 */
val SUPPORTED_RAW_CARDHOLDER_NAME_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?(?:full[\\s_-]?)?(?:holder|name)"
        .toRegex(),
    "(?i)(?:^|[^a-z])name[\\s_-]+on[\\s_-]+card(?:[^a-z]|$)".toRegex(),
    "(?i)(?:^|[^a-z])card[\\s_-]?owner(?:[^a-z]|$)".toRegex(),
)

/**
 * Matches common patterns for card number hints, including camelCase, abbreviated forms like
 * "CCNo"/"cardnum"/"pan", "Card #", exact "Credit Card"/"cc", and masked placeholders such as
 * "XXXX XXXX XXXX XXXX".
 */
val SUPPORTED_RAW_CARD_NUMBER_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?(?:num(?:ber)?|no|pan)(?:[^a-z]|$)"
        .toRegex(),
    "(?i)credit[\\s_-]?card[\\s_-]?(?:num(?:ber)?|no|pan)(?:[^a-z]|$)".toRegex(),
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?#".toRegex(),
    "(?i)^\\s*(?:credit[\\s_-]?card|cc)\\s*\\*?\\s*$".toRegex(),
    "(?i)(?:^|[^a-z0-9#])(?:[x*•#0-9]{4}[\\s-]){3}[x*•#0-9]{4}(?:[^a-z0-9#]|$)".toRegex(),
    "(?i)(?:^|[^a-z0-9#])[x*•#0-9]{4}[\\s-][x*•#0-9]{6}[\\s-][x*•#0-9]{5}(?:[^a-z0-9#]|$)"
        .toRegex(),
    "(?i)(?:^|[^a-z0-9#])#{15,16}(?:[^a-z0-9#]|$)".toRegex(),
)

/**
 * Matches common patterns for card expiration month hints.
 *
 * Examples:
 * - "credit card exp month"
 * - "cc_exp_month", "expMonth", "ccmonth", "exp_mo", "exp_mm", "MM"
 */
val SUPPORTED_RAW_CARD_EXP_MONTH_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?)?" +
        "(?:exp(?:ir(?:ation|y|es?))?)(?:[\\s_-]?date)?[\\s_-]?(?:month|mon|mo|mm)" +
        "(?![\\s_-]?(?:year|yr|yy))(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?(?:month|mon|mo|mm)" +
        "(?![\\s_-]?(?:year|yr|yy))(?:[^a-z]|$)",
    "(?i)^\\s*mm\\s*$",
).map { it.toRegex() }

/**
 * Matches common patterns for card expiration year hints.
 *
 * Similar to [SUPPORTED_RAW_CARD_EXP_MONTH_HINT_PATTERNS], but for "year" instead of "month".
 * @see SUPPORTED_RAW_CARD_EXP_MONTH_HINT_PATTERNS
 */
val SUPPORTED_RAW_CARD_EXP_YEAR_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?)?" +
        "(?:exp(?:ir(?:ation|y|es?))?)(?:[\\s_-]?date)?[\\s_-]?(?:year|yr|yy(?:yy)?)" +
        "(?![\\s_-]?(?:month|mon|mo|mm))(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?(?:year|yr|yy(?:yy)?)" +
        "(?![\\s_-]?(?:month|mon|mo|mm))(?:[^a-z]|$)",
    "(?i)^\\s*yy(?:yy)?\\s*$",
).map { it.toRegex() }

/**
 * Matches common patterns for card expiration date hints.
 *
 * Examples:
 * - "credit card exp date", "cc_exp_date_mm_yy", "card-exp-date month/year"
 * - "cc-exp", "Expiration", "MM/YY", "MM-YY", "MM/YYYY", "YY/MM"
 */
val SUPPORTED_RAW_CARD_EXP_DATE_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?)?" +
        "(?:exp(?:ir(?:ation|y|es?))?)[\\s_-]?date" +
        "(?![\\s_-]?(?:(?:month|mon|mo|mm)(?![\\s_-]?(?:year|yr|yy))|" +
        "(?:year|yr|yy(?:yy)?)(?![\\s_-]?(?:month|mon|mo|mm))))(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?exp(?:ir(?:ation|y|es?))?" +
        "(?![\\s_-]?(?:month|mon|mo|mm|year|yr|yy))(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:mm\\s*[-/]\\s*yy(?:yy)?|yy(?:yy)?\\s*[-/]\\s*mm)(?:[^a-z]|$)",
    "(?i)^\\s*(?:exp(?:ir(?:ation|y|es?))?|expfield)\\s*[:*]?\\s*$",
).map { it.toRegex() }

/**
 * Matches common patterns for card security code hints.
 *
 * Examples:
 * - "credit card cvc", "cc_verification_code", "card-code"
 * - "Security Code (CVV)", "cc-csc", "c-v-v", "security number", "card identification"
 */
val SUPPORTED_RAW_CARD_SECURITY_CODE_HINT_PATTERNS: List<Regex> = listOf(
    "(?i)(?:^|[^a-z])(?:(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?)?" +
        "(?:cvc|cvv|csc|cvn|cvd|ccv|c-v-v|c-v-c)2?(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?cid(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?)?" +
        "security[\\s_-]?(?:code|number|value)(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?" +
        "verification[\\s_-]?(?:code|number|value)(?:[^a-z]|$)",
    "(?i)(?:^|[^a-z])(?:credit[\\s_-]?)?(?:cc|card)[\\s_-]?(?:code|identification)(?:[^a-z]|$)",
).map { it.toRegex() }

/**
 * The supported card brand autofill hints.
 */
val SUPPORTED_RAW_CARD_BRAND_HINTS: List<String> = listOf(
    "cctype",
    "creditcardtype",
    "cardtype",
    "cardbrand",
    "creditcardbrand",
    "ccbrand",
)

/**
 * The supported email autofill hints. Kept separate from [SUPPORTED_RAW_USERNAME_HINTS] (which
 * also matches "email") so identity email detection can be checked independently of the username
 * heuristic — an email field is offered as both a [SUPPORTED_RAW_USERNAME_HINTS]-driven Login
 * candidate and an identity candidate, since the two partitions aren't mutually exclusive here.
 */
val SUPPORTED_RAW_EMAIL_HINTS: List<String> = listOf(
    "email",
)

/**
 * The supported full person name autofill hints.
 */
val SUPPORTED_RAW_PERSON_NAME_FULL_HINTS: List<String> = listOf(
    "fullname",
    "namefull",
    "yourname",
    "customername",
    "contactname",
    "billname",
    "shipname",
)

/**
 * Full person name hints matched *exactly* against a field's normalized hint so a bare "name"
 * field is recognized without colliding with "first_name", "last_name", "username", or "card_name".
 */
val SUPPORTED_EXACT_PERSON_NAME_FULL_HINTS: List<String> = listOf(
    "name",
)

/**
 * The supported person name prefix (e.g. "Mr.", "Dr.") autofill hints.
 */
val SUPPORTED_RAW_PERSON_NAME_PREFIX_HINTS: List<String> = listOf(
    "honorificprefix",
    "nameprefix",
)

/**
 * The supported given (first) name autofill hints.
 */
val SUPPORTED_RAW_PERSON_NAME_GIVEN_HINTS: List<String> = listOf(
    "firstname",
    "namefirst",
    "givenname",
)

/**
 * Given (first) name hints matched *exactly* so short forms like "fname" do not collide with
 * unrelated terms such as "filename".
 */
val SUPPORTED_EXACT_PERSON_NAME_GIVEN_HINTS: List<String> = listOf(
    "fname",
    "first",
    "firstn",
)

/**
 * The supported middle name autofill hints.
 */
val SUPPORTED_RAW_PERSON_NAME_MIDDLE_HINTS: List<String> = listOf(
    "middlename",
    "namemiddle",
    "additionalname",
    "middleinitial",
)

/**
 * Middle name hints matched *exactly*.
 */
val SUPPORTED_EXACT_PERSON_NAME_MIDDLE_HINTS: List<String> = listOf(
    "mname",
    "middle",
    "middlei",
    "middlen",
)

/**
 * The supported family (last) name autofill hints.
 */
val SUPPORTED_RAW_PERSON_NAME_FAMILY_HINTS: List<String> = listOf(
    "lastname",
    "namelast",
    "familyname",
    "surname",
    "secondname",
)

/**
 * Family (last) name hints matched *exactly* so "lname" does not collide with "fullname".
 */
val SUPPORTED_EXACT_PERSON_NAME_FAMILY_HINTS: List<String> = listOf(
    "lname",
    "last",
    "sname",
    "lastn",
)

/**
 * The supported full postal address autofill hints.
 */
val SUPPORTED_RAW_POSTAL_ADDRESS_FULL_HINTS: List<String> = listOf(
    "mailingaddress",
    "shippingaddress",
    "billingaddress",
    "fulladdress",
)

/**
 * The supported street address autofill hints.
 */
val SUPPORTED_RAW_ADDRESS_STREET_HINTS: List<String> = listOf(
    "streetaddress",
    "addressline",
    "addrline",
)

/**
 * Digit-preserving street-address hints (e.g., Chromium `ADDRESS_HOME_LINE1`).
 */
val SUPPORTED_RAW_ADDRESS_STREET_ALPHANUMERIC_HINTS: List<String> = listOf(
    "addresshomeline1",
)

/**
 * Street-address hints matched *exactly* against a field's normalized hint, rather than as a
 * substring. "address" alone is too generic for substring matching: browsers label every address
 * subfield with an "ADDRESS_HOME_CITY"/"ADDRESS_HOME_STATE"/... value, so a substring "address"
 * would mis-detect those as the street field. An exact match only catches a field literally
 * named/labelled "address" (e.g. a street line on a form with no `autocomplete` attribute).
 */
val SUPPORTED_EXACT_ADDRESS_STREET_HINTS: List<String> = listOf(
    "address",
    "address1",
    "addr",
    "addr1",
    "street",
    "street1",
)

/**
 * The supported extended/secondary address (e.g. apartment, suite, unit -- "address line 2")
 * autofill hints. Matched digit-preserving (see [toLowerCaseAndStripNonAlphanumeric]) so
 * "addressline2"/"address2" don't collide with the street-address terms below.
 */
val SUPPORTED_RAW_ADDRESS_EXTENDED_HINTS: List<String> = listOf(
    "addressext",
    "addressline2",
    "addresshomeline2",
    "addresslinetwo",
    "addrline2",
    "address2",
    "addr2",
    "street2",
    "apartment",
    "suite",
    "aptnum",
)

/**
 * Extended address hints matched *exactly* so short forms like "apt" or "unit" do not collide
 * with unrelated terms such as "captcha" or "community".
 */
val SUPPORTED_EXACT_ADDRESS_EXTENDED_HINTS: List<String> = listOf(
    "apt",
    "unit",
)

/**
 * The supported locality (city) autofill hints.
 */
val SUPPORTED_RAW_ADDRESS_LOCALITY_HINTS: List<String> = listOf(
    "locality",
    "city",
    "town",
    "suburb",
)

/**
 * Locality hints other than "city" (which is matched via [matchesSafeLocalityHint] to avoid
 * words like "opacity", "capacity", or "velocity").
 */
val SUPPORTED_RAW_ADDRESS_LOCALITY_NON_CITY_HINTS: List<String> = listOf(
    "locality",
    "town",
    "suburb",
)

/**
 * Digit-preserving locality hints (e.g. W3C `autocomplete="address-level2"`).
 */
val SUPPORTED_RAW_ADDRESS_LOCALITY_ALPHANUMERIC_HINTS: List<String> = listOf(
    "addresslevel2",
)

/**
 * The supported region (state/province) autofill hints.
 */
val SUPPORTED_RAW_ADDRESS_REGION_HINTS: List<String> = listOf(
    "addressregion",
    "province",
    "provence",
    "state",
)

/**
 * Region hints other than "state" (which is matched via [matchesSafeRegionHint] to avoid
 * "real_estate").
 */
val SUPPORTED_RAW_ADDRESS_REGION_NON_STATE_HINTS: List<String> = listOf(
    "addressregion",
    "province",
    "provence",
)

/**
 * Digit-preserving region hints (e.g. W3C `autocomplete="address-level1"`).
 */
val SUPPORTED_RAW_ADDRESS_REGION_ALPHANUMERIC_HINTS: List<String> = listOf(
    "addresslevel1",
)

/**
 * The supported country autofill hints.
 */
val SUPPORTED_RAW_ADDRESS_COUNTRY_HINTS: List<String> = listOf(
    "country",
)

/**
 * The supported postal code autofill hints.
 */
val SUPPORTED_RAW_POSTAL_CODE_HINTS: List<String> = listOf(
    "postalcode",
    "postcode",
    "zipcode",
    "zip",
)

/**
 * Postal code hints matched *exactly*.
 */
val SUPPORTED_EXACT_POSTAL_CODE_HINTS: List<String> = listOf(
    "postal",
    "zip2",
)

/**
 * The supported phone number autofill hints.
 */
val SUPPORTED_RAW_PHONE_HINTS: List<String> = listOf(
    "phone",
    "phonenumber",
    "telephone",
    "mobilephone",
    "mobile",
    "contactnumber",
)

/**
 * Phone number hints matched *exactly* so "tel" does not collide with unrelated terms.
 */
val SUPPORTED_EXACT_PHONE_HINTS: List<String> = listOf(
    "tel",
)

/**
 * The supported company autofill hints.
 */
val SUPPORTED_RAW_COMPANY_HINTS: List<String> = listOf(
    "company",
    "businessname",
    "organization",
    "organisation",
    "employer",
)

/**
 * Company hints matched *exactly* so "business" does not match "business_hours".
 */
val SUPPORTED_EXACT_COMPANY_HINTS: List<String> = listOf(
    "business",
)

/**
 * The supported social security number autofill hints. Narrower than most other identity hints
 * since there is no official Android or HTML signal for this field — false positives here expose
 * a more sensitive field than a false positive on, say, a company name.
 */
val SUPPORTED_RAW_SSN_HINTS: List<String> = listOf(
    "ssn",
    "socialsecuritynumber",
    "socialsecurity",
)

/**
 * The supported passport number autofill hints. See [SUPPORTED_RAW_SSN_HINTS] for why this list
 * is kept narrow.
 */
val SUPPORTED_RAW_PASSPORT_HINTS: List<String> = listOf(
    "passportnumber",
    "passport",
)

/**
 * The supported license number autofill hints. See [SUPPORTED_RAW_SSN_HINTS] for why this list
 * is kept narrow.
 */
val SUPPORTED_RAW_LICENSE_HINTS: List<String> = listOf(
    "licensenumber",
    "driverslicense",
    "driverlicense",
)
