# Netra One v0.8.0-beta.1: voice + Gemini + memory

Approved by the owner on WhatsApp 2 Dec 2026 (Q24 = 1) after the preview video and scope addendum.

- Brain: Gemini API free tier, model `gemini-3.5-flash-lite` (free tier, verified on aistudio.google.com/docs/pricing). The owner's key is entered in the Brain tab and stored AES-GCM encrypted with an Android Keystore key. It is not in the repo, the APK or CI.
- Order of answering: memory commands, on-device answers (battery, volume, brightness), Gemini for everything else.
- Masking: phone numbers, Aadhaar, PAN, email and long digit runs are replaced before text leaves the phone (PiiMasker, unit tested).
- Memory: "yaad rakho ...", "kya yaad hai", "sab bhool jao". Max 50 facts, encrypted on the phone.
- Persona: female voice and behaviour, CARE pattern, honest limits, no fake human feelings (NetraPrompt).
- Free-tier privacy: Google may use free-tier content to improve its products. The Privacy tab says so.
- Not in beta 1: calendar, YouTube, morning brief, calls (WhatsApp drafts only), ElevenLabs.

## TEST builds on this branch (not merged)

- 0.8.0-beta.2 (versionCode 19): local crash log shown in the Log tab; persistent online-voice choice in the Brain tab; voice status line on the home screen.
- 0.8.0-beta.3 (versionCode 20): mic fix. Stops at once with a visible red "Voice Unavailable" ring and a plain-language reason when the mic cannot start (mic permission off, or no recognizer), instead of sitting on "Mic band hai". Tapping the ring retries. On fatal offline recognizer errors it falls back to online voice when the owner already allowed it. The online-voice opt-in dialog is shown once by the app itself when the mic cannot start any other way; the owner's tap is still the opt-in. The Log tab records VOICE lines for every stop.
- 0.8.0-beta.4 (versionCode 21): "Copy diagnostics" button at the top of the Log tab. It copies a plain-text snapshot (app version, phone model and Android version, offline/online recognizer availability, opt-in state, ring state, last status, last heard, first crash lines, last 10 actions) so the owner can paste it in a message instead of sending a screenshot. Read-only; it never starts the mic and stores nothing.
