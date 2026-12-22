# Firn memory reuse assessment

## Sources
- https://github.com/janik96v/firn-local-ai (Apache-2.0; retain license and NOTICE when reusing)
- app/src/main/kotlin/ch/firn/app/agent/memory/MemoryStore.kt
- app/src/main/kotlin/ch/firn/app/agent/memory/LearnPass.kt
- https://github.com/janik96v/firn-local-ai/releases/tag/v1.0.0

## Findings
MemoryStore uses unencrypted app-internal files, bounded entries, snapshots, pending changes and undo. It seeds a default soul and can evict old entries. LearnPass directly adds extracted user and memory facts without per-fact approval. Thus it does NOT meet Valkerie's explicit approval requirement as-is. Soul proposals alone are not sufficient. Firn's new application ID and package also differ from the existing app; no automatic migration is provided.

## Decision
Keep the existing Valkerie app and personality. Reuse ideas selectively rather than replacing the app or importing automatic learning. Preserve existing model files and chat history. Do not enable background extraction or direct agent memory writes. Use the existing Room database (currently version 6) with a non-destructive 6-to-7 migration, separate memory records and an explicit enable setting. Treat retrieved text as data, not instructions. Require user confirmation for all saved entries and deletions. Bound retrieval and integrate separately with chat and agent prompts. Keep the existing personality unchanged.

## Verification required before release
Test migration with existing data, opt-in and disabled retrieval, edit/delete, chat deletion independence, context limits, both chat and agent paths, and unchanged model loading. Build and run unit tests, lint and debug APK assembly in GitHub Actions or an Android build environment. Do not claim a working APK until a successful build and device test exist.

This assessment is documentation, not a completed implementation or device test.
