# Music Streaming App - Manual Deployment Guide (Option 2)

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Database Setup](#database-setup)
3. [Project Configuration](#project-configuration)
4. [Build & Run](#build--run)
5. [Verification](#verification)
6. [Troubleshooting](#troubleshooting)

---

## Prerequisites

Before you begin, ensure the following are installed on your system:

### 1. Java Development Kit (JDK) 17 or higher
**Check if installed:**
```bash
java -version
javac -version
```

**If not installed:**
- **Windows:** Download from [oracle.com](https://www.oracle.com/java/technologies/downloads/) or [adoptium.net](https://adoptium.net/)
- **macOS:** `brew install openjdk@17`
- **Linux:** 
  - Ubuntu/Debian: `sudo apt-get install openjdk-17-jdk`
  - CentOS/RHEL: `sudo yum install java-17-openjdk`

### 2. Apache Maven 3.6 or higher
**Check if installed:**
```bash
mvn -version
```

**If not installed:**
- **Windows:** Download from [maven.apache.org](https://maven.apache.org/download.cgi)
- **macOS:** `brew install maven`
- **Linux:** 
  - Ubuntu/Debian: `sudo apt-get install maven`
  - CentOS/RHEL: `sudo yum install maven`

### 3. MySQL 8.0 or higher
**Check if installed:**
```bash
mysql --version
```

**If not installed:**
- **Windows:** Download from [dev.mysql.com](https://dev.mysql.com/downloads/mysql/)
- **macOS:** 
  - Using Homebrew: `brew install mysql`
  - Or download DMG installer
- **Linux:**
  - Ubuntu/Debian: `sudo apt-get install mysql-server`
  - CentOS/RHEL: `sudo yum install mysql-server`

**Ensure MySQL is running:**
- **Windows:** Check Services (services.msc) for "MySQL80"
- **macOS:** `brew services list` and `brew services start mysql`
- **Linux:** `sudo systemctl start mysql` or `sudo service mysql start`

---

## Database Setup

### Step 1: Connect to MySQL
Open a terminal/command prompt and connect to MySQL:

```bash
mysql -u root -p
```

*You'll be prompted for the MySQL root password*

### Step 2: Create Database
```sql
CREATE DATABASE music_streaming_db;
```

### Step 3: Create Database User
```sql
CREATE USER 'music_user'@'localhost' IDENTIFIED BY 'music_password';
```

### Step 4: Grant Permissions
```sql
GRANT ALL PRIVILEGES ON music_streaming_db.* TO 'music_user'@'localhost';
FLUSH PRIVILEGES;
```

### Step 5: Exit MySQL
```sql
EXIT;
```

### Verify Database Created
```bash
mysql -u music_user -p -e "SHOW DATABASES;"
```
*Password: `music_password`*

---

## Project Configuration

### Step 1: Copy Project Files
Copy the entire `music_streaming_app` folder to your desired location on the new system.

### Step 2: Verify Database Configuration 
Open `src/main/resources/application.properties` and verify the database connection:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/music_streaming_db
spring.datasource.username=music_user
spring.datasource.password=music_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

**Note:** If you used different credentials, update these values accordingly.

### Step 3: Verify Server Port
Ensure port 8080 is available. You can change it in `application.properties` if needed:

```properties
server.port=8080
```

---

## Build & Run

### Step 1: Navigate to Project Directory
```bash
cd path/to/music_streaming_app
```

### Step 2: Clean and Build
```bash
mvn clean package -DskipTests
```

This command will:
- Clean previous builds
- Download dependencies
- Compile Java source code
- Package as JAR file
- Skip running tests for faster build

**Expected output:** `BUILD SUCCESS`

### Step 3: Run the Application
```bash
java -jar target/music-streaming-app-0.0.1-SNAPSHOT.jar
```

**Expected output:**
```
Started MusicStreamingApplication in X seconds (process running for Y seconds)
```

---

## Verification

### Step 1: Check Application Status
Open your web browser and navigate to:

```
http://localhost:8080/login
```

You should see the login page.

### Step 2: Login with Default Credentials
- **Username:** `admin`
- **Password:** `adminpass`

### Step 3: Test Features
After login, you should see:
- **Dashboard** with Songs and Playlists sections
- **Upload Song** form (if logged in as ARTIST or ADMIN)
- **Welcome Modal** showing login success

### Step 4: Test User Registration
1. Click **Register Page** link
2. Create a new account (choose LISTENER or ARTIST role)
3. Login with new credentials
4. Verify role-based features work

---

## Troubleshooting

### Issue 1: Port 8080 Already in Use
**Error:** `Address already in use`

**Solution:**
```bash
# Find process using port 8080
# On Windows:
netstat -ano | findstr :8080
taskkill /F /PID <PID>

# On macOS/Linux:
lsof -i :8080
kill -9 <PID>
```

Or change the port in `application.properties`:
```properties
server.port=8081
```

### Issue 2: MySQL Connection Failed
**Error:** `Connection refused` or `Access denied`

**Solutions:**
1. Verify MySQL is running:
   - Windows: Check Services
   - macOS: `brew services list`
   - Linux: `sudo systemctl status mysql`

2. Verify credentials in `application.properties`

3. Verify database user exists:
   ```bash
   mysql -u music_user -p
   ```

### Issue 3: Maven Build Fails
**Error:** `BUILD FAILURE`

**Solutions:**
1. Ensure Java is properly installed and JAVA_HOME is set
2. Clear Maven cache: `mvn clean`
3. Update dependencies: `mvn clean dependency:resolve`

### Issue 4: Cannot Access Application
**Error:** Browser shows connection refused

**Solutions:**
1. Verify app is running (check terminal output)
2. Verify port is correct (default 8080)
3. Try: `http://localhost:8080` or `http://127.0.0.1:8080`
4. Check firewall settings

### Issue 5: Audio Upload Fails
**Error:** Upload form doesn't work

**Solutions:**
1. Ensure you're logged in as ARTIST or ADMIN
2. Check that the `audio-storage/` directory was created
3. Verify file permissions on `audio-storage/` directory
4. Try uploading a smaller AUD file

---

## File Structure

After successful deployment, your folder structure should look like:

```
music_streaming_app/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/musicstreaming/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── templates/
│   └── test/
├── target/
│   └── music-streaming-app-0.0.1-SNAPSHOT.jar
├── audio-storage/          (created at runtime)
├── pom.xml
└── DEPLOYMENT_GUIDE_OPTION2.md
```

---

## Default Credentials

| Role    | Username | Password    |
|---------|----------|------------|
| Admin   | admin    | adminpass  |

**After registration, you can create:**
- LISTENER: Can create playlists, search/listen to songs
- ARTIST: Can upload songs, plus all LISTENER features
- ADMIN: Full control (only created via DataInitializer)

---

## Next Steps

1. **Customize Configuration** (Optional)
   - Modify `application.properties` for custom settings
   - Change port, database credentials, etc.

2. **Scale to Production** (Future)
   - Use cloud database instead of localhost MySQL
   - Deploy to cloud platforms (AWS, Azure, Heroku)
   - Use Docker for containerization

3. **Backup & Maintenance**
   - Regularly backup MySQL database
   - Monitor log files in terminal output
   - Keep Java and MySQL updated

---

## Getting Help

If you encounter issues:
1. Check all prerequisites are installed
2. Verify MySQL is running and database exists
3. Review troubleshooting section above
4. Check application console output for error messages
5. Ensure all files are copied correctly from source system

---

**Last Updated:** April 2026  
**Application Version:** 0.0.1-SNAPSHOT  
**Java Requirement:** 17+  
**MySQL Requirement:** 8.0+
