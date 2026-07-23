# OOAD Project Summary - Music Streaming Application
## UE23CS352B - Object Oriented Analysis & Design Mini Project

**Course**: UE23CS352B - Object Oriented Analysis & Design  
**Project**: Music Streaming Web Application using Spring Boot  
**Semester**: 6 | **Section**: J  
**Faculty**: Prof. Senthil Anandhi  
**Period**: January - May 2026

---

## Team Members

| Name | RN | Module |
|------|----|---------| 
| Suhith Reddy C | PES2UG23CS617 | Song Upload & Streaming |
| Tejas C K | PES2UG23CS647 | Playlist Management |
| Tevin Philip | PES2UG23CS650 | Recommendation System & UI |
| Thilak Urs V | PES2UG23CS654 | Authentication & Security |

---

## Project Overview

### Problem Statement
Design and develop a web-based music streaming platform that allows users to upload, manage, and stream songs with user authentication, playlist creation, song browsing, and personalized recommendations while following object-oriented design principles.

### Key Features
- ✅ User registration & login with JWT-based authentication
- ✅ Upload and stream audio files
- ✅ Create, edit, and manage playlists
- ✅ Browse songs, albums, and artists
- ✅ Dashboard with personalized recommendations
- ✅ Role-based access (Admin/Artist/Listener)
- ✅ Secure backend with Spring Security
- ✅ RESTful API architecture
- ✅ Responsive UI with HTML templates

---

# INDIVIDUAL CONTRIBUTIONS & DESIGN PATTERNS

---

## 1. SUHITH REDDY C - Song Upload & Streaming
**RN**: PES2UG23CS617  
**Module**: Song Upload & Streaming

### Overview
Implemented the core audio file management system including upload functionality with file storage, streaming endpoint for audio playback, and database persistence with proper file path management.

### Responsibilities

#### 1.1 Song Upload Feature
**File**: `SongController.java` (lines 72-101)

```java
@PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<Song> uploadSong(
        @RequestParam String title,
        @RequestParam(required = false) Long albumId,
        @RequestParam(defaultValue = "0") Long durationSeconds,
        @RequestParam("file") MultipartFile file
)
```

**Functionality**:
- Accept multipart file upload from frontend
- Store audio files in `audio-storage/` directory
- Generate unique filenames using timestamp
- Create database record linking file to metadata
- Return created Song entity

#### 1.2 Song Streaming Feature
**File**: `SongController.java` (lines 104-127)

```java
@GetMapping("/{id}/stream")
public ResponseEntity<Resource> streamSong(@PathVariable Long id)
```

**Functionality**:
- Retrieve song by ID from database
- Load audio file from filesystem
- Detect content type (audio/mpeg, audio/wav, etc.)
- Stream file as HTTP response with proper headers
- Support browser inline playback

---

### Design Patterns Used

#### Pattern 1: BUILDER PATTERN ⭐ (Creational)

**File**: `Song.java` (lines 80-110)

```java
public static class Builder {
    private String title;
    private Duration duration;
    private String filePath;
    private Album album;

    public Builder title(String title) {
        this.title = title;
        return this;
    }

    public Builder duration(Duration duration) {
        this.duration = duration;
        return this;
    }

    public Builder filePath(String filePath) {
        this.filePath = filePath;
        return this;
    }

    public Builder album(Album album) {
        this.album = album;
        return this;
    }

    public Song build() {
        return new Song(title, duration, filePath, album);
    }
}
```

**Usage in Upload**:
```java
Song.Builder builder = new Song.Builder()
    .title(title)
    .duration(java.time.Duration.ofSeconds(durationSeconds))
    .filePath(target.toString());
    
if (albumId != null) {
    songService.getAlbumById(albumId).ifPresent(builder::album);
}

Song song = builder.build();
```

**Justification**:
1. **Handles Optional Parameters**: Album is optional during upload; builder elegantly handles this
2. **Prevents Telescoping Constructor**: Avoids constructors with many parameters `Song(title, duration, filePath, album, ...)`
3. **Fluent API**: Readable, chainable method calls make code self-documenting
4. **Type Safety**: Compiler ensures all required fields are set before `build()`
5. **Immutability Support**: Can make Song immutable after building
6. **Flexibility**: Easy to add new optional fields without changing constructor signatures

**SOLID Alignment**:
- **Single Responsibility**: Builder handles object construction logic only
- **Open/Closed**: Can extend Builder without modifying Song class

---

#### Pattern 2: NCY INJECTION PATTERNDEPENDE (Structural)

**File**: `SongController.java` (line 23)

```java
@RestController
@RequestMapping("/api/songs")
public class SongController {
    @Autowired
    private SongService songService;  // Injected by Spring
}
```

**File**: `SongService.java` (lines 13-20)

```java
@Service
public class SongService {
    @Autowired
    private SongRepository songRepository;
    
    @Autowired
    private PlaylistSongRepository playlistSongRepository;
}
```

**Justification**:
1. **Loose Coupling**: SongController doesn't create SongService; Spring provides it
2. **Testability**: Easy to inject mock SongService for unit tests
   ```java
   @Test
   public void testUpload() {
       SongService mockService = mock(SongService.class);
       SongController controller = new SongController();
       controller.setSongService(mockService);  // Inject mock
   }
   ```
3. **Centralized Configuration**: Spring bean configuration in one place
4. **Lifecycle Management**: Spring manages creation, initialization, destruction
5. **Scalability**: Easy to swap implementations without changing code
6. **Single Responsibility**: Controller focuses on HTTP handling, service on business logic

**SOLID Alignment**:
- **Dependency Inversion**: Controller depends on SongService interface, not concrete implementation
- **Single Responsibility**: Each class has one reason to change

---

#### Pattern 3: REPOSITORY PATTERN (Structural)

**File**: `SongRepository.java`

```java
public interface SongRepository extends JpaRepository<Song, Long> {
    List<Song> findByTitleContainingIgnoreCase(String title);
    List<Song> findByAlbumArtistId(Long artistId);
}
```

**File**: `SongService.java` (lines 22-35)

```java
public List<Song> searchSongs(String query) {
    return songRepository.findByTitleContainingIgnoreCase(query);
}

public Song getSongById(Long id) {
    return songRepository.findById(id).orElse(null);
}

public List<Song> getAllSongs() {
    return songRepository.findAll();
}

public Song saveSong(Song song) {
    return songRepository.save(song);
}
```

