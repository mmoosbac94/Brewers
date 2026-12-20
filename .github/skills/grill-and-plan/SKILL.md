---
name: grill-and-plan

description: Grill a feature or refactor plan against the existing Brewers Android app, Spring Boot backend, architecture, and constraints, then persist the outcome in docs/plans. Use when the user wants to stress-test a plan before implementation, including an existing plan document under docs/plans.
---

# Grill A Brewers Plan With Docs

Work through the plan in five structured phases. Complete each phase before moving to the next.

If the user points to an existing plan under `docs/plans/`, read it first and use its current contents as the starting plan. Preserve its topic unless the user explicitly changes scope. Save the result back to `docs/plans/`, renaming it if necessary to match the filename pattern below.

## Phase 1: Constraint extraction

Before grilling, extract every explicit requirement and constraint from the ticket description or existing plan into a numbered list. Present the list and ask the user to confirm, add, or remove constraints before continuing.

Example:

```md
### Constraints found in your plan

1. Beer data must remain scoped to the authenticated user
2. Existing type-safe navigation must continue to work
3. Loading and error states must be visible to the user
4. Existing API clients must remain compatible

Missing anything? Should any of these be dropped or rephrased?
```

## Phase 2: Architecture grilling

Interview the user relentlessly about every important part of the plan until you reach a shared understanding. Walk down each branch of the design tree and resolve dependencies between decisions one by one. For each question, provide your recommended answer.

Ask questions one at a time, waiting for feedback on each question before continuing.

If a question can be answered by exploring the codebase, explore the codebase instead of asking.

As each constraint is addressed during grilling, update its status inline:

- `covered` - the plan handles it concretely
- `weakened` - the plan partially addresses it but leaves gaps
- `missing` - the plan does not address it
- `contradicted` - the plan conflicts with it

Focus the grilling on the code that already exists in the affected parts of this project:

- Read the relevant Kotlin files before proposing structural changes. Check the current source rather than assuming that a documented pattern or an integration already exists.
- Prefer the existing project organization and naming over inventing new abstractions. Check whether a change belongs in an existing screen, ViewModel, domain use case, controller, service, repository, or model.
- Cross-check plan assumptions against the current source. If the code contradicts the plan, surface it clearly.
- For Android changes, challenge Compose state ownership, actions and events, lifecycle, navigation, coroutine work, dependency injection, and error handling as relevant.
- For backend changes, challenge API contracts, validation, authentication and authorization, user-scoped data access, persistence, transactions, error responses, and configuration as relevant.
- For changes spanning the app and backend, verify both sides of the API contract, data mapping, authentication, failure handling, and compatibility. Do not assume the app already uses a backend API.
- Supabase provides authentication and the PostgreSQL database. For relevant plans, check the actual authentication flow, database access, user isolation, and configuration against the current implementation; do not assume the Android app already connects directly to Supabase or the backend.
- Consider existing tests and appropriate verification at the affected boundaries. Consult the relevant Android skills listed in `.github/skills/README.md` when applicable, while distinguishing their guidance from the current implementation.

Useful codebase landmarks for this repository:

- Android app code lives under `android/app/src/main/java/com/mmoosbac/brewersapp/`, organized by features including `beerCollection`, `calculation`, and `profile`.
- Android navigation is wired in `MainActivity.kt`; feature screens, states, actions, events, and ViewModels live in their respective feature packages.
- Backend Kotlin code lives under `backend/src/main/kotlin/com/mmoosbac/BrewersBackend/`, with controllers and models at the package root and service, repository, and security configuration in their respective packages.
- Backend configuration lives under `backend/src/main/resources/`; check the relevant profile before planning persistence or deployment changes.
- Android unit and instrumented tests live under `android/app/src/test/` and `android/app/src/androidTest/`; backend tests belong under `backend/src/test/`.
- The existing beer list uses in-memory examples; verify the current implementation before assuming persistence or an app-to-backend connection.

### During the session

Challenge fuzzy language immediately.

Examples:

- "You said beer data. Is this the Android `BeerItem` state or the backend `BeerDto` and persisted entity?"
- "You said login. Which part exists today, and how should the Android app obtain and send authentication?"
- "You said shared state. Which ViewModel owns it, and which navigation graph scopes that ViewModel?"

Discuss concrete scenarios.

Invent realistic scenarios that probe edge cases and force the user to be precise, such as:

- app launch with missing configuration or no existing data
- authentication expiry during an API request
- offline or poor-network behavior
- Android lifecycle recreation and navigation back-stack changes
- repeated taps or concurrent actions
- invalid input, missing records, or backend errors
- access to another user's beer data

