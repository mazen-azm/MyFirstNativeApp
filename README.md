# Pokédex — Native Android

A two-screen Pokédex in **Kotlin + Jetpack Compose**, built as a learning project
for the **AZM Squad** programme.

I work as a Senior Flutter developer. The goal here is not to learn a second way to
draw a list — it is to be able to open any mobile codebase, recognise its
architecture, and work in it. So the project is deliberately split by **layer**
rather than by feature: one week builds the UI against hardcoded data, the next
replaces that data with a real API **without changing the UI**.

If the second week can swap the data source without touching a composable, the
first week's architecture was right. If it can't, that is the finding.

---

## Screenshots

| List | Detail |
|---|---|
| <img src="docs/screenshots/list.png" width="260"> | <img src="docs/screenshots/detail-bulbasaur.png" width="260"> |

Every screen is tinted by the Pokémon's primary type.

---

## Tech stack

| | |
|---|---|
| Language | Kotlin 2.x |
| UI | Jetpack Compose · Material 3 |
| Navigation | `navigation-compose` 2.9.8 |
| Images | Coil 3.4.0 |
| Build | Gradle 9.2.1 (Kotlin DSL) · AGP 9.0.1 · version catalog |
| Min / Target SDK | 24 / 36 |
| Tests | JUnit4 on the JVM |

**Week 2 adds:** Retrofit, Moshi, `lifecycle-viewmodel-compose`.

---

## Running it

```bash
./gradlew installDebug
```

```bash
adb shell am start -n com.example.myfirstnativeapp/.MainActivity
```

Or open in Android Studio and press Run. Requires JDK 17.

```bash
./gradlew testDebugUnitTest
```

---

## Project structure

```
com.example.myfirstnativeapp/
├── MainActivity.kt              entry point — theme + navigation, nothing else
├── model/                       domain layer · zero Android or Compose imports
│   ├── Pokemon.kt
│   ├── PokemonType.kt
│   └── Stat.kt
├── data/
│   └── SampleData.kt            hardcoded · replaced by a repository in Week 2
├── ui/
│   ├── PokemonListScreen.kt
│   ├── PokemonDetailScreen.kt
│   ├── components/              PokemonCard · TypePill · StatBar
│   └── theme/                   Material theme + the 18 type colours
└── navigation/
    └── AppNavigation.kt         the only file that knows both screens exist
```

The layering rule: **`model/` has no Compose import, and the screens have no
`NavController`.** Both constraints exist so Week 2 can change what feeds the UI
without changing the UI.

---

## Branching model

```
main                          untouched template — the baseline every diff is read against
│
├── release/week1             Week 1 deliverable — UI layer
│   └── feature/step-N-…      one branch per step
│
└── release/week2             Week 2 deliverable — data layer
```

| Branch | Step |
|---|---|
| `feature/step-0-setup` | Version catalog, navigation-compose, Coil, BOM bump |
| `feature/step-1-domain-model` | `Pokemon`, `PokemonType`, `Stat` |
| `feature/step-2-sample-data` | `SampleData` |
| `feature/step-3-type-colors` | The 18 type colours |
| `feature/step-4-list-screen` | Grid, card, type pill |
| `feature/step-5-detail-screen` | Header, artwork, stat bars |
| `feature/step-6-navigation` | `NavHost` |

**Honest note on process:** steps 0–6 were built as one linear history on
`release/week1`; the `feature/*` branches above mark each step's commit after the
fact, so they are readable checkpoints rather than merged pull requests. From
**step 7 onward** each step is developed on its own branch and merged into
`release/week1` through a pull request.

One commit per step throughout, with the reasoning in the commit message rather
than just the change — `git log` is meant to read as a record of decisions.

---

# Week 1 — UI Layer

**Branch:** `release/week1`
**Data:** hardcoded, 5 Pokémon. No networking, no ViewModel, no repository.

### Goal

Learn Compose itself — composables, state, layout, navigation — with fully
synchronous data, so that nothing about async is in the way while the mental model
is forming.

### What was built

