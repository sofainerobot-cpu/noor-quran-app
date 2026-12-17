# Noor Quran — Professional Audit & Redesign Notes

Branch: `professional-redesign` (from `main` @ `bb1c6ae`, v1.18).
`main` is not modified by this work. Merge only on the owner's explicit approval.

## What the app already is

Single `:app` module, Kotlin + Jetpack Compose (Material 3), one
`AndroidViewModel`, Room cache, DataStore preferences, Retrofit/Moshi/OkHttp,
manual `MediaPlayer` recitation, AlarmClock-based adhan, in-app GitHub
self-update. ~68 Kotlin files / ~21.7k lines, 8.1 MB bundled location assets
(all countries/divisions/communes, searchable offline).

Already strong, preserved as-is: emerald/gold identity with light, sepia and
dark themes; Arabic (Fusha) RTL + English LTR; 100+ reciters with light audio
start; 25 prophets' stories; Asma Allah, adhkar, ruqyah, tajweed, hifz,
khatmah; prayer picker with normalized search; 9 muezzins; persistent prayer
notification (Hijri + city + remaining/elapsed, returns 5 min after dismissal);
update card with changelog and circular download progress; R8 + resource
shrinking in the shipped build; lazy lists; splash 2 s auto-open.

## Findings by severity

### High
1. **Room destructive migration** (`QuranDatabase.kt`): `exportSchema=false` +
   `fallbackToDestructiveMigration(dropAllTables=true)`. Any future schema bump
   silently deletes bookmarks, hifz progress and download markers.
2. **Cache poisoning** (`QuranRepository.kt`): any non-empty cached surah is
   accepted without a completeness check; the minimal-editions fallback is
   stored under the full cache key, so missing tafsir/secondary translation can
   be served forever as if complete. Word meanings are never retried after one
   failure on the cached path.
3. **Unbounded in-memory caches**: full surahs per edition combination and every
   opened country's places are kept forever (OOM risk on low-end phones);
   removing an offline surah does not evict memory.
4. **Audio lifecycle**: raw `MediaPlayer`, no audio focus / media session /
   foreground service for recitation; `togglePlayPause` can throw
   `IllegalStateException` in error state; `stop()` does not cancel the prepare
   timeout.
5. **Races / swallowed cancellation**: unstored jobs in the ViewModel; stale
   loads/searches can overwrite newer ones; repository catches bare `Exception`
   including `CancellationException`; blocking downloads use a fixed `.tmp` name
   and accept any non-empty file as complete.
6. **Update trust chain**: `apkUrl` from remote `version.json` is not
   host-allow-listed; a cached APK is reused with only a PK-magic check.
   Signing: the tracked `debug.keystore` is the permanent key since v1.6 —
   removing/rotating it would break install-over updates for every existing
   user, so it is kept deliberately (see Security).

### Medium
- God ViewModel (~1,100 lines) + manual DI; `MainActivity` root collects ~15
  flows and hosts the update dialog. Hard to unit-test.
- No navigation/saved-state library: process death loses reader place
  (last-read is persisted). Home stays composed while hidden (intentional for
  instant return; needs the pointer-consuming guard).
- Shake sensor registered for composition lifetime, not lifecycle (battery).
- Dependency skew: Kotlin/AGP/core-ktx are current but Compose BOM is
  2024.09.00 and OkHttp 4.10.0 (2022); `material-icons-extended` +
  `ui-tooling-preview` in `implementation`; Moshi codegen applied with zero
  `@JsonClass`; google-services/secrets plugins applied but unused; large
  commented-out dependency blocks.
- 7 separate OkHttp builders, 3 Retrofit/Moshi factories, HTTP logging at
  BASIC level in the shipped build.
- DataStore has no corruption catch; adhan settings dual-written to DataStore
  and SharedPreferences (drift risk); default-settings flash on startup.
- Prayer: fixed Muslim World League method only (API `method=3`, offline
  18°/17°), Asr shadow factor 1 only — no calculation-method or madhab choice;
  high-latitude handled only by clamping; times truncated, not rounded; no
  midnight/timezone refresh while the app stays open; IP-detected location is
  saved as if user-chosen and never re-detected.
- Perf hot spots: sequential per-ayah audio downloads; stream-cache tree walk
  after every prefetch; search normalisation recompiles regexes per call (4
  duplicated normalisers); Room `LIKE '%q%'` full scan, no indices.
- Home screen had no prayer dashboard: prayer times only fed the Ramadan card.
  Location, Hijri/Gregorian date, next prayer and countdown were not on Home.
- Accessibility: 44 `contentDescription = null` (mostly decorative, some
  meaningful), several sub-48dp icon buttons, 72 hardcoded colors outside the
  theme (mostly intentional hero/splash artwork).
