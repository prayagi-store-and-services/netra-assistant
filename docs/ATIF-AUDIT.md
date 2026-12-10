# ATIF audit log - netra-assistant

Newest first. Failures and NOT VERIFIED items first, per the owner's 9 Nov 2026 rule.

## 10 Dec 2026 (encryption PR)

- FIXED: the Gemini API key and the remembered facts are now stored AES-GCM encrypted with a key held in the Android Keystore (SecurePrefs.kt). Before this PR they were plain text in SharedPreferences, which the approved beta 1 scope did not allow. Values written by earlier builds are migrated on first read.
- VERIFIED (code read): the encryption key never leaves the Keystore; only the ciphertext and IV are written to SharedPreferences.
- NOT VERIFIED: no build of this has been run on a real phone, so the Keystore path (key generation, decrypt after restart) is untested on a device.

## 10 Dec 2026 (port PR: voice fix + diagnostics on main)

- NOT VERIFIED: physical-device voice test. No build has been run on a real phone; the owner's "Mic band hai" cause is still a hypothesis (no offline speech recognition on the realme 9 Pro 5G).
- NOT VERIFIED: live Gemini call. The Gemini path has never been exercised end to end, before or after this PR.
- FIXED in this PR (code, not yet device-tested): `gemini-1.5-flash` was shut down by Google on 29 Sep 2025 (ai.google.dev/gemini-api/docs/changelog), so every Gemini request failed. Model is now `gemini-3.5-flash-lite`, listed as free tier on aistudio.google.com/docs/pricing (checked 10 Dec 2026).
- FIXED in this PR: the manifest had no INTERNET permission, so the Gemini call could never succeed. INTERNET is now declared and used only for that call.
- CORRECTED (were false on main before this PR): the Brain screen said the Gemini key is "encrypted (SharedPreferences)" - SharedPreferences is plain storage, the text now says so. The Privacy and Permissions screens said the app has no internet permission and sends nothing - they now describe the Gemini text path and the INTERNET permission.
- VERIFIED: masking still runs before any text leaves the phone (PiiMasker: email, Aadhaar, PAN, phone, long digits).
- Method: read of the main branch, Google changelog and pricing page for the model facts, manifest and string read. No physical-device testing.

## 9 Nov 2026 (baseline audit)

- NOT VERIFIED: offline voice recognition coverage across devices; 1 Apr 2027 public target (target, not achievement).
- VERIFIED: answers from live device readings; Unavailable for unreportable data; haan/nahi confirm-before-act; mic-only permission.
- Method: README/WHATS_NEW/strings read on current main; grep sweep for stats, superlatives and guarantee wording; GitHub Releases API for version facts. No physical-device testing was performed for any item above.
