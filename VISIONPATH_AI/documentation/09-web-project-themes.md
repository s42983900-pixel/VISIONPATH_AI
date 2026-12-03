# Web project themes for blind and low-vision users

These are the theme ideas supplied with the brief, kept complete, with how each relates to VisionPath AI.
The admin dashboard implements the **Visual and UI** themes and the **Core standards** (see `08-...`).
The four functional themes are optional extension projects that reuse the same design system.

## Functional web app themes
| Theme | Idea | Fit with this project |
|---|---|---|
| **Voice-first learning and exam portal** | Distraction-free study platform: keyboard navigation, speech-to-text answers, clean audio playback for textbooks and quizzes. | Reuse `SpeechManager`-style speech in the browser with the Web Speech API (`speechSynthesis`, `SpeechRecognition`). |
| **Accessible e-commerce and grocery helper** | Interface without visual clutter, high-contrast product details, reads ingredients, prices and expiry dates. | Reuse the OCR module (`TextReader`) to read labels; reuse the theme switcher. |
| **Community audio and Braille resource hub** | Users share audio summaries, accessible documents and local accessibility reviews (e.g. how screen-reader-friendly a bank or government portal is). | Add a reviews table to the backend; the dashboard's moderation pages are the starting point. |
| **AI image and document describer** | Upload photos, receipts or PDFs and get structured, screen-reader-friendly summaries and alt text. | Add a backend route that runs an image-captioning/OCR model; present results using the dashboard's semantic components. |

## Visual and UI design themes (low vision) - implemented
* High-contrast dark and light switcher (yellow-on-black, white-on-navy), adjustable font size, custom line spacing.
* Zero-clutter **Focus mode**: single column, large buttons, generous padding, clear focus rings, no auto-play or pop-ups.
* Colour-blind safe palette: patterns, icons and text labels alongside high-contrast colours, never colour alone.

## Core accessibility standards - implemented
* Full keyboard-only navigation (Tab, Enter, Escape, logical focus order).
* Semantic HTML and ARIA labels, to be verified with NVDA, JAWS or VoiceOver (test script in `08-...`).
* WCAG 2.1/2.2 AA (and AAA in the high-contrast themes) contrast, and zoom to 200% without horizontal scrolling.

## Which one to build next? (the three questions from the brief)
* **Tech stack:** React + Flask (already in place).
* **Scope:** final-year project - keep VisionPath AI as the main work; add at most one functional theme as a stretch goal.
* **Focus:** daily life and AI tools. The *AI image and document describer* adds the least new infrastructure.
