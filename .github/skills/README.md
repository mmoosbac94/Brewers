# Skills Reference

This document is the central index of reusable agent skills in this repository.

## Available Skills

| Skill | Scope | Purpose | Typical Triggers | Definition |
|---|---|---|---|---|
| `grill-and-plan` | Repository | Stress-test feature and refactor plans against the Android app and backend, then save the outcome | grill a plan, review a feature plan, plan a refactor, existing plan in docs/plans | [grill-and-plan/SKILL.md](grill-and-plan/SKILL.md) |
| `android-compose-ui` | Android | Compose UI patterns: recomposition, side effects, lists, previews, animations, accessibility, modifier APIs | composable, recomposition, Modifier, LazyColumn, preview, animation, design system | [android/android-compose-ui/SKILL.md](android/android-compose-ui/SKILL.md) |
| `android-data-layer` | Android | Data sources and repositories, DTO/entity mapping, Ktor client patterns, token handling, offline-first options | repository, data source, mapper, DTO, Room entity, Ktor client, network call | [android/android-data-layer/SKILL.md](android/android-data-layer/SKILL.md) |
| `android-error-handling` | Android | Typed result and error model with reusable helpers (`Result`, `DataError`, `EmptyResult`, mapping extensions) | error handling, Result wrapper, DataError, onSuccess, onFailure, validation error | [android/android-error-handling/SKILL.md](android/android-error-handling/SKILL.md) |
| `android-navigation` | Android | Type-safe Navigation Compose route patterns and feature graph wiring | nav graph, route, NavController, type-safe navigation, cross-feature navigation | [android/android-navigation/SKILL.md](android/android-navigation/SKILL.md) |
| `android-presentation-mvi` | Android | MVI presentation structure: State/Action/Event, ViewModel, Root/Screen split, UiText mapping | MVI, ViewModel, state, action, event, screen, SavedStateHandle | [android/android-presentation-mvi/SKILL.md](android/android-presentation-mvi/SKILL.md) |
| `android-testing` | Android | Test patterns for ViewModel/domain/data and Compose UI tests with Turbine/AssertK/JUnit5 | write a test, Turbine, fake repository, runTest, ComposeTestRule, JUnit5 | [android/android-testing/SKILL.md](android/android-testing/SKILL.md) |

## Usage Policy

1. Before implementing a task, check whether an existing skill matches the requested work.
2. Prefer reusing existing skills over creating duplicate workflows.
3. If no skill matches, add a new skill with a focused scope and clear trigger keywords.

## Add a New Skill

1. Create a new folder under `.github/skills/<scope>/<skill-name>/`.
2. Add a `SKILL.md` with `name` and `description` frontmatter.
3. Document the skill in this table (scope, purpose, triggers, link).