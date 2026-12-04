# AGENTS.md

## Overview

This document describes the agent and skill system used in this project. Skills are modular, reusable capabilities that can be invoked by agents or subagents to solve specific tasks. Each skill is documented in its own `SKILL.md` file.

---

## Available Skills

| Skill Name                | Description                                 | When to Use (Keywords)         |
|---------------------------|---------------------------------------------|-------------------------------|
| android-compose-ui        | Jetpack Compose UI components and helpers   | `UI`, `Compose`, `Material3`  |
| android-data-layer        | Data access, repositories, and sources      | `Data`, `Repository`, `Source`|
| android-error-handling    | Error handling strategies and utilities     | `Error`, `Exception`, `Retry` |
| android-navigation        | Type-safe navigation with Navigation Compose| `Navigation`, `Route`, `Screen`|
| android-presentation-mvi  | MVI pattern for ViewModels and state        | `MVI`, `ViewModel`, `State`   |
| android-testing           | Testing utilities and test setup            | `Test`, `Mock`, `Integration` |

> For details, see each skill’s [SKILL.md](agents/skills/).

---

## Usage Keywords

To ensure the correct skill is used for a given task, use the following keywords in your agent or subagent requests:

- **UI**: For anything related to user interface, Jetpack Compose, or Material3 components.
- **Navigation**: For screen transitions, navigation graphs, or route handling.
- **Data**: For repository, data source, or persistence logic.
- **Error**: For error handling, exception mapping, or retry logic.
- **MVI**: For state management, ViewModel logic, or intent handling.
- **Test**: For test setup, mocks, or integration testing.

**Example:**  
_When you need to implement a new screen with Compose and Material3, use the `UI` keyword to trigger the `android-compose-ui` skill._

---

## How to Add a New Skill

1. Create a new folder in `agents/skills/` with a descriptive name.
2. Add a `SKILL.md` file describing the skill’s purpose, usage, and keywords.
3. Implement the skill logic following the project’s architecture guidelines.
4. Update this AGENTS.md to include the new skill and its usage keywords.

---

## Best Practices

- **Single Responsibility:** Each skill should focus on a single concern.
- **Discoverability:** Use clear, descriptive keywords for each skill.
- **Documentation:** Keep `SKILL.md` up to date with usage examples and integration notes.
- **Type Safety:** Prefer type-safe APIs and avoid string-based logic where possible.
- **Testing:** Provide tests for each skill, especially for critical logic.

---

## Example: Invoking a Skill

```kotlin
// To use type-safe navigation, invoke the android-navigation skill:
navController.navigate(ScreenA(id = "123")) // Keyword: Navigation
```

---

## Skill Details

For detailed documentation, see the respective `SKILL.md` in each skill’s folder.

---

**Summary:**  
This AGENTS.md provides a central overview of all available skills, their intended use cases (via keywords), and best practices for extending and maintaining the agent/skill system. Always use the defined keywords to ensure the correct skill is invoked for your task.
