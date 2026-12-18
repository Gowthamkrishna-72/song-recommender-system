# Contributing to Song Recommender System

Thank you for your interest in contributing!

## Development Setup

1. Fork and clone the repository.
2. Copy `.env.example` to `.env` and configure your local MySQL credentials and optional `GEMINI_API_KEY`.
3. Initialize the database with `database/schema.sql` and `database/seed_songs.sql`.
4. Run `mvn test` to verify all unit tests pass.

## Pull Request Guidelines

- Create a feature branch from `main` (e.g., `feat/playlist-export` or `fix/rating-sync`).
- Keep changes focused and add JUnit 5 tests for new logic.
- Never commit `.env`, API keys, database passwords, or user data.
- Ensure `mvn clean test` passes before opening a pull request.
