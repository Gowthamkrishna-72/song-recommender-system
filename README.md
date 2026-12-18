# Song Recommender System

A mood-aware, content-based music recommendation desktop and console application built with **Java 17+**, **JavaFX 21**, **MySQL 8.0**, and **Google Gemini AI**.

---

## 1. Project Overview

**Song Recommender System** analyzes a user's natural-language mood description (e.g., *"feeling energetic and ready to dance"* or *"calm rainy evening"*) and maps it onto audio-feature dimensions (`energy`, `danceability`, `positivity`, `tempo`). It combines the user's current mood, time-weighted historical mood profile, and personal song ratings using **cosine similarity** to recommend tracks from a MySQL-backed music catalog.

## 2. Problem Statement

Traditional music players require manual browsing or rigid genre filtering. Users often want songs that match how they *feel* right now while still respecting their long-term taste and community ratings.

## 3. Project Objectives

- Detect user mood from free-form text using Google Gemini AI (with an offline keyword heuristic fallback).
- Recommend songs using a hybrid cosine-similarity model combining user preferences, historical mood, and current mood.
- Persist user accounts, song ratings, and mood history securely in MySQL.
- Provide both a modern **JavaFX GUI** and an interactive **Console CLI**.

## 4. Main Features

- **User Authentication**: Secure registration and login by **User ID or Username** with salted `PBKDF2WithHmacSHA256` password hashing.
- **AI Mood Detector Chatbot**: Asynchronous mood analysis via Gemini API (`gemini-2.5-flash`) with an automatic offline keyword fallback.
- **Personalized "For You" Feed**: Hybrid recommendations combining your rating vector and time-decayed mood history.
- **Popular & Browse Catalog**: Browse top-rated songs by genre (`POP`, `ROCK`, `ROMANCE`) or search/filter the full catalog by title, artist, and genre.
- **Song Rating & Live Averages**: Rate songs from `1–5` (or remove ratings) with transactional persistence and live average rating updates.
- **YouTube Playback**: Open song links directly in your default browser (with URL scheme validation).

## 5. Additional Features

- **Console Interface**: Full CLI mode (`SongRecommenderConsole`) for terminal-only environments.
- **Automatic Hash Upgrade**: Legacy SHA-256 user hashes are transparently upgraded to `PBKDF2WithHmacSHA256` on login.
- **Docker Compose MySQL Setup**: One-command local MySQL 8.0 database provisioning with automatic schema and 100-song catalog seeding.

## 6. Technology Stack

| Layer | Technology |
| --- | --- |
| Language | Java 17 (verified on JDK 25.0.1) |
| Desktop UI | JavaFX Controls 21 |
| Build & Dependency Management | Apache Maven 3.9+ |
| Database | MySQL 8.0 + `mysql-connector-j` 8.0.33 |
| AI / NLP | Google Gemini REST API (`gemini-2.5-flash`) |
| JSON Processing | Google Gson 2.10.1 |
| Testing | JUnit 5 (`junit-jupiter` 5.11.4) |
| CI | GitHub Actions |

## 7. System Requirements

- **Java JDK**: 17 or newer (tested with Oracle JDK 25.0.1)
- **Maven**: 3.9+
- **MySQL Server**: 8.0+ (local installation or Docker)
- **OS**: Windows 10/11, macOS, or Linux (with display server for JavaFX GUI)
- **RAM**: 512 MB minimum

## 8. Architecture Overview

```text
+---------------------------------------------------------------+
|                Presentation Layer (app/)                      |
|   SongRecommenderGUI (JavaFX)   |   SongRecommenderConsole    |
+---------------------------------+-----------------------------+
                |                                 |
                v                                 v
+-------------------------------+ +-----------------------------+
|     AI / Mood Layer (api/)    | |  Recommendation Engine      |
|  MoodDetector                 | |  (engine/)                  |
|  GeminiMoodDetector           | |  RecommenderEngine          |
|  (Gemini REST + Heuristic)    | |  Cosine Similarity & Sorts  |
+-------------------------------+ +-----------------------------+
                |                                 |
                v                                 v
+---------------------------------------------------------------+
|                  Data & Security Layer (data/)                |
|  UserRepository | SongRepository | RatingRepository           |
|  MoodHistoryRepository | PasswordHasher (PBKDF2WithHmacSHA256)|
+---------------------------------------------------------------+
                |
                v
+---------------------------------------------------------------+
|            Configuration & Persistence (config/, db/)         |
|  AppConfig (.env / env vars)  |  DatabaseConnector (JDBC)     |
+---------------------------------------------------------------+
                |
                v
+---------------------------------------------------------------+
|                   MySQL 8.0 (song_recommender)                |
|         users  |  songs  |  ratings  |  mood_history          |
+---------------------------------------------------------------+
```

