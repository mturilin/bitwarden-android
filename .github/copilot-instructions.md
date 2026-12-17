# Bitwarden Android Fork — Copilot Instructions

This repository is a minimal, auditable fork of `bitwarden/android` focused on improving Credit Card, Identity, and inline TOTP autofill on Android (including self-hosted Vaultwarden). **Never modify cryptography, vault storage, authentication, or networking logic.**

## Fork Invariants (Always Preserve When Syncing Upstream)

1. **Feature Flag Defaults (`core/.../FlagKey.kt` & `FlagKeyTest.kt`)**:
   - `FlagKey.IdentityAutofill.defaultValue` MUST remain `true`.
   - `FlagKey.AutofillImprovements.defaultValue` MUST remain `true`.
   - Keep `FlagKeyTest.kt` asserting those two flags default to `true` and all other flags default to `false`.
2. **Fork Package ID (`app/build.gradle.kts` & `AutofillParserImpl.kt`)**:
   - The `fdroid` product flavor MUST keep `applicationId = "com.mturilin.bitwarden"` (leaving `namespace = "com.x8bit.bitwarden"` untouched).
   - Keep `androidapp://com.mturilin.bitwarden`, `.beta`, and `.dev` in `BLOCK_LISTED_URIS` in `AutofillParserImpl.kt`.
3. **Autofill Heuristics & Inline TOTP**:
   - Preserve `ForkAutofillHeuristics.kt` and `ForkAutofillHeuristicsTest.kt`.
   - Preserve `HtmlInfoExtensions.kt` (`id`, `placeholder`, `autocomplete`, `select`/`textarea`, `type="tel"` exclusion, and `"credit"` not being dropped by `"edit"`).
   - Preserve `AutofillHint.Login.TOTP` / `AutofillView.Login.Totp` inline TOTP autofill and `selectFocusedAutofillViewOrNull()` (preferring Identity over Login for email/phone without an adjacent password).
4. **Fork Workflows & Signing**:
   - Preserve `.github/workflows/fork-release.yml`, `.github/workflows/upstream-sync.yml`, `.sops.yaml`, and `secrets/signing.sops.env`.

## Verification Commands

Before opening or updating a PR, verify:
```sh
./gradlew detekt
./gradlew :core:testDebugUnitTest --tests "com.bitwarden.core.data.manager.model.FlagKeyTest"
./gradlew :app:testFdroidDebugUnitTest --tests "com.x8bit.bitwarden.data.autofill.*"
```
