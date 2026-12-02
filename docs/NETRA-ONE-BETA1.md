# Netra One v0.8.0-beta.1: voice + Gemini + memory

Approved by the owner on WhatsApp 2 Dec 2026 (Q24 = 1) after the preview video and scope addendum.

- Brain: Gemini API free tier, model `gemini-3.5-flash-lite` (free tier, verified on aistudio.google.com/docs/pricing). The owner's key is entered in the Brain tab and stored AES-GCM encrypted with an Android Keystore key. It is not in the repo, the APK or CI.
- Order of answering: memory commands, on-device answers (battery, volume, brightness), Gemini for everything else.
- Masking: phone numbers, Aadhaar, PAN, email and long digit runs are replaced before text leaves the phone (PiiMasker, unit tested).
- Memory: "yaad rakho ...", "kya yaad hai", "sab bhool jao". Max 50 facts, encrypted on the phone.
- Persona: female voice and behaviour, CARE pattern, honest limits, no fake human feelings (NetraPrompt).
- Free-tier privacy: Google may use free-tier content to improve its products. The Privacy tab says so.
- Not in beta 1: calendar, YouTube, morning brief, calls (WhatsApp drafts only), ElevenLabs.