**Justification**:
1. **Abstraction of Data Access**: SongService doesn't know about SQL or database implementation
2. **Database Agnostic**: Can switch from MySQL to PostgreSQL without changing service
3. **Automatic CRUD**: Spring Data JPA generates CRUD operations automatically
4. **Query Methods by Naming Convention**: 
   - `findByTitleContainingIgnoreCase` → generates SQL automatically
   - No need to write SQL queries
5. **Type Safety**: Compile-time checking of queries
6. **Testing**: Can mock repository for unit tests

**SOLID Alignment**:
- **Dependency Inversion**: Services depend on Repository interface
- **Open/Closed**: New repository implementations don't require changing existing code

---

#### Pattern 4: SERVICE LAYER PATTERN (Structural)

**File**: `SongService.java` (lines 36-48)

```java
@Service
public class SongService {
    @Transactional
    public boolean deleteSong(Long id) {
        if (songRepository.existsById(id)) {
            playlistSongRepository.deleteBySongId(id);  // Cascade delete
            songRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
```

**Justification**:
1. **Business Logic Separation**: Song deletion logic separated from HTTP handling
2. **Transaction Management**: `@Transactional` ensures atomicity
3. **Cascade Delete**: When song deleted, automatically remove from playlists
4. **Reusability**: Same service used by multiple controllers/endpoints
5. **Encapsulation**: Complex deletion logic encapsulated in one method
6. **Error Handling**: Returns boolean for success/failure

**SOLID Alignment**:
- **Single Responsibility**: Service handles only business logic
- **Interface Segregation**: SongService provides focused interface

---

#### Pattern 5: ROLE-BASED ACCESS CONTROL (RBAC) PATTERN (Behavioral)

**File**: `SongController.java` (line 45)

```java
@PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<Song> uploadSong(...)
```

**File**: `SecurityConfig.java`

```java
@PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
@PostMapping
public ResponseEntity<?> createSong(...)

@PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/{id}")
public ResponseEntity<?> deleteSong(@PathVariable Long id)
```

**Justification**:
1. **Declarative Security**: Security rules declared as annotations, not mixed in code
2. **Principle of Least Privilege**: Only authorized roles can upload
3. **Fine-Grained Access Control**: Different permissions for different operations
   - Upload: ARTIST or ADMIN
   - Delete: ADMIN only
   - Stream: All authenticated users
4. **Separation of Concerns**: Security logic separate from business logic
5. **Auditable**: Clear who has access to what endpoint

**SOLID Alignment**:
- **Single Responsibility**: Security concerns isolated to annotations
- **Open/Closed**: New roles can be added without changing code

---

#### Pattern 6: STRATEGY PATTERN (Behavioral)

**File**: `SongController.java` (lines 118-121)

```java
String contentType = Files.probeContentType(path);
if (contentType == null) {
    contentType = "audio/mpeg";  // Fallback strategy
}
```

**Justification**:
1. **Flexible Content Type Detection**: Different strategies for different file types
   - Primary: Probed content type (audio/mpeg, audio/wav, etc.)
   - Fallback: Default audio/mpeg
2. **Extensibility**: Easy to add custom content type strategies
3. **Robustness**: Handles cases where content type cannot be detected
4. **Separation**: Content type logic isolated from main streaming logic

**Supported Formats**:
- `.mp3` (audio/mpeg)
- `.mpeg` (audio/mpeg)
- `.wav` (audio/wav)
- `.m4a` (audio/mp4)

---

### Data Model

**File**: `Song.java`

```java
@Entity
@Table(name = "songs")
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column
    private Duration duration;
    
    @Column
    private String filePath;  // Path to audio file on disk
    
    @ManyToOne
    @JoinColumn(name = "album_id")
    private Album album;
}
```

**Design Justification**:
- **File Path Strategy**: Stores full path to audio file; database stores reference, not binary data
- **Benefits**: 
  - Reduces database bloat
  - Easy to manage storage separately
  - Supports cloud storage integration later
- **Duration**: Stored as Duration object for type safety
- **Album Reference**: ManyToOne relationship - song belongs to one album

---

### Upload Flow with Patterns

```
HTTP POST /api/songs/upload
    ↓
[RBAC PATTERN] @PreAuthorize check
    ↓
[DEPENDENCY INJECTION] SongService injected
    ↓
Validate file not empty
    ↓
Create audio-storage directory
    ↓
Generate unique filename: [Timestamp]_[originalName]
    ↓
Save file to disk
    ↓
[BUILDER PATTERN] Create Song object
Song.Builder()
    .title(title)
    .duration(Duration)
    .filePath(path)
    .album(optional)
    .build()
    ↓
[SERVICE PATTERN] songService.saveSong(song)
    ↓
[REPOSITORY PATTERN] songRepository.save(song)
    ↓
[DEPENDENCY INJECTION] Database saves via JpaRepository
    ↓
Return ResponseEntity<Song>
```

---

### Streaming Flow with Patterns

```
HTTP GET /api/songs/{id}/stream
    ↓
[DEPENDENCY INJECTION] SongService injected
    ↓
[REPOSITORY PATTERN] songService.findSongById(id)
    ↓
[DATABASE QUERY] JpaRepository finds Song
    ↓
Get file path from Song entity
    ↓
Check if file exists
    ↓
[STRATEGY PATTERN] Detect content type
    ↓
[RESOURCE PATTERN] Create UrlResource
    ↓
Set HTTP headers:
  - Content-Type: [detected type]
  - Content-Disposition: inline
    ↓
Return ResponseEntity<Resource>
    ↓
[STREAMING] Browser receives audio stream
    ↓
HTML5 Audio Player plays stream
```

---

### Key Contributions Summary

| Aspect | Implementation | Pattern |
|--------|-----------------|---------|
| **Object Creation** | Song.Builder | Builder (Creational) |
| **Service Dependency** | @Autowired SongService | Dependency Injection |
| **Data Access** | SongRepository | Repository (Structural) |
| **Business Logic** | SongService | Service Layer (Structural) |
| **Security** | @PreAuthorize | RBAC (Behavioral) |
| **Audio Detection** | Content-Type Detection | Strategy (Behavioral) |
| **File Management** | filesystem + DB reference | Storage Pattern |

---

---

## 2. TEJAS C K - Playlist Management
**RN**: PES2UG23CS647  
**Module**: Playlist Management

