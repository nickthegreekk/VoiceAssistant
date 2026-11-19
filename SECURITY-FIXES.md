# Security fixes — 2026-11-19

This is the Android app's part of the cross-repository vulnerability audit run on 2026-11-19.
The **full record** — methodology, all three repositories, and the deliberately open items — is
[`../VoiceAssistant-Linux/docs/SECURITY-FIXES.md`](../VoiceAssistant-Linux/docs/SECURITY-FIXES.md).
A later agent working here should read this file first and follow that link for the two Linux
ports.

The audit found no committed credentials, no exported components beyond the safe ones
(`MainActivity` is a normal launcher/share target; `CelesteTileService` requires
`BIND_QUICK_SETTINGS_TILE`; `AssistantService` is `exported="false"`), no WebView/JS bridge, no
dynamic code loading, and no hardcoded secrets. The fixes below address the rest.

| Commit | Change |
| --- | --- |
| `3d402de` | **Keystore fallback excluded from backups.** When AndroidKeyStore cannot be initialized, `SettingsManager` falls back to `voice_assistant_secure_prefs_fallback`, which holds the same settings, chat history and provider credentials as the encrypted file — but `backup_rules.xml` and `data_extraction_rules.xml` excluded only `voice_assistant_secure_prefs.xml`. Both now exclude the fallback (cloud backup and device transfer), and `filesDir/persona_images` (private persona artwork) with it. |
| `c508bd1` | **User-installed CAs no longer trusted.** `<certificates src="user"/>` was removed from `res/xml/network_security_config.xml`. The trust-on-first-use client used for local/self-signed servers pins per host and never consults the platform trust store, so user-CA trust only widened every public HTTPS call made through the default client — where cloud providers send their API key in `Authorization`. A user-installed CA (MDM, malicious profile, social-engineered certificate) could read provider credentials. Cleartext stays permitted for LAN Ollama/ComfyUI/gateways; the manifest's redundant `android:usesCleartextTraffic` was dropped because the network security config governs it on API 24+ (`minSdk` 31). |
| `6607a8f` | **OpenRouter pricing fetch is user-initiated.** `AssistantService.start()` called `syncOpenRouterPricing()`, whose 24-hour guard was an in-memory timestamp — so every process launch made a request to `openrouter.ai` regardless of what the user had configured. The Settings screen's "sync prices" button calls the same function with `force = true` and is now the only caller. The Linux port already works this way. |

Verification: `./gradlew :app:processDebugResources :app:compileDebugKotlin` green.

Notes:

- The published release APK is signed by the maintainer's out-of-band keystore flow; the Gradle
  project has no `signingConfig`, so `assembleRelease` on its own produces an unsigned APK. The
  existing signed `app/release/app-release-1.0.10.apk` was not touched.
- `androidx.security:security-crypto:1.1.0-alpha06` is deprecated (no future fixes); migration
  is a dependency decision left open.
- Cleartext remains globally permitted because user-configured LAN servers can be arbitrary
  private addresses; a per-host policy would be stricter.
- The repository still carries its two pre-existing uncommitted changes
  (`gradle/libs.versions.toml` AGP 9.5.0 → 9.5.1 and `app/release/output-metadata.json`); they
  are not part of the security commits.
- The security rebuild carries **version 1.0.11 (versionCode 11)**; signing remains the
  maintainer's Android Studio keystore flow, with the key kept outside the repository.