Check the user's claims against the code and surface contradictions. Update constraint statuses immediately as questions are resolved.

## Phase 3: Coverage verdict

After grilling is complete, produce a constraint coverage summary:

```md
### Constraint coverage

| #   | Constraint                              | Status   | Notes                                  |
| --- | --------------------------------------- | -------- | -------------------------------------- |
| 1   | Keep beer data scoped to the user | covered  | Backend access remains owner-scoped       |
| 2   | Avoid duplicate state ownership   | weakened | ViewModel ownership is still unclear     |
| 3   | Preserve navigation behavior     | covered  | Existing type-safe routes are retained   |
| 4   | Handle offline failures          | missing  | No failure strategy was defined          |

**Verdict: not covered** - constraints 2 and 4 need resolution.
```

The verdict is binary:

- `covered` if all constraints are covered
- `not covered` if any constraint is weakened, missing, or contradicted

This verdict is part of the grilling outcome. It does not require its own
top-level section in the persisted plan unless the markdown template explicitly
includes one.

## Phase 4: Readiness verdict and next action

End the session with:

1. A readiness verdict: is this plan ready to execute, or does it need further refinement?
2. A concrete `Next action:` line such as `Refine the plan to remove duplicate ownership of beer list state.` or `Plan is ready, proceed to implementation.`
3. A `Next questions:` line with 2-3 short directional questions for follow-up.

These items belong in the conversational response unless the markdown template
explicitly provides a place for them. Do not add extra top-level sections such
as `Readiness`, `Next action`, or `Next questions` to the persisted plan unless
they appear in the template.

## Phase 5: Persist grilling result

Save the grilling result as a plan artifact in `docs/plans/`, creating the directory if needed.

### File naming

Use the format `YYYY-MM-DD-<ticket>-<slug>.md` when a ticket number can be derived from the current branch name.

If the current branch includes a ticket such as `feature/BRW-123`, extract `BRW-123`, normalize it to lowercase for the filename, and include it.

If no ticket number is present in the branch name, fall back to `YYYY-MM-DD-<slug>.md`.

When updating an existing plan file in `docs/plans/`, rename it to this pattern if it does not already match.

Examples:

- `2026-09-10-brw-123-beer-list-sync.md`
- `2026-09-10-auth-flow-cleanup.md`

### File content

The persisted plan must be self-contained: a different developer or agent must
be able to implement from the plan alone without needing the surrounding chat
context. Persist the final decisions, relevant constraints, affected
components, edge cases, risks, and verification guidance. Do not persist the
chronological grilling process, discarded branches, or agent-style reasoning.

When the plan is based on a GitHub issue, include the issue's exact title and
number near the plan header, preserving the title verbatim. Use a line such as
`GitHub-Issue: <exact issue title> (#<number>)`; link the title to the issue
when possible. Do not paraphrase or normalize the title.

The persisted artifact must use only the markdown section structure shown in
the template below. Do not add extra top-level sections beyond that template.

Fold grilling outcomes into the template sections only:

- put the user-visible behavior into `## Ziel` and `## Akzeptanzkriterien`
- put implementation decisions into `## Umsetzungsschritte`
- put open risks, assumptions, contradictions, readiness caveats, and any
  unresolved constraint gaps into `## Noch zu beachten` when relevant
- always append `### Finale Constraint-Liste mit Coverage-Status` at the end of the plan and list every final constraint together with its coverage status from the grilling

Write the persisted plan in clear natural German. Keep file paths, type names,
API names, and other code identifiers in their original form.

Write `## Umsetzungsschritte` so they are easy for humans to read and execute:

- Use clear, natural German, concrete headings, and short direct sentences instead of long prose.
- Start each numbered step with a short 1-2 sentence description of the goal of that step before the bullet points.
- Keep the main bullets short and scan-friendly. Mention only the files, types, or components that are truly needed to understand the step.
- Use the bullets to explain what changes, where it changes, and why that is the right place.
- Put the implementation detail directly under the relevant step and keep it focused on final decisions only: ownership, data flow, edge cases, dependencies, and constraints that matter for implementation.
- Make each step independently actionable, understandable on its own, and ordered for sequential execution from top to bottom with as little backtracking as possible.
- If a step becomes hard to scan, split it into two smaller steps instead of adding a dense paragraph.
- End each implementation step with a short `Manueller Test:` paragraph that stays focused on observable app behavior or, for backend-only steps, API behavior, and acts as a handoff point for developer review and optional manual testing before the next step.
- Include enough concrete detail that the agent can carry out the implementation step by step later without having to rediscover the core design decisions.
- Keep the steps specific and grounded in the existing codebase, but phrase them like guidance for teammates rather than internal notes.