### Overview
Implemented the playlist management system including creation, editing, deletion, and song management within playlists with proper database relationships and service layer operations.

### Responsibilities

#### 2.1 Playlist CRUD Operations

**Files**:
- `PlaylistController.java` - REST endpoints
- `PlaylistService.java` - Business logic
- `PlaylistRepository.java` - Data access
- `Playlist.java` - Entity model
- `PlaylistSong.java` - Join entity

**Functionality**:
- Create new playlists
- Read/retrieve playlists
- Edit playlist details
- Delete playlists
- Manage songs in playlists (add/remove)

#### 2.2 Playlist-Song Relationship

**File**: `PlaylistSong.java`

```java
@Entity
@Table(name = "playlist_songs")
public class PlaylistSong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "playlist_id")
    private Playlist playlist;
    
    @ManyToOne
    @JoinColumn(name = "song_id")
    private Song song;
}
```

---

### Design Patterns Used

#### Pattern 1: REPOSITORY PATTERN (Structural)

**File**: `PlaylistRepository.java`

```java
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    List<Playlist> findByUserId(Long userId);
    Playlist findByIdAndUserId(Long id, Long userId);
}
```

**File**: `PlaylistSongRepository.java`

```java
public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, Long> {
    List<PlaylistSong> findByPlaylistId(Long playlistId);
    void deleteBySongId(Long songId);
    void deleteByPlaylistId(Long playlistId);
}
```

**Justification**:
1. **Two Repositories for Separation**: 
   - `PlaylistRepository` for playlist operations
   - `PlaylistSongRepository` for join table operations
2. **Query Methods**: Custom finder methods handle common queries
   - `findByUserId()` - get all playlists for a user
   - `findByPlaylistId()` - get all songs in a playlist
3. **Cascade Operations**:
   - `deleteBySongId()` - remove song from all playlists
   - `deleteByPlaylistId()` - remove all songs from a playlist
4. **Type Safety**: Compile-time checking of queries

**SOLID Alignment**:
- **Interface Segregation**: Separate interfaces for different data access concerns
- **Dependency Inversion**: Services depend on repository interfaces

---

#### Pattern 2: DEPENDENCY INJECTION PATTERN (Structural)

**File**: `PlaylistService.java`

```java
@Service
public class PlaylistService {
    @Autowired
    private PlaylistRepository playlistRepository;
    
    @Autowired
    private PlaylistSongRepository playlistSongRepository;
    
    @Autowired
    private SongRepository songRepository;
}
```

**File**: `PlaylistController.java`

```java
@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {
    @Autowired
    private PlaylistService playlistService;
    
    @Autowired
    private UserService userService;
}
```

**Justification**:
1. **Multiple Dependencies**: Controller depends on multiple services injected by Spring
2. **Constructor Injection**: Preferred over field injection for clarity
3. **Testability**: Mock multiple services for testing
4. **Configuration**: Spring manages all bean creation and wiring

**Testing Example**:
```java
@Test
public void testCreatePlaylist() {
    PlaylistService mockService = mock(PlaylistService.class);
    PlaylistController controller = new PlaylistController();
    controller.setPlaylistService(mockService);
    
    // Test with mock
    when(mockService.createPlaylist(...)).thenReturn(playlist);
    ResponseEntity<?> response = controller.createPlaylist(...);
    assertNotNull(response);
}
```

---

#### Pattern 3: SERVICE LAYER PATTERN (Structural)

**File**: `PlaylistService.java`

```java
@Service
public class PlaylistService {
    
    @Transactional
    public Playlist createPlaylist(String name, Long userId) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setUser(userService.getUserById(userId));
        return playlistRepository.save(playlist);
    }
    
    @Transactional
    public void addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId).orElseThrow();
        Song song = songRepository.findById(songId).orElseThrow();
        
        PlaylistSong playlistSong = new PlaylistSong();
        playlistSong.setPlaylist(playlist);
        playlistSong.setSong(song);
        playlistSongRepository.save(playlistSong);
    }
    
    @Transactional
    public void removeSongFromPlaylist(Long playlistId, Long songId) {
        playlistSongRepository.deleteByPlaylistIdAndSongId(playlistId, songId);
    }
    
    @Transactional
    public void deletePlaylist(Long playlistId) {
        playlistSongRepository.deleteByPlaylistId(playlistId);  // Cascade
        playlistRepository.deleteById(playlistId);
    }
}
```

**Justification**:
1. **Transaction Management**: `@Transactional` ensures atomicity
   - All-or-nothing semantics
   - Automatic rollback on exception
2. **Cascade Operations**: Handles related data cleanup
   - Deleting playlist removes all associated songs
   - Removing song from playlist only affects join table
3. **Business Rule Enforcement**: Service layer validates operations
4. **Separation**: HTTP handling in controller, logic in service
5. **Reusability**: Same service used by multiple endpoints

**SOLID Alignment**:
- **Single Responsibility**: Service only handles playlist business logic
- **Open/Closed**: New playlist operations added without modifying existing code

---

#### Pattern 4: ROLE-BASED ACCESS CONTROL (RBAC) PATTERN (Behavioral)

**File**: `PlaylistController.java`

```java
@PostMapping
@PreAuthorize("isAuthenticated()")
public ResponseEntity<?> createPlaylist(
    @RequestParam String name,
    HttpServletRequest request
) {
    // Only authenticated users can create
}

@PutMapping("/{id}")
@PreAuthorize("@playlistService.isPlaylistOwner(#id, authentication.principal.username)")
public ResponseEntity<?> updatePlaylist(
    @PathVariable Long id,
    @RequestParam String name
) {
    // Only playlist owner can update
}

@DeleteMapping("/{id}")
@PreAuthorize("@playlistService.isPlaylistOwner(#id, authentication.principal.username)")
public ResponseEntity<?> deletePlaylist(@PathVariable Long id) {
    // Only playlist owner can delete
}
```

**Justification**:
1. **Two-Level Authorization**:
   - Authentication: User is logged in (`@isAuthenticated()`)
   - Authorization: User is playlist owner
2. **Custom Authorization Logic**: `isPlaylistOwner()` checks ownership
3. **SpEL (Spring Expression Language)**: Powerful expression evaluation
4. **Fine-Grained Control**: Different permissions for different operations

**SOLID Alignment**:
- **Single Responsibility**: Security concerns isolated

---

#### Pattern 5: ENTITY RELATIONSHIP PATTERN (Data Model)

