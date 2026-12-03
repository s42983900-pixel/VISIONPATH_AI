# Accessibility and design system (web dashboard)

The dashboard is built for blind and low-vision administrators as well as sighted ones.
Everything below is implemented in `web/src` (see `assets/accessibility.css`, `prefs.jsx`, `SettingsPanel.jsx`).

## Visual and UI design themes (for low vision)
| Theme / feature | How it is built |
|---|---|
| **High-contrast dark and light switcher** | Four themes: Light, Dark, **yellow on black** (19.6:1) and **white on navy** (about 16:1). Chosen in "Accessibility settings"; remembered per browser. |
| **Adjustable font size** | 100%-200% slider changes the root font size; all sizes use `rem`, so layouts do not break. |
| **Custom line spacing** | 1.4-2.4 slider drives `--line-spacing`. |
| **Zero-clutter "Focus mode"** | Single column, large 3.5rem buttons, generous padding, tables become cards, all animation off. No auto-playing media or pop-ups anywhere. |
| **Colour-blind safe palette** | Status is never colour alone: every badge has an **icon + text label + border style/pattern** (solid = ok, dashed = warning, double = problem). The two high-contrast themes use one colour and rely on those patterns. |
| **Reduced motion** | Respects `prefers-reduced-motion`. Forced-colors (Windows High Contrast) supported. |

## Core accessibility standards checklist
| Standard | Implementation |
|---|---|
| Full keyboard-only navigation | Everything is a real `<a>`, `<button>`, `<input>`. Logical tab order; `Esc` closes the settings panel and returns focus to its button; visible 4px focus ring in every theme. |
| Skip link | "Skip to main content" is the first focusable element. |
| Semantic HTML + ARIA | Landmarks (`header`, `nav`, `main`, `footer`), one `h1` per page that receives focus on navigation, table `caption` + `th scope`, `aria-current="page"`, `aria-expanded`, `aria-controls`, live regions (`role="status"`, `role="alert"`) for loading, saved and error messages, `aria-label` on row buttons ("Delete Priya"). |
| WCAG 2.1/2.2 AA contrast | Light/Dark themes use text/background pairs of 7:1 or better for body text; high-contrast themes exceed AAA. |
| Zoom to 200% without horizontal scrolling | Responsive grid/flex, `overflow-wrap: anywhere`, tables restack below 48em (which is what 200% zoom on a laptop produces). |
| Target size | Controls are at least 2.75rem (44px) tall, 3.5rem in focus mode. |
| Forms | Visible labels, errors announced with `role="alert"`, no placeholder-only fields, `autocomplete` hints on login. |

## Manual test script (do this and put screenshots in your report)
1. **Keyboard only:** unplug the mouse; sign in, visit every page, change the theme, open and close settings with `Esc`.
2. **Screen readers:** NVDA (free, Windows) with Firefox/Chrome; JAWS if available; VoiceOver on Mac/iPhone;
   TalkBack on the Android app. Confirm each page announces its heading and that table rows are read with headers.
3. **Zoom:** browser zoom to 200% and 400% on a 1280px window; verify no horizontal scrollbar.
4. **Contrast:** check each theme with the WebAIM contrast checker or the browser DevTools accessibility pane.
5. **Automated:** run Lighthouse (accessibility) and the axe DevTools extension on every page; fix all "serious" issues.
6. **Colour-blindness:** use the browser DevTools "emulate vision deficiencies" and confirm statuses are still distinguishable.