| Step | Delivered |
|---|---|
| 0 | Gradle version catalog, `navigation-compose` + Coil, Compose BOM bump |
| 1 | Domain model: `Pokemon`, `PokemonType`, `Stat` |
| 2 | `SampleData` — 5 Pokémon with real base stats |
| 3 | The 18 type colours, as extension properties in the UI layer |
| 4 | List screen: `LazyVerticalGrid`, `PokemonCard`, `TypePill` |
| 5 | Detail screen: type-coloured header, overhanging artwork, animated stat bars |
| 6 | `NavHost` — `list` and `detail/{pokemonId}` |
| 7 | Type filter and search *(in progress)* |

### Decisions worth defending

**The detail screen receives an `id`, not a `Pokemon`.**
In Flutter you hand the object to the next page and think nothing of it. Android
nav arguments are primitives, so the idiom is to pass the id and let the
destination resolve it. That constraint turns out to be the whole point: one line
in `AppNavigation.kt` knows where a Pokémon comes from, and in Week 2 that line
becomes a network call while `PokemonDetailScreen` stays byte-identical.

**Types are `primaryType` + a nullable `secondaryType`, not `List<PokemonType>`.**
A list permits an empty list, and a Pokémon with no type does not exist. Modelled
this way the compiler forbids it, so no screen needs an empty-list branch.

**Colours live in the UI layer, not on the enum.**
`PokemonType` carries a label and nothing else. `PokemonType.color` is an
extension property in `ui/theme`, so the model keeps zero Compose imports and stays
testable — and portable — without a UI.

**Units are kg and metres in the model.**
PokéAPI returns hectograms and decimetres. Converting is the mapper's job in Week 2.
An API's quirks must not reach the domain model.

**Coil was brought into Week 1, and the `INTERNET` permission with it.**
The original plan kept Week 1 dependency-free and deferred image loading. But the
artwork is a remote URL even when the surrounding data is hardcoded — so a local
placeholder would have forced `imageUrl: String` to change shape in Week 2, and
with it the card and the header. One dependency was cheaper than breaking the rule
the project exists to prove.

### Things that went wrong, and what fixed them

**A dependency conflict, diagnosed rather than guessed.** The build failed with
`kotlin-stdlib 2.4.0 … expected 2.2.0`. My first assumption — the Compose BOM bump —
was wrong, and reverting it did not help. One command settled it:

```bash
./gradlew app:dependencyInsight --configuration debugCompileClasspath --dependency kotlin-stdlib
```

Coil **3.5.0** was pulling stdlib 2.4.0, past what AGP 9.0.1's bundled Kotlin
compiler can read. Coil is pinned to 3.4.0 with the reason recorded in the commit.

**A guessed constant, caught by a test.** Label colour on a type chip started as
`luminance() > 0.5f`. A test failed on Steel (`#B7B7CE`, luminance 0.48) — pale
lavender with white text. The fix was not a better threshold but removing the
threshold: compute the WCAG contrast ratio against black and white and keep the
winner. The test now asserts the real requirement, ≥ 4.5:1 for all 18 types.

**A bug no test could catch.** Type pills are drawn in their own type's colour,
which is correct — until the detail header is *also* painted in the primary type's
colour, and that pill becomes invisible. Only running the screen showed it.
`TypePill` now accepts colour overrides, and the header passes translucent chips.

### Flutter → Android, the parts that actually differ

| | Flutter | Compose |
|---|---|---|
| Widget | class + `build()` | a `@Composable` function |
| Ordering | visible in the widget tree | hidden inside one `Modifier` chain — **the biggest trap** |
| Entry animation | `TweenAnimationBuilder` animates on first build | `animateFloatAsState` snaps; needs `LaunchedEffect` to start |
| List keys | `ValueKey` | `items(key = { it.id })` |
| `Expanded` | a widget | `Modifier.weight(1f)` |
| `Stack` | widget | `Box` (does not clip by default) |
| Entry point | `main()` | declared in `AndroidManifest.xml`, not in code |
| Device variants | `MediaQuery` in code | resource qualifiers (`values-ar/`, `-night/`) resolved by the system |

---

# Week 2 — Data Layer