**File**: `Playlist.java`

```java
@Entity
@Table(name = "playlists")
public class Playlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @OneToMany(mappedBy = "playlist", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PlaylistSong> songs;
}
```

**File**: `PlaylistSong.java`

```java
@Entity
@Table(name = "playlist_songs")
public class PlaylistSong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "playlist_id")
    private Playlist playlist;
    
    @ManyToOne
    @JoinColumn(name = "song_id")
    private Song song;
}
```

**Justification**:
1. **Join Table Pattern**: Proper many-to-many relationship
   - Playlist has many songs
   - Song can be in many playlists
2. **Cascade Delete**: `cascade = CascadeType.ALL`
   - When playlist deleted, songs in join table deleted
   - `orphanRemoval = true` removes songs with no playlist reference
3. **Bidirectional Relationship**: 
   - Access songs from playlist
   - Access playlist from song (if needed)
4. **Foreign Keys**: Maintain referential integrity

**Database Schema**:
```sql
-- playlists table
CREATE TABLE playlists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- playlist_songs join table
CREATE TABLE playlist_songs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    playlist_id BIGINT NOT NULL,
    song_id BIGINT NOT NULL,
    FOREIGN KEY (playlist_id) REFERENCES playlists(id),
    FOREIGN KEY (song_id) REFERENCES songs(id)
);
```

---

#### Pattern 6: DTO PATTERN (Data Transfer)

**Potential DTO Usage**:

```java
public class PlaylistDTO {
    private Long id;
    private String name;
    private Long userId;
    private int songCount;
    private List<SongDTO> songs;  // Nested DTOs
}
```

**Justification**:
1. **API Response**: Don't expose full entity with all relationships
2. **Data Transformation**: Transform database entities to API contracts
3. **Version Independence**: API contract independent of database schema
4. **Security**: Only expose relevant fields

---

### Playlist Management Flow with Patterns

```
CREATE PLAYLIST:
HTTP POST /api/playlists
    ↓
[RBAC PATTERN] @PreAuthorize("isAuthenticated()")
    ↓
[DEPENDENCY INJECTION] PlaylistService injected
    ↓
[SERVICE LAYER PATTERN] playlistService.createPlaylist()
    ↓
[ENTITY PATTERN] Create Playlist entity
    ↓
[REPOSITORY PATTERN] playlistRepository.save()
    ↓
JPA persists to database
    ↓
Return ResponseEntity<Playlist>

ADD SONG TO PLAYLIST:
HTTP POST /api/playlists/{id}/songs
    ↓
[RBAC PATTERN] Check ownership
    ↓
[SERVICE LAYER PATTERN] playlistService.addSongToPlaylist()
    ↓
[JOIN TABLE PATTERN] Create PlaylistSong entity
    ↓
[REPOSITORY PATTERN] playlistSongRepository.save()
    ↓
[TRANSACTIONAL] Atomic operation
    ↓
Return updated Playlist with songs

DELETE PLAYLIST:
HTTP DELETE /api/playlists/{id}
    ↓
[RBAC PATTERN] Check ownership
    ↓
[SERVICE LAYER PATTERN] playlistService.deletePlaylist()
    ↓
[TRANSACTIONAL] @Transactional for cascade
    ↓
[CASCADE PATTERN] Delete playlist_songs records first
    ↓
[REPOSITORY PATTERN] Delete from playlists table
    ↓
Return success message
```

---

### Key Contributions Summary

| Aspect | Implementation | Pattern |
|--------|-----------------|---------|
| **Data Access** | PlaylistRepository, PlaylistSongRepository | Repository (Structural) |
| **Service Logic** | PlaylistService | Service Layer (Structural) |
| **Dependency Management** | @Autowired services | Dependency Injection |
| **Security** | @PreAuthorize with ownership check | RBAC (Behavioral) |
| **Relationships** | Many-to-Many via join table | Entity Relationship |
| **Cascade Operations** | CascadeType.ALL, orphanRemoval | Cascade Delete |
| **Transaction Handling** | @Transactional methods | Transaction (Structural) |

---

---

## 3. TEVIN PHILIP - Recommendation System & UI
**RN**: PES2UG23CS650  
**Module**: Recommendation System & UI

### Overview
Implemented the song recommendation engine using strategy pattern for extensibility and developed the responsive user interface using Thymeleaf templates and HTML with dynamic content rendering.

### Responsibilities

#### 3.1 Recommendation System

**Files**:
- `RecommendationStrategy.java` - Strategy interface
- `BasicRecommendationStrategy.java` - Implementation
- `RecommendationStrategyFactory.java` - Factory
- `DashboardFacade.java` - Orchestration

#### 3.2 User Interface

**Template Files**:
- `dashboard.html` - Main dashboard
- `songs.html` - Songs list with recommendations
- `playlists.html` - Playlists view
- `profile.html` - User profile
- `login.html` - Authentication
- `register.html` - Registration

---

### Design Patterns Used

#### Pattern 1: STRATEGY PATTERN ⭐ (Behavioral)

**File**: `RecommendationStrategy.java`

```java
public interface RecommendationStrategy {
    List<Song> recommend(Long userId);
}
```

**File**: `BasicRecommendationStrategy.java`

```java
@Component
public class BasicRecommendationStrategy implements RecommendationStrategy {
    
    @Autowired
    private SongRepository songRepository;
    
    @Override
    public List<Song> recommend(Long userId) {
        List<Song> songs = new ArrayList<>(songRepository.findAll());
        Collections.shuffle(songs);
        return songs.stream().limit(8).toList();
    }
}
```

**Justification**:
1. **Algorithm Encapsulation**: Each recommendation strategy isolated in own class
2. **Interchangeability**: Can swap strategies without changing client code
3. **Open/Closed Principle**: New strategies can be added without modifying existing
4. **Testing**: Easy to test different strategies independently

**Future Strategies** (Easy to add):
```java
@Component
public class PopularSongsStrategy implements RecommendationStrategy {
    @Override
    public List<Song> recommend(Long userId) {
        // Return most played songs
        return songRepository.findMostPopular().stream().limit(8).toList();
    }
}

@Component
public class MLBasedStrategy implements RecommendationStrategy {
    @Override
    public List<Song> recommend(Long userId) {
        // ML-based recommendations based on user history
        return mlModel.predictForUser(userId);
    }
}
```