## 9. Project Folder Structure

```text
FinalProject2/
├── .github/
│   ├── dependabot.yml
│   └── workflows/
│       └── ci.yml
├── database/
│   ├── schema.sql
│   └── seed_songs.sql
├── src/
│   ├── main/java/com/songrecommender/
│   │   ├── api/
│   │   │   ├── GeminiMoodDetector.java
│   │   │   └── MoodDetector.java
│   │   ├── app/
│   │   │   ├── SongRecommenderConsole.java
│   │   │   └── SongRecommenderGUI.java
│   │   ├── config/
│   │   │   └── AppConfig.java
│   │   ├── data/
│   │   │   ├── MoodHistoryRepository.java
│   │   │   ├── PasswordHasher.java
│   │   │   ├── RatingRepository.java
│   │   │   ├── SongRepository.java
│   │   │   └── UserRepository.java
│   │   ├── db/
│   │   │   └── DatabaseConnector.java
│   │   ├── engine/
│   │   │   ├── PopularSongComparator.java
│   │   │   ├── RecommenderEngine.java
│   │   │   └── SongScoresComparator.java
│   │   └── model/
│   │       ├── AudioProfile.java
│   │       ├── Genre.java
│   │       ├── Mood.java
│   │       ├── Song.java
│   │       └── User.java
│   └── test/java/com/songrecommender/
│       ├── api/GeminiMoodDetectorTest.java
│       ├── data/DatabaseIntegrationTest.java
│       ├── data/PasswordHasherTest.java
│       └── engine/RecommenderEngineTest.java
├── .env.example
├── .gitignore
├── CONTRIBUTING.md
├── docker-compose.yml
├── pom.xml
├── README.md
├── run.bat
├── run.sh
└── SECURITY.md
```

## 10. Screenshots

> _Screenshots are not included in this repository. Add captures of the Login/Register screen, Mood Chatbot, and Song Cards here after running locally._

## 11. Prerequisites

1. Install **JDK 17+** (`java -version`).
2. Install **Apache Maven 3.9+** (`mvn --version`).
3. Install **MySQL Server 8.0+** (or **Docker Desktop** to run the included `docker-compose.yml`).
4. *(Optional)* Obtain a **Google Gemini API Key** from Google AI Studio for AI-powered mood parsing.

## 12. Installation & Download Setup

```bash
git clone <your-repository-url>
cd FinalProject2
```

Or extract the release ZIP archive and open a terminal inside the `FinalProject2` directory.

## 13. Environment Variable Configuration

Copy `.env.example` to `.env` and fill in your local values:

```bash
cp .env.example .env
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

| Variable | Required | Description | Default |
| --- | --- | --- | --- |
| `DB_HOST` | Yes (or `DB_URL`) | MySQL host | `localhost` |
| `DB_PORT` | No | MySQL port | `3306` |
| `DB_NAME` | No | Database name | `song_recommender` |
| `DB_USER` | Yes | MySQL username | *(none)* |
| `DB_PASSWORD` | Yes | MySQL password | *(none)* |
| `DB_URL` | No | Full JDBC URL (overrides host/port/name) | *(constructed)* |
| `GEMINI_API_KEY` | Optional | Google Gemini API key | *(uses local heuristic if unset)* |
| `GEMINI_MODEL` | No | Gemini model ID | `gemini-2.5-flash` |

## 14. API Key Configuration

1. Generate an API key in Google AI Studio.
2. Set `GEMINI_API_KEY=your_key` in `.env` or as an OS environment variable.
3. If `GEMINI_API_KEY` is omitted, the application automatically uses its built-in keyword heuristic (`GeminiMoodDetector.detectHeuristic`) without crashing.

## 15. Database Configuration & Initialization

### Option A: Local MySQL 8.0

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p song_recommender < database/seed_songs.sql
```

