<!--firebender-plan
name: Advanced IT Dictionary Features
overview: Add splash screen with custom logo, text-to-speech pronunciation, favorites, search history, word of the day, dark mode, phonetic spelling, cross-references, and offline indicator
todos:
  - id: splash-activity
    content: "Create SplashActivity with custom logo animation"
  - id: tts-service
    content: "Add Text-to-Speech service and pronunciation"
  - id: phonetic-data
    content: "Add phonetic spelling to database and JSON"
  - id: favorites-system
    content: "Create Favorites system with Room entity"
  - id: search-history
    content: "Create Search History entity and DAO"
  - id: word-of-day
    content: "Implement Word of the Day with notifications"
  - id: cross-references
    content: "Add Cross-References between related terms"
  - id: dark-mode
    content: "Implement Dark Mode DayNight theme"
  - id: offline-indicator
    content: "Add Offline/Online connectivity indicator"
  - id: shimmer-effects
    content: "Add shimmer loading effects"
  - id: update-json-phonetics
    content: "Update JSON data with phonetics for top terms"
  - id: add-dependencies
    content: "Add new dependencies (WorkManager, Shimmer)"
-->

# Advanced IT Dictionary Feature Enhancement

## Features Overview

```mermaid
flowchart TD
    subgraph Splash["Splash Screen"]
        A[Custom Logo Animation] --> B[JSON Import Progress]
        B --> C[Main Activity]
    end
    
    subgraph CoreFeatures["Core Features"]
        D[Text-to-Speech] --> E[Built-in Android TTS]
        F[Phonetic Spelling] --> G[IPA Notation Display]
        H[Cross-References] --> I[Related Terms Links]
    end
    
    subgraph UserFeatures["User Features"]
        J[Favorites] --> K[Room Entity + DAO]
        L[Search History] --> M[Timestamped Queries]
        N[Word of Day] --> O[Daily Notification]
    end
    
    subgraph UX["UX Enhancements"]
        P[Dark Mode] --> Q[DayNight Theme]
        R[Offline Indicator] --> S[Connectivity Check]
    end
    
    C --> CoreFeatures
    C --> UserFeatures
    C --> UX
```

## Phase 1: Splash Screen with Custom Logo

### 1.1 Create Splash Theme and Activity
**File:** `app/src/main/res/values/themes.xml`
- Create `Theme.ITDictionary.Splash` with window background
- Full-screen immersive experience

**New File:** `app/src/main/java/.../SplashActivity.java`
- Displays animated logo
- Shows import progress bar during first launch
- Auto-navigates to MainActivity after 2-3 seconds (or when import completes)
- Uses `SharedPreferences` to track if first launch

**New Files:** 
- `app/src/main/res/drawable/logo_it_dictionary.xml` - Vector logo with book + code brackets
- `app/src/main/res/layout/activity_splash.xml` - Splash layout with logo and progress
- `app/src/main/res/anim/logo_animation.xml` - Scale/fade animation

**Update:** `app/src/main/AndroidManifest.xml` - Set SplashActivity as LAUNCHER

## Phase 2: Text-to-Speech (TTS) Pronunciation

### 2.1 Add TTS Service
**New File:** `app/src/main/java/.../service/TextToSpeechService.java`
- Wrapper around Android's `TextToSpeech` class
- Initialize TTS engine with US English locale
- Speak term names with `TextToSpeech.QUEUE_FLUSH`
- Handle TTS initialization errors gracefully

### 2.2 Update Entity with Phonetic Spelling
**Update:** `app/src/main/java/.../data/entity/TermEntity.java`
- Add field: `phoneticSpelling` (String) - IPA notation like "/ˈeɪ.piː.aɪ/"
- Add field: `audioUrl` (optional for future cloud TTS)
- Update constructor and getters

### 2.3 Update JSON Data with Phonetics
**Update:** `app/src/main/assets/it_terms.json`
- Add phonetic field to each term:
```json
{
  "term": "API",
  "phonetic": "/ˈeɪ.piː.aɪ/",
  "definition": "...",
  "category": "..."
}
```
- Generate phonetics for top 100 most common terms

### 2.4 Add TTS Button to UI
**Update:** `app/src/main/res/layout/item_term.xml`
- Add speaker icon button next to term name
- Add TextView for phonetic spelling display

**Update:** `app/src/main/res/layout/bottom_sheet_term_detail.xml`
- Large TTS play button
- Phonetic spelling prominently displayed

## Phase 3: Favorites/Bookmarks System

### 3.1 Database Schema Extension
**Update:** `AppDatabase.java` - Add `FavoriteEntity` to entities array
**New File:** `app/src/main/java/.../data/entity/FavoriteEntity.java`
```java
@Entity(tableName = "favorites",
        foreignKeys = @ForeignKey(
            entity = TermEntity.class,
            parentColumns = "id",
            childColumns = "termId",
            onDelete = CASCADE),
        indices = {@Index("termId")})
public class FavoriteEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int termId;
    private long timestamp;
}
```

**New Methods in TermDao:**
- `getFavoriteTerms()` - Returns favorite terms joined with dictionary
- `addFavorite(int termId)`
- `removeFavorite(int termId)`
- `isFavorite(int termId)`

### 3.2 Favorites UI
**New Menu:** `app/src/main/res/menu/menu_main.xml`
- Favorites menu item
- View toggle between All/Favorites

**Update:** `MainActivity.java`
- Toggle between all terms and favorites view
- Heart icon on term cards to favorite/unfavorite

## Phase 4: Search History

