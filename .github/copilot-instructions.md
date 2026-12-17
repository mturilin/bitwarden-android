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

## Code Review Scrutiny Checklist (For PR Reviewers)

When reviewing any PR (especially automated upstream syncs or conflict-resolution PRs), explicitly verify and flag any violation of:
1. **Security boundary**: Confirm fork-only changes do not weaken cryptography, vault storage, authentication, certificate pinning, or network security, and that `secrets/signing.sops.env` remains SOPS-encrypted (never plaintext).
2. **Fork flag defaults intact**: `FlagKey.IdentityAutofill` and `FlagKey.AutofillImprovements` still default to `true`, and `FlagKeyTest.kt` still asserts both.
3. **Package ID & self-autofill blocklist intact**: `fdroid` flavor still uses `applicationId = "com.mturilin.bitwarden"` and `AutofillParserImpl.kt` still blocks `androidapp://com.mturilin.bitwarden{,.beta,.dev}`.
4. **Autofill & TOTP regressions**: Check whether upstream edits to `ViewNodeExtensions.kt`, `HtmlInfoExtensions.kt`, `ViewStructureUtils.kt`, `AutofillParserImpl.kt`, or `FilledDataBuilderImpl.kt` accidentally dropped `id`/`placeholder`/`autocomplete`/`select` support, reintroduced the `"edit"`-drops-`"credit"` bug, broke `selectFocusedAutofillViewOrNull()`, or broke `AutofillView.Login.Totp` inline TOTP autofill.
5. **Clear recommendation**: End the review with an explicit summary of whether the PR is safe to merge as-is or requires human attention.
