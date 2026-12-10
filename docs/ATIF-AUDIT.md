# ATIF audit log - netra-assistant

Newest first. Failures and NOT VERIFIED items first, per the owner's 9 Nov 2026 rule.

## 10 Dec 2026 (weekly audit)

- NOT VERIFIED: physical-device voice test. No one has run the app on a real phone. The cause of the owner's "Mic band hai" report is still a hypothesis (no offline speech recognition on the realme 9 Pro 5G) and is unconfirmed; the 0.8.0-beta.3 TEST APK has not been reported on.
- NOT VERIFIED: live Gemini call. `GeminiClient` has never been run against the live API, so the request/response shape is untested end to end.
- NOT VERIFIED: dates. 1 Apr 2027 public release and the owner's "full package ~23 Dec 2026" are targets, not achievements. No beta 2 work has started.
- VERIFIED (repo, 10 Dec): version 0.8.0-beta.4, versionCode 21, branch `feat/netra-one-beta1-voice-gemini-memory`, draft PR #42, not merged. CI build-and-test and ui-standard green on the previous commit cec8927 (runs 47327477303, 47327477269).
- VERIFIED: no API key in the repo or APK (grep for the Google key pattern returns nothing). The Gemini key is stored AES-GCM with an Android Keystore key (SecureStore.kt).
- VERIFIED: text is masked before it leaves the phone (PiiMasker: Aadhaar, PAN, phone, long digit runs, email; covered by AiTest.kt).
- VERIFIED: manifest permissions are INTERNET, RECORD_AUDIO, FOREGROUND_SERVICE, FOREGROUND_SERVICE_MICROPHONE, POST_NOTIFICATIONS, SET_ALARM. No contacts, location, storage or accessibility.
- CORRECTED: docs/ATIF.md Part 16 said "the only permission is the microphone". That was true before beta 1; marked OLD there with a dated note in this same PR.
- Method: read of the branch, grep sweep for key patterns, manifest and regex read, CI run status from the GitHub API. No physical-device testing was performed for any item above.

## 9 Nov 2026 (baseline audit)

- NOT VERIFIED: offline voice recognition coverage across devices; 1 Apr 2027 public target (target, not achievement).
- VERIFIED: answers from live device readings; Unavailable for unreportable data; haan/nahi confirm-before-act; mic-only permission.
- Method: README/WHATS_NEW/strings read on current main; grep sweep for stats, superlatives and guarantee wording; GitHub Releases API for version facts. No physical-device testing was performed for any item above.