### Option B: Docker Compose

Ensure `DB_USER`, `DB_PASSWORD`, and `MYSQL_ROOT_PASSWORD` are set in `.env`, then run:

```bash
docker compose up -d
```

MySQL will automatically initialize `database/schema.sql` and `database/seed_songs.sql` on first startup.

## 16. How to Run the Application

### JavaFX Desktop GUI (Recommended)

```bash
mvn javafx:run
```

Or on Windows / macOS / Linux:

```bash
./run.sh        # Linux / macOS
run.bat         # Windows
```

### Console CLI Mode

```bash
mvn compile exec:java -Dexec.mainClass="com.songrecommender.app.SongRecommenderConsole"
```

## 17. How to Use the Application

1. **Register** with a unique username and a password (minimum 6 characters). Note your assigned **User ID** shown in the confirmation dialog.
2. **Log In** using either your **User ID** or **Username** and password.
3. **For You Tab**: View personalized song recommendations based on your ratings and mood history.
4. **Popular & Browse Tab**: Browse top-rated songs by genre or search by title/artist.
5. **Rate Songs**: Select `1–5` (or `0` to remove) and click **Save ✓**.
6. **Mood Chatbot**: Type how you feel (e.g., *"I feel happy and energized"*) and click **Send ➤** to get mood-matched songs in the **Mood Picks** tab.
7. **Play**: Click **▶ Play on YouTube** to open the track in your browser.

## 18. How to Build & Run Tests

```bash
# Compile only
mvn clean compile

# Run unit tests (and DB integration test if DB_USER/DB_PASSWORD are set)
mvn test

# Run tests with explicit DB credentials
mvn test -DDB_USER=your_user -DDB_PASSWORD=your_password

# Package JAR
mvn clean package
```

## 19. Production Configuration & Deployment

Because this is a **JavaFX desktop client + MySQL database** application:

- **Database Hosting**: Deploy MySQL 8.0 on a managed service (e.g., **AWS RDS**, **Railway**, **DigitalOcean Managed MySQL**, **Aiven**, or **Azure Database for MySQL**) with TLS/SSL enabled (`useSSL=true` in `DB_URL`).
- **Desktop Distribution**: Distribute the built application via Maven/jlink or platform installers (`jpackage`), configuring `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `GEMINI_API_KEY` via environment variables or a local `.env` file.
- **Note**: Web-only serverless hosts (Vercel, Netlify) are not suitable for a JavaFX desktop GUI.

## 20. Security Information

- Passwords are hashed with **PBKDF2WithHmacSHA256** (120,000 iterations, 16-byte `SecureRandom` salt) and verified in constant time.
- Secrets are never stored in source code; `.env` is excluded via `.gitignore`.
- All SQL queries use `PreparedStatement` to prevent SQL injection.
- Gemini API payloads are built with `Gson` to prevent JSON injection.
- YouTube links are validated for `http://` / `https://` schemes before opening.

See [SECURITY.md](SECURITY.md) for reporting vulnerabilities.

## 21. Troubleshooting & Common Errors

| Issue | Cause | Solution |
| --- | --- | --- |
| `Database connection unavailable` | Missing `.env` or MySQL not running | Start MySQL, verify `.env` has `DB_USER` and `DB_PASSWORD`, and run `database/schema.sql`. |
| `Unknown database 'song_recommender'` | Schema not initialized | Run `mysql -u root -p < database/schema.sql` and `seed_songs.sql`. |
| `Gemini API returned HTTP 400/403` | Invalid or expired `GEMINI_API_KEY` | Check your key in `.env`; the app will still work using the local mood heuristic. |
| JavaFX fails on headless Linux | No display server (`DISPLAY` unset) | Run in a desktop session or use `SongRecommenderConsole`. |

## 22. Future Enhancements

- Add user playlist creation and export (M3U / CSV).
- Add Spotify / Last.fm metadata sync.
- Package native installers with `jpackage`.

## 23. Contributing Guidelines

See [CONTRIBUTING.md](CONTRIBUTING.md).

## 24. License Information

No software license has been specified yet. All rights reserved by the project owner until a `LICENSE` file is added.

## 25. Author Information

Developed and maintained by the Song Recommender Project owner.
