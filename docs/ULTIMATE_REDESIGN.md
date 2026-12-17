# Noor Quran — Ultimate Redesign (Round 2)

Branch: `professional-redesign` only. `main` (bb1c6ae, v1.18) untouched,
production release and `version.json` untouched, no merge, no publish.
Builds run on the fork `sofainerobot/noor-quran-app` only.

## Why round 2

Round 1 (940f244) improved reliability, prayer calculation and tokens, but
visually still read as recolored cards. Round 2 replaces the visual system:
deep emerald arch heroes with an eight-point geometric pattern, champagne
accents, de-carded lists with hairline dividers, pill chips, arch medallion
quick actions, progress rings, and a full-width dock navigation with labels.
Each section has its own composition instead of identical rectangular cards.

## Screen inventory and before/after

- **Design system** (`NoorDesign.kt`): palette, arch/card/pill shapes,
  pattern, hero, eyebrow, screen header, section title, list row, divider,
  chip, progress ring, quick action, empty state. Theme: ivory light,
  near-black emerald dark, sepia preserved; larger shape scale.
- **Bottom navigation**: floating pill → full-width dock, labels always
  visible, active tab = emerald arch medallion + champagne dot, hairline top,
  navigation-bar insets, 56dp targets. Test tags preserved.
- **Home**: greeting header; arch prayer hero (location, Hijri/Gregorian,
  next prayer, 44sp countdown, five prayer cells, next highlighted in
  champagne); daily worship progress ring with real persisted data
  (prayers-done mask 50%, hifz goal 25%, reading streak 25%) and five
  tappable prayer toggles; quick-access arch medallions
  (Prayer/Adhkar/Study/Library); daily hadith de-carded to typography;
  pill search; surah/juz index de-carded to rows + dividers.
- **Quran reader**: arch surah banner (emerald hero, champagne bismillah);
  reading-progress hairline under the top bar; Noor chips for hifz/mode;
  verse cards in arch shape with softer borders; mushaf pages with a double
  arch frame; audio player as an arch-topped sheet. All hifz/tajweed/
  word-tap/tafsir/bookmark/audio logic preserved.
- **Adhkar**: guided-session hero (category, completed count, progress ring,
  reset), 2×2 category tiles with distinct icons and per-category progress,
  default category by time of day; dhikr item = arch surface, large Amiri
  text, 104dp circular counter dial with progress ring, favorite heart
  (persisted), reset, translation/virtue, completed state. 99 Names =
  3-column arch tiles, tap to expand meaning. Tasbih = Noor chips for
  presets/targets, existing bead ring kept. Ruqyah intro contrast fixed.
  Existing data only: morning/evening/after-prayer/sleep + tasbih/ruqyah/
  names/prophets. No invented religious content; no adhkar audio exists in
  data, so none is faked.
- **Prayer/Qibla/Hijri**: arch hero countdown (56sp), timeline dots on the
  schedule, Noor chips for calculation method and Asr madhab, 248dp compass
  with cardinal labels and calibration guidance, Hijri month hero and
  event rows with highlighted-month contrast. Sensor logic unchanged.
- **Library/Search/Bookmarks/Downloads**: screen header, segmented Noor
  tabs, pill search, persisted search history with clear, recent surahs,
  favorite adhkar section, bookmarks count header, offline storage hero
  ring with real downloaded counts. Jump-to-ayah contrast fixed.
- **Study**: Noor header, chip tabs (hifz/khatmah/kids/tajweed/quiz),
  hero contrast on goal/khatmah/kids cards, Noor chips for goals/durations.
- **Settings**: hero, grouped sections (language & appearance, reading &
  mushaf, font size, translation & tafsir, audio & recitation, about),
  Noor chips for language/theme/mushaf style/reading mode/script.
  Language and theme remain Settings-only; sticky «إغلاق» and
  close-button-only dismissal preserved.

## New real functionality (persisted in DataStore)

- Search history (max 12, deduped, clearable).
- Favorite adhkar (heart on dhikr item, listed in Library, removable).
- Recent surahs (max 10, recorded on open, shown in Library).
- Prayers-done mask for today (date-keyed, resets daily) driving the Home
  worship-progress ring.

## Preserved settled specs

Fusha Arabic UI, English LTR, notifications follow app language, splash 2s,
instant tab return + re-tap scroll-to-top, sheets close only via top
«إغلاق», language/theme in Settings only, prayer method/madhab, daily adhan
recompute, 5-minute notification return, 100+ reciters, 25 prophets, full
locations (Palestine present, Israel removed), normalized search, 9
muezzins, in-app GitHub self-update, offline audio user-chosen, Quranic
text never generated or modified, same package/signing/version (1.18/19)
so the test APK installs over production with data kept.

## Known unfinished / honest limits

- Workflow guard (publish only from main) still cannot be pushed: the
  available GitHub token lacks `workflow` scope. Exact YAML is in
  `docs/PROFESSIONAL_AUDIT.md`. Until applied, never dispatch this branch
  from the production repo; fork builds only.
- Screenshots in the delivery report are JVM renders (Robolectric native
  graphics) of the real Compose code, not physical-device screenshots;
  no emulator/KVM is available in this environment.
- Adhkar has no audio data and no waking/prophetic-dua categories in the
  existing catalog; mapped honestly to existing categories.
- Manual per-prayer minute adjustments, Media3/MediaSession, ViewModel
  split and dependency upgrades remain deferred (see audit doc).