- CI: release published on every `main` push, no tests/lint, `contents: write`
  for the whole job.

### Low
- Dead code (`GlobalCityGeocoder` never called), duplicated download/search
  blocks, hardcoded world-cities catalog overlapping the asset dataset,
  3 strings in `strings.xml` (UI text lives in `StringsHelper.kt` — fine for
  two languages, blocks per-app language tooling later), version duplicated in
  Gradle and `version.json`, namespace still `com.example`.

## What this branch changes

- **Home prayer dashboard**: location, Hijri + Gregorian date, next prayer with
  large live countdown, today's five prayers (next highlighted), tap opens the
  Prayer tab. Reuses existing prayer state; countdown collection is isolated so
  the rest of Home does not recompose every second.
- **Home/Settings cleanup**: language (Arabic/English) and appearance
  (System default / Light / Sepia / Dark) live in Settings only; the Home
  theme-cycle and language-toggle buttons were removed so Home stays focused.
  Preferences persist in DataStore and apply app-wide, including notification
  language.
- **Design tokens**: shared spacing/radius tokens; dashboard uses theme colors
  only (emerald/gold/beige, light + dark), 48dp touch targets, semantics labels.
- **Prayer calculation choice**: calculation method (MWL, ISNA, Egyptian,
  Makkah, Karachi, Diyanet, UOIF France, Singapore) and Asr madhab (standard /
  Hanafi) in Prayer settings, persisted, applied to both the API request
  (`method`/`school`) and the offline astronomical fallback (angles / shadow
  factor / Makkah Isha interval). High-latitude fallback now uses the
  angle-based portion-of-night rule instead of pure clamping.
- **Reliability fixes**: bounded surah cache with eviction on remove; cache
  completeness check; audio state guards + timeout cancellation; DataStore
  corruption fallback; shake sensor lifecycle-gated; update APK host
  allow-list; HTTP logging off in shipped build; dead code removed; Room schema
  export enabled for future migrations.
- **Tests**: unit tests for search normalisation, offline prayer calculation
  (methods, Hanafi Asr, high latitude), qibla bearing, next-prayer selection.
  CI on this branch is artifact-only (see below).

## Security & privacy

- Permissions: Internet, network state, coarse+fine location (GPS only on user
  action), notifications, vibrate, foreground service (adhan playback), exact
  alarm, full-screen intent (adhan), boot completed, install packages
  (self-update). All map to visible features; none removed because each backs
  an existing user-facing behaviour. No cleartext traffic opt-in; API URLs are
  HTTPS (one `http://` string is an upgrade rewrite for reciter URLs).
- No API keys/secrets in source. `.env.example` only.
- **Signing key tradeoff (deliberate)**: `debug.keystore` is tracked and is the
  permanent signing key since v1.6; every installed copy updates over the
  previous one because of it. Rotating/removing it now would break install-over
  for all users. It is a debug key with public credentials, so it must be
  treated as a continuity key, not a secret. Future migration path: ship a
  transitional release signed with this key that verifies the new key's
  certificate in the update checker, then switch `version.json` to APKs signed
  with a private release key kept in CI secrets — only with owner approval and
  a tested rollback, because a mistake strands existing users.
- Update checker now only accepts APK URLs on `github.com` /
  `objects.githubusercontent.com`.

## CI / release safety

The workflow publishes the `apk-latest` release on every build. Branch builds
must never overwrite it. The intended guard is:

```yaml
on:
  push:
    branches: [main, professional-redesign]
# ...
      - name: Publish APK to GitHub Release
        if: github.ref == 'refs/heads/main'
```

plus a `testDebugUnitTest` step before assembling. **This could not be pushed
from the current GitHub token** (OAuth app without `workflow` scope — GitHub
rejects workflow-file changes). Apply it via the GitHub web editor or a token
with `workflow` scope before dispatching any build of this branch from the
production repository. Until then, branch test builds are produced from a fork
so the production release and `version.json` stay untouched.

## Deliberately not done in this pass (and why)

- **No merge, no release, no version bump**: owner approval required;
  `version.json` unchanged so no user receives this as an update.
- **Manual per-prayer minute adjustments**: would need to thread through
  alarms, notifications and countdown consistently; doing it half-way would
  desync adhan from displayed times. Deferred as its own tested change.
- **Media3/MediaSession rewrite, ViewModel split, navigation library**:
  architecture-sized changes that need on-device regression testing; the audit
  records them as the next step, this pass keeps behaviour identical.
- **Dependency upgrades (Compose BOM/OkHttp)**: one tested bump at a time;
  cannot be verified on-device from here.
- **Widgets, onboarding**: new surfaces, not fixes; add only on owner request.
- Quranic text is never generated or modified; all verse text comes from the
  existing data sources.
