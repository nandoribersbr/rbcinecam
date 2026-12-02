# Cinema Vintage Implementation Plan
> **For agentic workers:** Use native execution with tests and verification.
**Goal:** Add non-destructive vintage color grading and output framing.
**Architecture:** CameraX captures unchanged; profile model defines grade and aspect; Media3 exports an independent MP4.
**Tech Stack:** Kotlin, Compose, CameraX, Media3.
**Spec:** docs/superpowers/specs/2026-12-02-cinema-vintage-design.md
## Constraints
Keep original media; SDR vintage only; no output claims before completion.
## Tasks
- [ ] Add tests for format catalogue, ratio and distinct profiles.
- [ ] Implement profile model and export pipeline.
- [ ] Add selectors, automatic export, manual gallery export and error handling.
- [ ] Run Android build and tests; document device limitations.