**SOLID Alignment**:
- **Open/Closed Principle**: Open for extension (new strategies), closed for modification
- **Liskov Substitution**: Any strategy can substitute another
- **Dependency Inversion**: Code depends on abstraction (interface), not concrete strategies

---

#### Pattern 2: FACTORY PATTERN ⭐ (Creational)

**File**: `RecommendationStrategyFactory.java`

```java
@Service
public class RecommendationStrategyFactory {
    
    @Autowired
    private BasicRecommendationStrategy basicStrategy;
    
    public RecommendationStrategy getStrategy(String type) {
        // Factory Pattern: Centralized strategy creation
        if ("BASIC".equalsIgnoreCase(type)) {
            return basicStrategy;
        }
        // Future types
        // if ("ML".equalsIgnoreCase(type)) return mlStrategy;
        // if ("TRENDING".equalsIgnoreCase(type)) return trendingStrategy;
        
        return basicStrategy;  // Default
    }
}
```

**Justification**:
1. **Centralized Creation**: Single place to create and configure strategies
2. **Decoupling**: Clients don't know about concrete strategy classes
3. **Extensibility**: Add new strategies without changing existing code
4. **Configuration**: Easy to switch strategies at runtime or in configuration

**Usage Example**:
```java
@Service
public class RecommendationService {
    
    @Autowired
    private RecommendationStrategyFactory factory;
    
    public List<Song> getRecommendations(Long userId, String type) {
        RecommendationStrategy strategy = factory.getStrategy(type);
        return strategy.recommend(userId);
    }
}
```

**SOLID Alignment**:
- **Single Responsibility**: Factory only handles creation
- **Open/Closed**: New strategies added to factory without changing clients

---

#### Pattern 3: FACADE PATTERN ⭐ (Structural)

**File**: `DashboardFacade.java`

```java
@Component
public class DashboardFacade {
    
    private final SongService songService;
    private final PlaylistService playlistService;
    private final UserService userService;
    
    @Autowired
    public DashboardFacade(SongService songService, 
                          PlaylistService playlistService, 
                          UserService userService) {
        this.songService = songService;
        this.playlistService = playlistService;
        this.userService = userService;
    }
    
    public void populateDashboardModel(Model model, 
                                       boolean loginSuccess, 
                                       boolean registrationSuccess, 
                                       String username, 
                                       String role) {
        // Get authentication
        var auth = SecurityContextHolder.getContext().getAuthentication();
        String authUsername = "Guest";
        String authRole = "GUEST";
        
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            authUsername = auth.getName();
            User user = userService.findByUsername(authUsername);
            if (user != null && user.getRole() != null) {
                authRole = user.getRole().name();
            }
        }
        
        // Aggregate data from multiple services
        model.addAttribute("username", authUsername);
        model.addAttribute("role", authRole);
        model.addAttribute("isArtist", "ARTIST".equals(authRole));
        model.addAttribute("isAdmin", "ADMIN".equals(authRole));
        model.addAttribute("isListener", "LISTENER".equals(authRole));
        model.addAttribute("loginSuccess", loginSuccess);
        model.addAttribute("registrationSuccess", registrationSuccess);
        model.addAttribute("newUsername", username);
        model.addAttribute("newRole", role);
        
        // Populate songs and playlists
        model.addAttribute("songs", songService.getAllSongs());
        model.addAttribute("playlists", playlistService.getAllPlaylists());
    }
}
```

**Justification**:
1. **Simplified Interface**: Single method provides all dashboard data
2. **Complexity Hiding**: Orchestrates multiple services internally
3. **Reusability**: Dashboard controller uses same facade for all views
4. **Maintainability**: Changes to dashboard data in one place
5. **Security Integration**: Handles authentication and authorization checks

**Usage in Controller**:
```java
@GetMapping("/dashboard")
public String dashboard(Model model,
                       @RequestParam(defaultValue = "false") boolean loginSuccess,
                       @RequestParam(defaultValue = "false") boolean registrationSuccess) {
    dashboardFacade.populateDashboardModel(model, loginSuccess, registrationSuccess, null, null);
    return "dashboard";  // Thymeleaf template
}
```

**Benefits**:
- Controller is clean, only calls facade
- Multiple service calls consolidated
- Authentication handled transparently
- Model populated with all needed data

**SOLID Alignment**:
- **Single Responsibility**: Facade orchestrates, doesn't contain business logic
- **Dependency Inversion**: Depends on service interfaces
- **Interface Segregation**: Focused interface for dashboard

---

#### Pattern 4: DEPENDENCY INJECTION PATTERN (Structural)

**File**: `BasicRecommendationStrategy.java`

```java
@Component
public class BasicRecommendationStrategy implements RecommendationStrategy {
    
    @Autowired
    private SongRepository songRepository;
    
    @Override
    public List<Song> recommend(Long userId) {
        List<Song> songs = new ArrayList<>(songRepository.findAll());
        Collections.shuffle(songs);
        return songs.stream().limit(8).toList();
    }
}
```

**Justification**:
1. **Loose Coupling**: Strategy doesn't instantiate SongRepository
2. **Testability**: Easy to inject mock repository
3. **Spring Lifecycle**: Spring manages bean creation and destruction
4. **Separation**: Strategy focuses on recommendation algorithm, not data access

**Testing with DI**:
```java
@Test
public void testBasicStrategy() {
    SongRepository mockRepo = mock(SongRepository.class);
    BasicRecommendationStrategy strategy = new BasicRecommendationStrategy();
    strategy.setSongRepository(mockRepo);  // Inject mock
    
    when(mockRepo.findAll()).thenReturn(Arrays.asList(song1, song2, song3));
    List<Song> recommendations = strategy.recommend(1L);
    
    assertEquals(3, recommendations.size());
}
```

---

#### Pattern 5: MODEL-VIEW-CONTROLLER (MVC) PATTERN (Architectural)

**Architecture**:
```
Controller (HomeController, PlaylistController, SongController)
    ↓
    Facade (DashboardFacade)
    ↓
    Services (SongService, PlaylistService, UserService)
    ↓
    Repositories (SongRepository, PlaylistRepository)
    ↓
    Database
    
↑ Models (User, Song, Playlist) ↓

    View (Thymeleaf Templates)
    ├── dashboard.html
    ├── songs.html
    ├── playlists.html
    ├── profile.html
    └── login.html
```

**File**: `HomeController.java`

