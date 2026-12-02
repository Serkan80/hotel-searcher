---
name: frontend-design
description: Use whenever creating, modifying, reviewing, or testing this project's frontend, including HTML, CSS, Alpine.js, Bootstrap components, forms, navigation, uploads, results, accessibility, and responsive layouts.
---

# Frontend design and maintenance

## Workflow

1. Read `.github/instructions/frontend.instructions.md`, the affected partials, `index.html`, `css/app.css`, and the corresponding state and actions in `js/app.js`. For API changes inspect `js/api.js`.
2. Identify the existing behavior and states before changing markup. Preserve the existing API, input constraints, loading and error feedback, and user-entered data.
3. Reuse existing Bootstrap 5 layout, utilities, `form-control`, `form-select`, `btn`, and `card` patterns together with the shared `studio-*` styles. Extend shared CSS only when a reusable pattern is missing. Do not copy vendor CSS or introduce another framework.
4. Implement interactions using Alpine state, directives and existing API helpers. Keep elements used by `x-ref` available for the lifetime of the relevant action; clean up object URLs when replacing previews. Do not simulate API behavior or silently hide failures.
5. Test the changed flows, validation, loading, errors, empty states and keyboard interaction in a real browser at desktop and mobile widths. Run targeted existing tests; report unavailable checks.

## Design reference

The source of truth is the running frontend, not a separate template. Use:

- `index.html` for the brand, workspace, heading and navigation.
- `css/app.css` for tokens, typography, responsive rules, buttons, cards, `studio-panel`, `studio-layout`, `studio-stage` and `studio-step`.
- `partials/search.html` for filters and forms; `partials/photos.html` for collection and details; `partials/faceswap.html` for a multi-step upload and result layout.
- `partials/detail-modal.html` for dialog behavior; search results are shown in the right-hand panel of `partials/search.html` and `partials/photo.html`.
- Each new tab or page should be implemented as a partial and included in `index.html` with the existing navigation.

Keep the purple accents, light background, rounded white panels, Roboto/system font stack and visual hierarchy consistent. Do not load external fonts or images by default.

## HTML, CSS and Alpine

- Use native elements and associated labels, including unique dynamic IDs. Provide accessible names for icons and file inputs; hide decorative visuals from assistive technology.
- Use navigation semantics for navigation. If implementing actual tabs, implement the complete ARIA tab pattern and keyboard behavior. Interactive cards must be keyboard operable.
- Dialogs need an accessible name, focus management, focus containment, Escape and focus restoration. Announce loading and errors appropriately.
- Reuse CSS variables and existing responsive rules. Avoid one-off colors, fixed widths that cause overflow, and selectors that unintentionally override Bootstrap components.
- Keep data flow explicit with `x-model`, `x-show`, `x-if`, `x-for` keys, event directives and `x-cloak` as appropriate. Do not duplicate Alpine state using manual DOM mutations.
- Do not claim drag-and-drop, privacy properties or functionality that the implementation does not provide.

## Validation

Use the running Quarkus Dev MCP test tools when available; otherwise use targeted Maven tests from `quarkus/`. Exercise actual browser behavior as HTTP asset tests alone cannot verify Alpine interactions. Check labels, focus, contrast, long content and narrow screens. Do not change `pom.xml` without maintainer approval.