**Branch:** `release/week2`
**Data:** [PokéAPI](https://pokeapi.co) — free, no auth.

### Goal

Replace `SampleData` with a real API behind a repository, with ViewModels exposing
state through `StateFlow`, plus loading and error handling — **without changing the
UI written in Week 1.**

### What was built

| Step | Delivered |
|---|---|
| 8 | Retrofit 3 · Moshi · OkHttp logging interceptor · lifecycle-viewmodel-compose |
| 9 | DTOs mirroring the wire format |
| 10 | `PokeApi` — Retrofit interface with `suspend` functions |
| 11 | Mappers: DTO → domain, id extraction, unit conversion |
| 12 | `PokemonRepository` returning `Result<T>` with a sealed `DataError` |
| 13 | ViewModels + a sealed `UiState` (Loading / Success / Error) |
| 14 | Route composables connecting state to the Week 1 screens |
| 15 | Loading, error and empty states with retry |

### The result

The Week 1 UI was not modified. Not "barely modified" — not modified:

```
$ git diff --stat <end-of-week-1> -- app/src/main/java/.../ui/ .../navigation/
 navigation/AppNavigation.kt | 30 ++++++++--------------
 1 file changed, 10 insertions(+), 20 deletions(-)
```

`PokemonListScreen`, `PokemonDetailScreen`, `PokemonCard`, `TypePill`, `StatBar` and
the type palette are byte-identical. `AppNavigation.kt` is the only existing file
touched, and it got *smaller*.

That was possible because of two Week 1 decisions. The screens took plain values and
emitted plain lambdas, so new `Route` composables could sit above them and collect a
`StateFlow` without the screens learning that a network exists. And the detail
destination already resolved an id rather than receiving an object — so
`SampleData.findById` became a ViewModel fetch on one line.

### Decisions worth defending

**A sealed `UiState`, not three fields.** `isLoading` / `data` / `error` as separate
values permits "loading and errored at once", which no screen can render. A sealed
interface makes it unrepresentable and forces every `when` to be exhaustive.
Riverpod's `AsyncValue` is the same idea.

**Errors are typed, not strings.** `DataError.Network`, `DataError.Http(code)`,
`DataError.Unexpected` — because they lead to different UI. No connection deserves a
retry button; a 404 does not. Nothing above the repository ever sees an exception.

**A page loads its details concurrently.** The list endpoint returns names and urls
only, so twenty detail requests follow. They run together inside `coroutineScope`,
not one after another, and cancel as a group if the caller goes away.

**Moshi with Kotlin reflection, not Gson.** Gson will leave a non-null Kotlin field
null and the crash surfaces far from the cause. Moshi's Kotlin adapter fails at
parse time, naming the field.

**Manual construction, no Hilt.** DI is worth adding when wiring by hand becomes
annoying. It has not yet.

### Endpoints

```
GET  https://pokeapi.co/api/v2/pokemon?limit=20&offset=0    → name + url only, no image
GET  https://pokeapi.co/api/v2/pokemon/{id}                 → types, stats, sprites
```

The list endpoint returns **no images**. The id is extracted from each item's url and
the artwork URL built locally — 1 request instead of 21. That decision was already
baked into `Pokemon.imageUrl` in Week 1.

Heights come back in decimetres and weights in hectograms. The mapper converts; the
domain model only ever speaks metres and kilograms.

---

## Testing

```bash
./gradlew testDebugUnitTest
```

29 JVM tests, no emulator and no server required.

| Suite | Covers |
|---|---|
| `PokemonTest` | Computed properties on the domain model |
| `SampleDataTest` | Shape of the Week 1 fixture |
| `TypeColorTest` | Contrast rule across all 18 types |
| `PokemonMapperTest` | id extraction, unit conversion, unknown types and stats |
| `PokemonListViewModelTest` | Loading → Success, typed failures, retry |

Several exist because they caught real bugs rather than to raise a number:

- number formatting is pinned to `Locale.ROOT`, so `#001` does not render as `#٠٠١`
  on an Arabic device
- every type's label is asserted to clear 4.5:1 contrast, after a guessed luminance
  threshold put white text on pale lavender
- `extractId` returns null rather than throwing, because it depends on the shape of
  someone else's url

The ViewModel tests run against a fake `PokeApi`. That they can run at all is the
repository boundary paying for itself.