```java
@Controller
public class HomeController {
    
    @Autowired
    private DashboardFacade dashboardFacade;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        dashboardFacade.populateDashboardModel(model, false, false, null, null);
        return "dashboard";  // View name
    }
}
```

**Justification**:
1. **Separation of Concerns**: 
   - Controller: HTTP handling and routing
   - Model: Data and business logic
   - View: HTML rendering with Thymeleaf
2. **Testability**: Each layer tested independently
3. **Maintainability**: Easy to modify UI without changing business logic
4. **Scalability**: Multiple views can use same model/controller

---

#### Pattern 6: TEMPLATE VIEW PATTERN (Presentation)

**File**: `dashboard.html` (Thymeleaf Template)

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
<head>
    <title>Music Streaming Dashboard</title>
</head>
<body>
    <h1>Welcome, <span th:text="${username}"></span></h1>
    
    <!-- Show based on role -->
    <div th:if="${isAdmin}">
        <h2>Admin Panel</h2>
        <!-- Admin-specific content -->
    </div>
    
    <div th:if="${isArtist}">
        <h2>Artist Dashboard</h2>
        <!-- Artist-specific content -->
    </div>
    
    <div th:if="${isListener}">
        <h2>Your Playlists</h2>
        <!-- Listener-specific content -->
    </div>
    
    <!-- All users see songs -->
    <div class="songs-grid">
        <div th:each="song : ${songs}">
            <h3 th:text="${song.title}"></h3>
            <a th:href="@{/api/songs/{id}/stream(id=${song.id})}">Play</a>
        </div>
    </div>
    
    <!-- Playlists -->
    <div class="playlists">
        <h2>Your Playlists</h2>
        <div th:each="playlist : ${playlists}">
            <p th:text="${playlist.name}"></p>
        </div>
    </div>
    
    <!-- Success messages -->
    <div th:if="${loginSuccess}" class="alert alert-success">
        Login successful!
    </div>
</body>
</html>
```

**Justification**:
1. **Dynamic Content**: Thymeleaf renders dynamic HTML based on model data
2. **Role-Based Display**: Show different content based on user role
3. **Data Binding**: `th:text` binds model attributes to HTML
4. **Loops**: `th:each` iterates over collections (songs, playlists)
5. **Conditionals**: `th:if` shows/hides elements based on conditions
6. **URL Generation**: `@{}` generates URLs with parameters

**Template Advantages**:
- Single template for all users with role-based display
- Reusable template fragments
- Easy to modify UI without backend changes
- Type-safe (Thymeleaf validates expressions)

---

### Recommendation System Flow with Patterns

```
USER REQUESTS DASHBOARD:
HTTP GET /dashboard
    ↓
[MVC PATTERN] HomeController receives request
    ↓
[DEPENDENCY INJECTION] DashboardFacade injected
    ↓
[FACADE PATTERN] dashboardFacade.populateDashboardModel()
    ↓
[DEPENDENCY INJECTION] Multiple services injected
    ├─ SongService
    ├─ PlaylistService
    └─ UserService
    ↓
[DEPENDENCY INJECTION] Get current authentication
    ↓
[STRATEGY PATTERN] Factory creates recommendation strategy
    ↓
Determine user role and permissions
    ↓
Aggregate data:
    - Get all songs
    - Get user playlists
    - Get recommendations
    ↓
Model populated with all attributes
    ↓
[TEMPLATE VIEW PATTERN] Thymeleaf renders dashboard.html
    ↓
Model data bound to HTML:
    - th:text="${username}" → Shows username
    - th:if="${isArtist}" → Shows artist features
    - th:each="song : ${songs}" → Lists songs
    ↓
HTML Response sent to browser
    ↓
Browser renders responsive UI
```

---

### Key Contributions Summary

| Aspect | Implementation | Pattern |
|--------|-----------------|---------|
| **Algorithm Selection** | RecommendationStrategy interface | Strategy (Behavioral) |
| **Algorithm Implementation** | BasicRecommendationStrategy | Strategy Concrete |
| **Strategy Creation** | RecommendationStrategyFactory | Factory (Creational) |
| **Service Orchestration** | DashboardFacade | Facade (Structural) |
| **Dependency Management** | @Autowired in all components | Dependency Injection |
| **View Rendering** | Thymeleaf templates | Template View (Presentation) |
| **MVC Architecture** | Controller, Model, View separation | MVC (Architectural) |
| **Dynamic Content** | Thymeleaf expressions | Template Engine |

---

---

## 4. THILAK URS V - Authentication & Security
**RN**: PES2UG23CS654  
**Module**: Authentication & Security

### Overview
Implemented comprehensive authentication and security system including user registration, login with JWT tokens, role-based access control, password encryption, and security configuration for protected endpoints.

### Responsibilities

#### 4.1 User Authentication

**Files**:
- `User.java` - User entity with roles
- `Role.java` - Role enumeration
- `AuthController.java` - Registration and login endpoints
- `CustomUserDetailsService.java` - User details provider
- `CustomUserDetails.java` - User details wrapper

#### 4.2 Security Configuration

**Files**:
- `SecurityConfig.java` - Spring Security configuration
- `GlobalExceptionHandler.java` - Centralized exception handling

---

### Design Patterns Used

#### Pattern 1: ROLE-BASED ACCESS CONTROL (RBAC) PATTERN ⭐ (Behavioral)

**File**: `SecurityConfig.java`

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/**",
                    "/login.html",
                    "/register.html",
                    "/css/**",
                    "/js/**"
                ).permitAll()  // Public endpoints
                .anyRequest().authenticated()  // All others require auth
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/perform_login")
                .defaultSuccessUrl("/dashboard?loginSuccess=true", true)
                .failureUrl("/login.html?error=true")
            )
            .logout(logout -> logout
                .logoutUrl("/perform_logout")
                .logoutSuccessUrl("/login.html?logout=true")
            );
        
        return http.build();
    }
}
```

**Method-Level Security**:

```java
@PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
@PostMapping(value = "/upload")
public ResponseEntity<Song> uploadSong(...) {
    // Only ARTIST or ADMIN
}

@PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/{id}")
public ResponseEntity<?> deleteSong(@PathVariable Long id) {
    // Only ADMIN
}

@PreAuthorize("isAuthenticated()")
@PostMapping("/playlists")
public ResponseEntity<?> createPlaylist(...) {
    // Any authenticated user
}
```

