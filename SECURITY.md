# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in this repository, please report it privately to the repository maintainer rather than opening a public issue.

## Security Practices

- **Credentials & API Keys**: Database credentials and Gemini API keys must be supplied via environment variables or a local `.env` file (excluded from Git via `.gitignore`). Never commit real secrets.
- **Password Storage**: User passwords are hashed with `PBKDF2WithHmacSHA256` (120,000 iterations, per-user 16-byte random salt) and verified in constant time. Legacy SHA-256 hashes are automatically upgraded on login.
- **Database Queries**: All JDBC queries use `PreparedStatement` with parameterized inputs to prevent SQL injection.
- **External URLs**: YouTube links are validated for `http://` or `https://` schemes before opening in the host browser.
