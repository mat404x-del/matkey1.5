# MatKey — Android Keyboard Project

**Target:** Android 10+ (minSdk 29), Kotlin, Android InputMethodService.

## Included in this project
- Android IME service with working key input and editor action handling.
- Six language layouts: Persian, English, Arabic, Turkish, German, French.
- Language cycling from keyboard.
- Number row, symbol layout, emoji row, clipboard paste.
- Theme palette selection with eight presets.
- Key height setting, number-row toggle, suggestion toggle setting, sound/haptic toggles.
- Gallery image selection through ACTION_OPEN_DOCUMENT.
- Persistable URI permission attempted safely; previous selection is not overwritten on cancellation.
- Bounded image decode and exception handling in IME to avoid crashing on broken/revoked/unsupported URIs.
- Local-only preferences; no INTERNET permission and no typed-text transmission.
- GitHub Actions workflow for debug APK build and unit-test task.

## Build
Push the complete folder contents to the root of a GitHub repository. Ensure `.github/workflows/build-apk.yml` is included. Push to `main` or run the workflow manually. Download the `MatKey-debug-apk` artifact from the Actions run.

APK path: `app/build/outputs/apk/debug/app-debug.apk`

## Honest implementation status
This is a materially functional first full project drop, but it is **not yet equivalent to Gboard or Samsung Keyboard** and must not be represented as such. The following requested advanced systems are not implemented in this source yet:
- Real predictive language model, Persian/other-language autocorrect and next-word prediction (the settings toggle is only a preference at present).
- True swipe typing.
- Full theme editor with per-key customization, custom font packs, video backgrounds, live preview and import/export.
- Clipboard history/search/pinning/folders; current clipboard tool pastes the current system clipboard item.
- Full GIF/sticker browser, sticker creation/import, and online theme downloads.
- Voice typing and offline translation (deprioritized as requested).
- Complete accessibility and floating keyboard modes.
- Device-level regression tests across OEM keyboards and Android versions.

## Image stability design
The gallery uses Android's document picker rather than broad storage permissions. URI persistence is requested defensively. The keyboard decodes the selected image with a sampling factor and catches provider, permission, decoding, and malformed-image failures. This reduces crash risk but does not prove zero crashes; test on physical devices before release.

## Privacy
No network permission is declared. Typed content is not stored or sent by this app. The system clipboard is read only when the user taps the clipboard button.


## Emoji & personal stickers update
- Offline emoji catalog grouped into Persian categories, with local keyword search, recent history and long-press favorites. Emoji glyph rendering relies on Android's system emoji font.
- Personal image stickers can be imported from the Android document picker, stored locally (12 MB cap), listed and deleted.
- Sending uses Android IME rich-content API (`commitContent`) through a private content provider. The target app must support receiving image MIME types; otherwise MatKey displays a clear message.
- This is an expanded starter catalog, not a complete CLDR/Unicode annotation database. There is no built-in sticker marketplace, GIF search, online sticker search or automatic AI background removal in this build. Typed text is never sent online.