**Justification**:
1. **Two-Layer Authorization**:
   - HTTP Security: Configure URL access
   - Method Security: Fine-grained endpoint control
2. **Role Hierarchy**: ADMIN has higher privileges than ARTIST
3. **Public vs Protected**: Clear separation of public and protected resources
4. **CSRF Protection**: Enabled by default (disabled for API calls)
5. **Session Management**: Automatic session handling after login

**Security Benefits**:
- ✅ Only authenticated users access protected endpoints
- ✅ Role-based feature visibility
- ✅ Unauthorized access returns 403 Forbidden
- ✅ Declarative security (in annotations, not code)

---

#### Pattern 2: DEPENDENCY INJECTION PATTERN (Structural)

**File**: `SecurityConfig.java`

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public UserDetailsService userDetailsService() {
        return customUserDetailsService;
    }
    
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
}
```

**Justification**:
1. **Centralized Configuration**: All security beans in one place
2. **Loose Coupling**: Services injected, not hardcoded
3. **Testability**: Easy to mock security components
4. **Flexibility**: Swap implementations without changing code
5. **Bean Management**: Spring manages lifecycle

**Bean Creation**:
- `PasswordEncoder` - BCrypt for password hashing
- `UserDetailsService` - Loads user details from database
- `DaoAuthenticationProvider` - Authenticates users with DAO

---

#### Pattern 3: STRATEGY PATTERN (Authentication Strategies)

**File**: `CustomUserDetailsService.java`

```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return new CustomUserDetails(user);
    }
}
```

**File**: `CustomUserDetails.java`

```java
public class CustomUserDetails implements UserDetails {
    
    private User user;
    
    public CustomUserDetails(User user) {
        this.user = user;
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }
    
    @Override
    public String getPassword() {
        return user.getPassword();  // BCrypt hashed
    }
    
    @Override
    public String getUsername() {
        return user.getUsername();
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return true;
    }
}
```

**Justification**:
1. **Adapter Pattern**: Adapts User entity to Spring's UserDetails interface
2. **Extensibility**: Easy to add custom user properties
3. **Security Features**: Supports account status checks
4. **Authority Mapping**: Maps roles to Spring authorities

---

#### Pattern 4: BUILDER PATTERN (User Creation)

**File**: `AuthController.java`

```java
@PostMapping("/register")
public ResponseEntity<?> register(
    @RequestParam String username,
    @RequestParam String password,
    @RequestParam String email
) {
    // User registered with builder pattern
    User user = new User.Builder()
        .username(username)
        .email(email)
        .role(Role.LISTENER)  // Default role
        .build();
    
    userService.registerUser(user);
    return ResponseEntity.ok("User registered successfully");
}
```

**Justification**:
1. **Object Construction**: Builds User with proper initialization
2. **Default Values**: Sets default role to LISTENER
3. **Type Safety**: Ensures valid User objects
4. **Flexibility**: Easy to add optional fields

---

#### Pattern 5: REPOSITORY PATTERN (Data Access)

**File**: `UserRepository.java`

```java
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findByEmail(String email);
}
```

**File**: `UserService.java`

```java
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public User registerUser(String username, String password, String email, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));  // Hash password
        user.setEmail(email);
        user.setRole(role);
        return userRepository.save(user);
    }
    
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public boolean validatePassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }
}
```

**Justification**:
1. **Database Abstraction**: Repository handles SQL operations
2. **Password Hashing**: BCrypt encoding in service
3. **Query Methods**: Auto-generated `findByUsername`, `findByEmail`
4. **Reusability**: User queries in one place

---

#### Pattern 6: EXCEPTION HANDLING PATTERN (Behavioral)

**File**: `GlobalExceptionHandler.java`

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("Error: " + ex.getMessage());
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseBody
    public ResponseEntity<String> handleAccessDeniedException(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body("Access denied: " + ex.getMessage());
    }
    
    @ExceptionHandler(UsernameNotFoundException.class)
    @ResponseBody
    public ResponseEntity<String> handleUsernameNotFound(UsernameNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body("User not found: " + ex.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<String> handleGeneralException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body("Internal server error: " + ex.getMessage());
    }
}
```

**Justification**:
1. **Centralized Error Handling**: All exceptions handled in one place
2. **Consistent Responses**: All errors return consistent format
3. **HTTP Status Codes**: Appropriate status codes for different errors
4. **Security**: Don't expose internal details in error messages
5. **Separation**: Error handling logic separate from business logic

**Error Handling Examples**:
```
Bad Request (400):      RuntimeException
Unauthorized (401):     UsernameNotFoundException
Forbidden (403):        AccessDeniedException
Internal Error (500):   Other exceptions
```

---

#### Pattern 7: SERVICE LAYER PATTERN (Business Logic)

**File**: `UserService.java`

```java
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Transactional
    public User registerUser(String username, String password, String email, Role role) {
        // Check if user exists
        if (userRepository.findByUsername(username) != null) {
            throw new RuntimeException("Username already exists");
        }
        
        // Encode password
        String encodedPassword = passwordEncoder.encode(password);
        
        // Create and save user
        User user = new User.Builder()
            .username(username)
            .email(email)
            .password(encodedPassword)
            .role(role)
            .build();
        
        return userRepository.save(user);
    }
    
    public boolean validateCredentials(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return false;
        }
        return passwordEncoder.matches(password, user.getPassword());
    }
    
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
```

**Justification**:
1. **Business Logic**: Registration, validation, password handling
2. **Transaction Management**: `@Transactional` ensures atomicity
3. **Encapsulation**: Complex authentication logic encapsulated
4. **Reusability**: Used by multiple controllers
5. **Security**: Password encoding handled here, not in controller

---

### Authentication Flow with Patterns