Build `## Umsetzungsschritte` incrementally in the conversation, not only in the final file dump:

- Draft one implementation step at a time in a short human-readable form.
- After each drafted step, ask the user whether you should continue to the next step.
- Use the pause to collect feedback, corrections, or scope adjustments before drafting the following step.
- If the user explicitly asks you to continue straight through, you may proceed without pausing between every step.

Use a concise structure like:

```md
# Plan: <Name des Plans>

Datum: <YYYY-MM-DD>

## Ziel

Beschreibe in wenigen Sätzen, welches Problem für die Nutzer gelöst
wird und wie sich das Feature aus ihrer Sicht verhält. Grenze bei
Bedarf ab, was bewusst nicht Teil der Umsetzung ist.

## Akzeptanzkriterien

Formuliere kurze, überprüfbare Stichpunkte aus Nutzersicht.
Berücksichtige relevante Fehler- und Sonderfälle.

- <Erwartetes Verhalten>
- <Erwartetes Verhalten>
- <Erwartetes Verhalten im Fehler- oder Sonderfall>

## Umsetzungsschritte

Nutze die Erkenntnisse und Entscheidungen aus dem Grilling.
Ordne die Schritte so, dass sie technisch aufeinander aufbauen.

### 1. <Klarer, menschlicher Titel>

Beschreibe zuerst in 1-2 kurzen Sätzen, was in diesem Schritt erreicht werden
soll und warum dieser Schritt wichtig ist. Formuliere so, dass auch jemand ohne
den gesamten Grilling-Kontext direkt versteht, worum es geht.

- Beschreibe verständlich, was geändert wird.
- Benenne die betroffenen oder neu hinzukommenden Komponenten.
- Verweise nur bei Bedarf auf konkrete Code-Stellen oder Dokumentation.
- Erkläre wichtige Entscheidungen direkt im Zusammenhang mit der Änderung.

Details:

- Halte die Details kurz und nur so konkret wie für die spätere Implementierung nötig.
- Nenne relevante Zuständigkeiten, Datenflüsse, Randfälle oder Abhängigkeiten.
- Liste keine Roh-Analyse oder verworfenen Alternativen auf.
- Formuliere die Details so, dass dieser Schritt später isoliert umgesetzt und abgeschlossen werden kann.

Manueller Test: Beschreibe in 1-2 kurzen Sätzen, wie dieser Schritt durch einen
Anwender oder Tester sichtbar geprüft werden kann. Nutze konkrete App-Aktionen
oder bei Backend-Schritten API-Anfragen und erwartete Antworten statt
technischer Implementierungsdetails.

### 2. <Klarer, menschlicher Titel>

...

## Noch zu beachten

Nur aufnehmen, wenn es relevante offene Fragen, Annahmen oder
Risiken gibt. Beschreibe kurz ihre Auswirkungen und den vorgesehenen
Umgang damit. Stelle klar, was vor der Umsetzung geklärt werden muss.
Auch notwendige Hinweise zu Migration oder Rollout gehören hierher.
Die finale Constraint-Liste bleibt auch ohne weitere Hinweise bestehen.

### Finale Constraint-Liste mit Coverage-Status

- [covered|weakened|missing|contradicted] <Constraint 1>
- [covered|weakened|missing|contradicted] <Constraint 2>
```

### Cleanup

Inform the user which files were removed.

## Supporting guidance

Use the smallest correct interpretation of the user's plan.

Do not drift into abstract architecture debates if the codebase already implies the right answer.

Prefer answers that preserve these project qualities:

- minimal surface area change
- consistency with existing Kotlin naming and file placement
- compatibility with affected navigation, API contracts, authentication, and user-scoped data
- testability through existing dependencies and seams
- clear ownership of coroutine work, UI state, persistence, and side effects

When persisting a plan artifact:

- Do not add sections such as `Constraint Coverage`, `Readiness`, `Verifikation`, `Scope`, `Naechster Schritt`, `Links`, or similar unless the template explicitly includes them. The only required persisted coverage section is `### Finale Constraint-Liste mit Coverage-Status`.
- Do not include glossary or ADR sections or placeholders, or create or update glossary files or ADRs.

If the user asks for implementation after grilling, use the persisted plan as the source of truth and implement it in order. Complete one implementation step at a time, then stop and hand back to the developer for code review and optional manual testing based on that step's `Manueller Test:` guidance. Continue to the next step only after the developer explicitly asks you to proceed, unless they clearly requested uninterrupted execution upfront.
