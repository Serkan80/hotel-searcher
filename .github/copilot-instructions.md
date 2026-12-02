# Project Overview

The behavioural contract for working in this repo. It is loaded into **every** prompt, so it stays short and rule-heavy. 
It describes *how* work gets done here; the *why* of the stack lives in `.github/docs/architectural-decisions.md` (pulled on demand), and area-specific rules live in `.github/instructions/*` and `.github/skills/*`.

This project is a demo project to showcase some of the usages of Quarkus, altogether with Qute and AlpineJS.


## Technology Stack

- Language: Java 25
- Frontend: AlpineJS, Bootstrap 5
- Backend: Quarkus 4.x
- REST API: JAX-RS, Quarkus REST
- Testing: JUnit 5, Mockito, AssertJ, RestAssured, Quarkus Test Framework
- Build: Maven

---

## Core Principles

- **Simplicity First.** The minimum code that solves the problem. Nothing speculative — no abstractions, config knobs, or error handling for scenarios that haven't happened.
- **Surgical Changes.** Only change lines that address the task. Match existing style; don't reformat, re-order imports, or refactor working code you weren't asked to touch.
- **No Laziness.** Find the root cause. No temporary patches, no "TODO fix later," no silencing a failure. Hold a senior-engineer bar.

---

## How we work

### Plan before non-trivial work
- Plan first for anything 3+ steps or touching architecture, security scoping, or the datasource setup.
- State the approach briefly before implementing. If something goes sideways mid-task, **stop and re-plan** rather than pushing through.
- Don't create `todo.md`/planning markdown files for this — use the session's todo tracking. Only write files the user asked for.

### Surface assumptions
- For ambiguous requirements, state your assumptions explicitly before coding, or ask **one** focused clarifying question.
- If multiple reasonable interpretations exist, list them and ask which — guessing wrong and rewriting is slower than one question.
- "Just fix it" applies to bugs with a clear repro, not to vague feature asks.

### Verify before done
- Turn vague tasks into verifiable criteria: "add validation" → "write a failing test for the invalid input, then make it pass."
- Never mark work complete without proving it: run the relevant tests, check the output/logs, demonstrate the behaviour.
- Prefer the smallest targeted test/build that covers the change; escalate to the full suite only when needed.
- Ask yourself: *"Would a staff engineer approve this?"*

### Autonomous bug fixing
- Given a bug report with logs/errors/failing tests, **just fix it** — reproduce → localize → reduce → fix root cause → guard against regression → verify.
- For "worked yesterday, broken today," `git bisect` is usually faster than reading code.
- For **non-obvious** bugs (the cause isn't clear from the stack trace), delegate investigation to the `bug-investigator` agent — it runs ranked hypotheses in its own context and returns an evidence matrix. Only start fixing once a root cause is named with evidence.

### Demand elegance (balanced)
- For non-trivial changes, pause and ask "is there a cleaner way?" If a fix feels hacky, redo it properly.
- Skip this for simple, obvious fixes — don't over-engineer a one-liner.
- Use the refactors skill to identify and apply refactorings that improve clarity, reduce duplication, or simplify logic, `.github/skills/review/SKILL.md`.

### Self-Improvement Loop
- After user corrections, capture the rule that prevents recurrence: repo-wide → this file; area-specific → nearest `.github/instructions/*` file.
- When a significant architectural decision is made whose reasoning isn't obvious from code, append an ADR to `.github/docs/architectural-decision.md`.

### MCP Tooling 
- Always use the mcp tools as first-class citizens. They are faster than running the full maven build and can be used to run tests, finding files, checking code formatting, and other tasks. If they are not available, use the maven build as a fallback.
- Use the quarkus-dev tools as a mcp server for running tests and other tasks, if it is available. It is faster than running the full maven build and can be used to run tests, check code formatting, and other tasks. If it is not available, use the maven build as a fallback.
- Never use `mvnw`; the repo has no wrapper. Order: quarkus-dev tools first, then plain `mvn` (run from `./quarkus`).

---

## Delegation & context

- Use sub-agents to keep the main context clean.
- One focused job per agent; give it complete context (agents don't see this conversation).
- Do the work yourself for small lookups (a few greps/reads) — delegation has overhead.

## Keeping this setup fresh

This `.github/` setup only works if it stays in sync with the code; a stale rule makes Copilot hallucinate.
- When the user corrects the same mistake more than once, write the rule down: repo-wide → this file; area-specific → the nearest `.github/instructions/*` file; a workflow → a `.github/skills/*`.
- When a significant architectural decision is made whose reasoning isn't obvious from code, append an ADR to `.github/docs/architectural-decisions.md`.
- When a bug investigation ends in "theorized X for an hour, answer was Y," add Y to the pitfalls in `bug-investigator.agent.md`.

---

## Hard safety rules — always apply, no exceptions

These rules exist because mistakes here cause data leaks, antitrust violations, or broken deployments. They are not suggestions.

- **Never change `pom.xml` without asking the human maintainer first** (not Copilot — this needs a human decision). When you get the go-ahead, follow the existing structure and conventions.
- **Never commit or push.** Do not run `git commit`, `git push`, or any variant. Staging, writing files, and running tests is fine — committing and pushing is always the human's action.
- **Never run `mvn deploy`, `docker push`, or any command that publishes an artifact.** Publishing is CI's job.
