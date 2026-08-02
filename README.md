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

Replace `SampleData` with a real API behind a repository, with a ViewModel exposing
state through `StateFlow`, plus loading and error handling. Proper MVVM.

**`ui/` is off-limits** except where a screen swaps its data source for a state
object. Any pressure to reshape a composable means the Week 1 seam was wrong.

### Plan

| Step | Work |
|---|---|
| 8 | Retrofit, Moshi, OkHttp logging, lifecycle-viewmodel-compose |
| 9 | DTOs mirroring the real JSON |
| 10 | `PokeApi` — Retrofit interface with `suspend` functions |
| 11 | Mappers, DTO → domain, including id extraction from the url |
| 12 | `PokemonRepository` returning a typed `Result` |
| 13 | ViewModels + a sealed `UiState` (Loading / Success / Error) |
| 14 | Wire the screens — **the diff that matters** |
| 15 | Loading, error and empty states with retry |
| 16 | Pagination *(stretch)* |
| 17 | Hilt *(stretch)* |

### Endpoints

```
GET  https://pokeapi.co/api/v2/pokemon?limit=20&offset=0    → name + url only, no image
GET  https://pokeapi.co/api/v2/pokemon/{id}                 → types, stats, sprites
```

The list endpoint returns **no images**. The id is extracted from each item's url
and the artwork URL is built locally — 1 request instead of 21. That decision is
already baked into `Pokemon.imageUrl`.

### The measure of success

Not "the app fetches from the network." That is easy. The measure is that the
Step 14 diff touches **only how each screen receives data** — card layout, stat
bars, type pills and the detail header identical to Week 1, with the diffstat to
prove it.

---

## Testing

```bash
./gradlew testDebugUnitTest
```

13 JVM tests covering the model's computed properties, the sample data's shape, and
the colour contrast rule. Two of them exist because they caught real bugs:

- number formatting is pinned to `Locale.ROOT`, so `#001` does not render as `#٠٠١`
  on an Arabic device
- every type's label is asserted to clear 4.5:1 contrast
