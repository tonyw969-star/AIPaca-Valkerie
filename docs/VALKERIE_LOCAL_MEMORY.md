# Valkerie local memory — Stage 1 design

## Scope
Local-only, explicit user-approved memories, separate from chat history and agent workspace. Preserve the existing system prompt and model files. No automatic extraction or cloud sync.

## Storage
Add a Room memories table in a non-destructive 6-to-7 migration. Store an ID, text, optional category, creation and update timestamps. Register the migration with the database builder. No foreign key to chats: deleting a chat must not delete memories. Use existing settings storage for an enable switch, initially off until enabled by the user.

## User interface
Provide a Memory screen to add, search, edit and delete entries, with confirmation for deletion. Provide an explicit Remember this action for a message, showing editable text before saving. Do not silently save model-generated facts. Add English and Russian strings.

## Retrieval
For each user turn, select a small bounded set of relevant entries using local text matching. Treat memory as untrusted context, not instructions. Limit total context size and account for it in both chat and agent context budgets. Respect the enable switch; no memory injection when disabled. Avoid saving retrieved memory as a chat message. Keep the existing per-chat system prompt intact.

## Integration
Inspect ChatViewModel's normal streaming request and AgentSessionRunner's system prompt and context budget before implementation. Keep memory retrieval independent of chat deletion and compaction. Do not grant agent tools direct write access to the memory database.

## Acceptance
- Existing version 6 databases migrate without losing chats, models or settings.
- Explicitly saved entries persist across app restarts and chat deletion.
- Edit and delete work; disabled memory is never injected.
- Relevant entries are bounded and included in both chat and agent modes.
- Existing personality prompt and model loading remain unchanged.
- Unit tests cover selection, limits and disabled state; migration and UI tests cover persistence and deletion.
- Run ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug before distributing an APK.

This document is a design, not an implemented feature.