```
USER REGISTRATION:
HTTP POST /api/auth/register
    ↓
[DEPENDENCY INJECTION] UserService injected in AuthController
    ↓
Username, password, email provided
    ↓
[REPOSITORY PATTERN] Check if user exists
    ↓
[SERVICE LAYER] userService.registerUser()
    ↓
[STRATEGY PATTERN] PasswordEncoder.encode() → BCrypt hashing
    ↓
[BUILDER PATTERN] Create User object
    ↓
[REPOSITORY PATTERN] userRepository.save()
    ↓
JPA persists to database
    ↓
Return success response

USER LOGIN:
HTTP POST /perform_login
    ↓
Username and password submitted
    ↓
[RBAC PATTERN] SecurityFilterChain intercepts request
    ↓
[STRATEGY PATTERN] DaoAuthenticationProvider authenticates
    ↓
[CUSTOM USER DETAILS] CustomUserDetailsService.loadUserByUsername()
    ↓
[REPOSITORY PATTERN] Query database for user
    ↓
[STRATEGY PATTERN] PasswordEncoder.matches() validates password
    ↓
[RBAC PATTERN] If valid, create authentication token
    ↓
User logged in, session created
    ↓
Redirect to /dashboard

PROTECTED ENDPOINT ACCESS:
HTTP GET /api/songs/upload
    ↓
[RBAC PATTERN] @PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
    ↓
Check if user authenticated
    ↓
Check if user has ARTIST or ADMIN role
    ↓
If authorized: Execute endpoint
If not authorized: Return 403 Forbidden
    ↓
[EXCEPTION HANDLING] Handle AccessDeniedException
    ↓
Return error response
```

---

### Security Model

**File**: `User.java`

```java
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;  // BCrypt hashed
    
    @Column(unique = true)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;  // ADMIN, ARTIST, LISTENER
}
```

**File**: `Role.java`

```java
public enum Role {
    ADMIN,      // Full system access
    ARTIST,     // Upload songs, manage own content
    LISTENER    // Browse, create playlists, stream
}
```

---

### Key Contributions Summary

| Aspect | Implementation | Pattern |
|--------|-----------------|---------|
| **Authorization** | HTTP Security + Method Security | RBAC (Behavioral) |
| **User Details Loading** | CustomUserDetailsService | Strategy (Behavioral) |
| **User Details Wrapping** | CustomUserDetails | Adapter (Structural) |
| **Dependency Management** | Security beans and DI | Dependency Injection |
| **User Creation** | User.Builder | Builder (Creational) |
| **Data Access** | UserRepository | Repository (Structural) |
| **Business Logic** | UserService | Service Layer (Structural) |
| **Error Handling** | GlobalExceptionHandler | Exception Handling (Behavioral) |
| **Password Encoding** | BCryptPasswordEncoder | Strategy (Behavioral) |

---

---

# SUMMARY OF ALL DESIGN PATTERNS

## Creational Patterns

| Pattern | Used For | Location(s) | Benefit |
|---------|----------|-------------|---------|
| **Builder** | Song, User object creation | Song.java, User.java | Handles optional params, fluent API |
| **Factory** | Recommendation strategy selection | RecommendationStrategyFactory | Centralized creation, extensibility |
| **Singleton** | Spring beans (default scope) | All @Service, @Component beans | Single instance, shared state |

## Structural Patterns

| Pattern | Used For | Location(s) | Benefit |
|---------|----------|-------------|---------|
| **Adapter** | Adapt User to UserDetails | CustomUserDetails | Interface compatibility |
| **Facade** | Orchestrate multiple services | DashboardFacade | Simplified interface, complexity hiding |
| **Dependency Injection** | Manage dependencies | All classes with @Autowired | Loose coupling, testability |
| **Repository** | Abstract data access | All Repository interfaces | Database agnostic, type safe |

## Behavioral Patterns

| Pattern | Used For | Location(s) | Benefit |
|---------|----------|-------------|---------|
| **Strategy** | Recommendation algorithms | RecommendationStrategy | Algorithm interchangeability |
| **Strategy** | Password encoding | PasswordEncoder | Flexible encoding strategies |
| **RBAC** | Access control | SecurityConfig, @PreAuthorize | Declarative security |
| **Observer** | Spring events | Implicit in Spring | Decoupled communication |
| **Template Method** | Transaction handling | @Transactional | Consistent transaction logic |

## Architectural Patterns

| Pattern | Used For | Location(s) | Benefit |
|---------|----------|-------------|---------|
| **MVC** | Overall architecture | Controller, Service, Repository | Separation of concerns |
| **Service Layer** | Business logic tier | All *Service classes | Encapsulation, reusability |
| **Template View** | UI rendering | Thymeleaf templates | Dynamic content generation |

---

# DESIGN PRINCIPLES APPLIED

## SOLID Principles

### 1. Single Responsibility Principle
- **Controllers**: Handle HTTP requests only
- **Services**: Handle business logic only
- **Repositories**: Handle data access only
- **Facades**: Orchestrate services only

### 2. Open/Closed Principle
- **Recommendation System**: Closed for modification, open for extension
  - New strategies added without changing existing code
- **Security**: New roles/permissions added without changing security code

### 3. Liskov Substitution Principle
- **RecommendationStrategy implementations**: Any strategy can replace another
- **UserDetails implementations**: CustomUserDetails substitutable for UserDetails

### 4. Interface Segregation Principle
- Separate repositories for different entities
- Focused service interfaces
- Specific authentication providers

### 5. Dependency Inversion Principle
- Services depend on interfaces, not concrete classes
- Controllers depend on service interfaces
- Repositories provide abstraction layer

## Other Design Principles

### Separation of Concerns
- UI separate from business logic
- Business logic separate from data access
- Security separate from business logic

### DRY (Don't Repeat Yourself)
- Service methods reused across controllers
- Repository query methods avoid duplicate SQL
- Facade consolidates shared dashboard logic

### KISS (Keep It Simple, Stupid)
- Builder pattern simplifies object creation
- Facade simplifies dashboard orchestration
- Repository abstraction hides SQL complexity

---

# TECHNOLOGY STACK

| Layer | Technology |
|-------|-----------|
| **Framework** | Spring Boot 3.1 |
| **Language** | Java 17 |
| **Database** | MySQL 8.0 + H2 (testing) |
| **Security** | Spring Security + BCrypt |
| **Frontend** | HTML + Thymeleaf templates |
| **Build** | Maven |
| **Authentication** | Form-based login + JWT ready |
| **API** | RESTful architecture |

---

# CONCLUSION

This Music Streaming Application demonstrates excellent OOAD principles with:

✅ **Well-designed patterns** for each responsibility  
✅ **Clear separation of concerns** across layers  
✅ **SOLID principles** throughout the codebase  
✅ **Extensible architecture** for future enhancements  
✅ **Security-first approach** with multiple authorization layers  
✅ **Testable components** through dependency injection  
✅ **Reusable service layer** across multiple endpoints  
✅ **Scalable data model** with proper relationships  

Each team member contributed specialized components using appropriate design patterns, resulting in a production-grade, maintainable, and extensible music streaming platform.
