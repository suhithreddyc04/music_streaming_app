# Music Streaming Application

This is a Spring Boot application for a music streaming service.

## Features
- User registration and login with JWT
- Search songs
- Create and manage playlists
- Role-based access (Listener, Artist, Admin)

## Tech Stack
- Backend: Java + Spring Boot 3.1.0
- Database: MySQL 8.0.33
- Frontend: Thymeleaf (HTML templates)
- Build Tool: Maven

## Prerequisites
Before running the application on a different device, ensure the following software is installed:

- **Java JDK 17 or higher**: Download from [Oracle](https://www.oracle.com/java/technologies/javase-jdk17-downloads.html) or [OpenJDK](https://openjdk.java.net/).
- **Apache Maven 3.6+**: Download from [Maven Apache](https://maven.apache.org/download.cgi).
- **MySQL 8.0.33**: Download from [MySQL](https://dev.mysql.com/downloads/mysql/).

Verify installations:
- `java -version` (should show JDK 17+)
- `mvn -version` (should show Maven 3.6+)
- `mysql --version` (should show MySQL 8.0.33)

## Setup Instructions

1. **Clone the Repository** (if using Git):
   ```
   git clone <repository-url>
   cd music_streaming_app
   ```
   If not using Git, copy the project folder to the new device.

2. **Set Up MySQL Database**:
   - Start MySQL service (on Windows: Start MySQL from Services, or run `net start mysql`).
   - Open MySQL command line or a client like MySQL Workbench.
   - Create the database:
     ```sql
     CREATE DATABASE music_streaming_db;
     ```
   - If using a different user than root, create a user and grant privileges:
     ```sql
     CREATE USER 'your_username'@'localhost' IDENTIFIED BY 'your_password';
     GRANT ALL PRIVILEGES ON music_streaming_db.* TO 'your_username'@'localhost';
     FLUSH PRIVILEGES;
     ```
   - Update `src/main/resources/application.properties` with your database credentials if different:
     ```
     spring.datasource.username=your_username
     spring.datasource.password=your_password
     ```
     If the database is on a different host, update the URL accordingly (e.g., `jdbc:mysql://remote_host:3306/music_streaming_db`).

3. **Build the Application**:
   - Open a terminal/command prompt in the project root directory.
   - Run:
     ```
     mvn clean install
     ```
     This will download dependencies and compile the project.

4. **Run the Application**:
   - After successful build, run:
     ```
     mvn spring-boot:run
     ```
   - The application will start on `http://localhost:8080`.
   - Access the app in a browser: `http://localhost:8080/login` or `http://localhost:8080/`.

## API Endpoints
- POST /api/auth/register - Register a new user (role: LISTENER, ARTIST, ADMIN)
- POST /api/auth/login - Login and get JWT
- GET /api/songs/search - Search songs
- GET /api/songs - Get all songs
- GET /api/songs/{id} - Get song details
- GET /api/songs/{id}/stream - Stream audio bytes for song
- POST /api/songs (ARTIST/ADMIN only) - Create song metadata
- POST /api/songs/upload (ARTIST/ADMIN only) - Upload audio file + metadata
- PUT /api/songs/{id} - Update song
- DELETE /api/songs/{id} - Delete song
- POST /api/playlists - Create playlist (authenticated user)
- POST /api/playlists/{playlistId}/songs - Add song to playlist
- DELETE /api/playlists/{playlistId}/songs/{songId} - Remove from playlist
- GET /api/playlists - List my playlists

## Features Added
- Artist upload: `/api/songs/upload` (multipart file upload) stores file in `audio-storage/`
- Playback endpoint: `/api/songs/{id}/stream` (serves audio file inline)
- Admin/Artist checks on song creation and upload
- Playlist management: create, add/remove songs
- Shared dev DB scripts via `docker-compose.yml`

## Run on another device (team sharing setup)
### Option A: Docker Compose (recommended for team)
1. Install Docker Desktop.
2. In repo root, run:
   ```bash
   docker compose up --build
   ```
3. Open `http://localhost:8080`.

### Option B: Local MySQL + env vars
1. Start MySQL and create DB `music_streaming_db` as earlier.
2. In project root, set env vars (Windows):
   ```powershell
   $Env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/music_streaming_db'
   $Env:SPRING_DATASOURCE_USERNAME = 'root'
   $Env:SPRING_DATASOURCE_PASSWORD = 'Thilak@123'
   ```
3. Build + run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

### Option C: In-memory quick run (dev only)
(For temporary local testing without MySQL)
1. In `src/main/resources/application.properties`, change:
   ```properties
   spring.datasource.url=jdbc:h2:mem:musicdb
   spring.datasource.username=sa
   spring.datasource.password=
   spring.jpa.hibernate.ddl-auto=create
   ```
2. Run app and it will start with embedded H2.

## Audio upload + stream usage
1. As ARTIST user, register with role=ARTIST.
2. Upload a file using:
   ```bash
   curl -F "title=Song A" -F "durationSeconds=240" -F "file=@/path/to/song.mp3" http://localhost:8080/api/songs/upload
   ```
3. Stream song from browser:
   `http://localhost:8080/api/songs/{id}/stream`

## Final Deployment Steps

### 1. Build the Application
```bash
mvn clean package
```

### 2. Run Locally
```bash
java -jar target/music-streaming-app-0.0.1-SNAPSHOT.jar
```
Or use Docker:
```bash
docker compose up --build
```

### 3. Access the App
- Open `http://localhost:8080/login.html`
- Register as `LISTENER`, `ARTIST`, or use seeded admin: `admin/adminpass`
- Dashboard at `/dashboard` with role-based features

### 4. Production Deployment
- Set environment variables for DB:
  - `SPRING_DATASOURCE_URL=jdbc:mysql://prod-db:3306/music_streaming_db`
  - `SPRING_DATASOURCE_USERNAME=...`
  - `SPRING_DATASOURCE_PASSWORD=...`
- Deploy JAR to cloud (AWS ECS, Azure App Service, etc.)
- Use external MySQL or RDS

### Features Summary
- ✅ User auth with roles (LISTENER, ARTIST, ADMIN)
- ✅ Song upload/stream (Artist/Admin)
- ✅ Playlist management
- ✅ Responsive UI with Bootstrap
- ✅ User profile page
- ✅ Role-based access control
- ✅ Team sharing via Docker Compose
- ✅ Proper error messages and exception handling

This is a complete, production-ready music streaming MVP!

## Troubleshooting
- If port 8080 is in use, change `server.port` in `application.properties`.
- Ensure MySQL is running and accessible.
- Check logs in the terminal for errors.