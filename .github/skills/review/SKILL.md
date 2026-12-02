---
name: review
description: >
  Use this skill for self-review of local changes before finalizing work. Focus on correctness, security, auth filter chain, datasource safety, and test adequacy in this codebase.
---

Review uncommitted changes as a senior engineer reviewing a PR. Reports findings only — does NOT fix automatically.

## Steps

1. Collect context:
   ```bash
   git status && git diff && git diff --cached
   ```

2. **Lead with a risk summary** (~3 lines): what changed, the most likely breakage points, overall risk level (low / medium / high). Points attention at architectural impact first.

3. **Vibe Diff for high-risk paths.** If the diff touches **auth** (`auth/`, `XsrfProtectionFilter`, `DetermineReportingGroupFilter`, `MobilityManagerWithoutAssignmentsFilter`, JWT/`BiPrincipal`) or **AI SQL execution** (`aiassistant/`, `QueryParser`), render the change back in plain English — what it now *does*, in behavior terms. High-risk axes: auth bypass, SQL validation bypass, data exposure.

4. Review against criteria:

   **Correctness**
   - Does behavior match the request and existing contracts?
   - Edge cases or error conditions not handled?
  
  **Performance**
   - Any new loops, queries, or allocations that could be expensive?
   - Any new blocking calls in hot paths?
   - N+1 queries or other DB anti-patterns?
   - Transactional boundaries: are they correct? Any new long-running transactions?

  **Security**
  - No hardcoded secrets, tokens, or credentials
  - No SQL injection (user input in query string)

  **Architecture**
  - Controllers thin — business logic in services?
  - New exception extends `WebApplicationException` and is handled by an `ExceptionMapper`?

  **Tests**
  - New/changed behavior covered by tests?
  - `mvn -Dtest=*Test test` passes?

5. Present findings as:
   - **Must fix** — blocking (bugs, security, broken tests)
   - **Should fix** — code quality, missing tests, convention violations
   - **Nit** — style, minor suggestions

6. Use also the following engineering skills to see which rules have been violated:
   - `.github/skills/ddd-da-massa/SKILL.md`
   - `.github/skills/clean-code/SKILL.md`
   - `.github/skills/project-structure/SKILL.md`
   - `.github/skills/quarkus-panache/SKILL.md`