### 4.1 History Entity and DAO
**New File:** `app/src/main/java/.../data/entity/SearchHistoryEntity.java`
```java
@Entity(tableName = "search_history")
public class SearchHistoryEntity {
    @PrimaryKey
    private String query;
    private long timestamp;
    private int resultCount;
}
```

**New File:** `app/src/main/java/.../data/dao/SearchHistoryDao.java`
- `getRecentSearches(int limit)` - Last 10-20 searches
- `saveSearch(String query, int count)`
- `clearHistory()`
- `deleteOldEntries(long olderThan)`

### 4.2 History UI in Search
**Update:** `app/src/main/res/layout/activity_main.xml`
- Add RecyclerView below SearchView for suggestions
- Show recent searches when search is focused but empty
- Show suggestions as user types (autocomplete)

## Phase 5: Word of the Day

### 5.1 Word of Day System
**New File:** `app/src/main/java/.../service/WordOfTheDayService.java`
- Selects random term from database daily
- Uses `WorkManager` for daily background task
- Stores current WOD in `SharedPreferences`

**New File:** `app/src/main/java/.../notification/NotificationHelper.java`
- Creates Android notification channel
- Shows WOD notification at user-configured time (default 9 AM)
- Deep link to term detail

### 5.2 WOD UI Widget
**New Layout:** `app/src/main/res/layout/widget_word_of_day.xml`
- Home screen widget option (optional)
- Shows term + brief definition
- Tap to open app

## Phase 6: Cross-References (Related Terms)

### 6.1 Cross-Reference System
**New File:** `app/src/main/java/.../data/entity/CrossReferenceEntity.java`
```java
@Entity(tableName = "cross_references",
        primaryKeys = {"termId", "relatedTermId"})
public class CrossReferenceEntity {
    private int termId;
    private int relatedTermId;
    private String relationship; // e.g., "see also", "synonym", "antonym"
}
```

**New Methods in TermDao:**
- `getRelatedTerms(int termId)` - Get cross-referenced terms
- Auto-detect related terms during JSON import (same category = related)

### 6.2 Cross-Reference UI
**Update:** `bottom_sheet_term_detail.xml`
- "Related Terms" section with clickable chips
- Clicking related term opens its detail view
- Visual graph of term relationships (optional)

## Phase 7: Dark Mode Support

### 7.1 DayNight Theme
**Update:** `app/src/main/res/values/themes.xml`
- Use `Theme.MaterialComponents.DayNight` as parent
- Define color attributes for both light/dark

**New File:** `app/src/main/res/values-night/colors.xml`
- Dark mode color variants
- Purple accent maintained, backgrounds go dark

### 7.2 Theme Switcher
**New Menu Item:** Settings with theme toggle
- Follow System / Light / Dark options
- Uses `AppCompatDelegate.setDefaultNightMode()`
- Saves preference to `SharedPreferences`

## Phase 8: Offline Indicator

### 8.1 Connectivity Monitor
**New File:** `app/src/main/java/.../util/ConnectivityMonitor.java`
- Observes network state using `ConnectivityManager`
- Posts LiveData<Boolean> for online/offline status

### 8.2 Offline UI Badge
**Update:** `activity_main.xml`
- Small indicator in toolbar showing "Offline Mode" when no connection
- Green dot when online, gray when offline
- TTS disabled indicator when offline (if using cloud TTS)

## Phase 9: UI Polish

### 9.1 Shimmer Loading Effect
**Add Dependency:** Facebook Shimmer library
```toml
shimmer = "0.5.0"
shimmer = { group = "com.facebook.shimmer", name = "shimmer", version.ref = "shimmer" }
```

**New Layout:** `app/src/main/res/layout/shimmer_term_item.xml`
- Animated placeholder while data loads

### 9.2 Improved Empty States
- Illustrated empty states (no favorites, no search results, empty history)
- Action buttons to populate data

### 9.3 Animations
- Shared element transitions between list and detail
- Fade animations for favorites heart
- Smooth recycler view item animations

## Implementation Files Summary

| Category | New Files | Modified Files |
|----------|-----------|----------------|
| Splash | SplashActivity, logo drawable, splash layout, animations | AndroidManifest, themes |
| TTS | TextToSpeechService | TermEntity, item_term, bottom_sheet, JSON data |
| Favorites | FavoriteEntity, updated DAO | MainActivity, menu |
| History | SearchHistoryEntity, SearchHistoryDao | MainActivity, search UI |
| WOD | WordOfTheDayService, NotificationHelper | AndroidManifest, MainActivity |
| Cross-Ref | CrossReferenceEntity | JSON import, detail sheet |
| Dark Mode | values-night resources | themes, MainActivity |
| Offline | ConnectivityMonitor | MainActivity toolbar |
| Polish | Shimmer layouts, animations | build.gradle |

## Dependencies to Add

```toml
[versions]
work = "2.9.0"
shimmer = "0.5.0"

[libraries]
work-runtime = { group = "androidx.work", name = "work-runtime", version.ref = "work" }
shimmer = { group = "com.facebook.shimmer", name = "shimmer", version.ref = "shimmer" }
```

## Timeline Estimate

- Phase 1 (Splash): 1 hour
- Phase 2 (TTS + Phonetics): 1.5 hours  
- Phase 3 (Favorites): 1 hour
- Phase 4 (History): 1 hour
- Phase 5 (WOD): 1 hour
- Phase 6 (Cross-Ref): 1 hour
- Phase 7 (Dark Mode): 30 min
- Phase 8 (Offline): 30 min
- Phase 9 (Polish): 1 hour

**Total: ~7.5 hours of development**