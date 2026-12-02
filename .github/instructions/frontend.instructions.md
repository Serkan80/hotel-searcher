---
applyTo: "quarkus/src/main/resources/{META-INF/resources,templates}/**"
---

# Frontend conventions

- The production frontend is the visual and behavioral source of truth. Inspect `index.html`, `css/app.css`, and relevant partials before changing UI.
- The pages are Qute templates (`templates/pub/index.html` includes `templates/partials/*`); `css/` and `js/` are static. Write Alpine object literals with a space after the brace: `{ active: x }`. Frontend tests are Java (`FrontendTest`) on the rendered `/`.
- Retain Bootstrap 5 and Alpine.js. Reuse shared project styles and existing partial patterns before introducing new styling or markup. Do not edit vendored Bootstrap or Alpine.
- Keep forms, buttons, panels, navigation, results, errors and loading states consistent. Preserve API contracts, existing workflows and accessibility.
- Use semantic HTML, correctly associated labels, keyboard-operable controls, visible focus, responsive layouts and meaningful feedback. Navigation links are not ARIA tabs.
- Keep shared Alpine state/helpers in `js/app.js`, page-specific state and methods in `js/pages/<page>.js`. 
  * `app.js` registers the shared `app` store (`$store.app`); `photos.js` and `detail.js` register the `library` and `detail` stores that several pages use; other pages register their own `Alpine.data('<page>', ...)` component, set on the partial's root element.  
  * Pages put their title/description in `pageMeta[tab]`. 
  * Shared scripts (`api.js`, `app.js`, Alpine) load in `index.html`; each page script is loaded by its own partial via a `<script>` tag at the end of the partial (not in `index.html`). 
  * HTTP behavior goes in `js/api.js`; use Alpine directives for UI state. 
  * Do not introduce demo data or simulated actions in the production frontend.
- Verify changed flows and error states in a real browser at desktop and mobile widths; run relevant existing tests. Report any verification that could not be performed.

# Core principles
- For every frontend creation or change, use the `frontend-design` skill in `.github/skills/frontend-design/SKILL.md`. If skill loading is unavailable, read that file directly.