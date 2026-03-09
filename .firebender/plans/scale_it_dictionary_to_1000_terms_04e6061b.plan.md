<!--firebender-plan
name: Scale IT Dictionary to 1000 Terms
overview: Expand the IT Dictionary to 500-1000 terms with Paging3 for lazy loading, JSON asset import for bulk data, and modern UI with detail views and category filtering
todos:
  - id: add-paging-dep
    content: "Add Paging3 dependency to build files"
  - id: create-json-terms
    content: "Create JSON asset file with 500-1000 IT terms"
  - id: update-database
    content: "Update AppDatabase to version 2 with JSON import"
  - id: add-dao-paging
    content: "Add Paging3 methods to TermDao"
  - id: update-repository
    content: "Update TermRepository with Pager factories"
  - id: update-viewmodel
    content: "Update TermViewModel with PagingData Flow"
  - id: convert-adapter
    content: "Convert TermAdapter to PagingDataAdapter"
  - id: modernize-item
    content: "Modernize item_term.xml with expand/collapse"
  - id: create-chips
    content: "Create category filter chips layout"
  - id: create-detail-sheet
    content: "Create bottom sheet detail view"
  - id: update-activity
    content: "Update MainActivity with category filtering"
  - id: add-loading
    content: "Add loading states and shimmer effects"
-->

# IT Dictionary Scale-Up Plan

## Architecture Overview

```mermaid
flowchart TD
    subgraph DataLayer["Data Layer"]
        A[assets/it_terms.json - 1000 terms] --> B[DatabaseInitializer]
        B --> C[AppDatabase with Paging3]
        C --> D[TermDao with LIMIT/OFFSET]
    end
    
    subgraph RepositoryLayer["Repository Layer"]
        D --> E[TermRepository with Pager]
    end
    
    subgraph ViewModelLayer["ViewModel Layer"]
        E --> F[TermViewModel with Flow<PagingData>]
    end
    
    subgraph UILayer["UI Layer"]
        F --> G[TermAdapter extends PagingDataAdapter]
        G --> H[RecyclerView with LoadStateListener]
        H --> I[Detail BottomSheet]
        H --> J[Category Chips Filter]
    end
```

## Phase 1: Database & Data Import (Foundation)

### 1.1 Create JSON Asset Data File
**File:** `app/src/main/assets/it_terms.json`
- Structure: Array of {"term": "...", "definition": "...", "category": "..."}
- 500-1000 real IT terms organized by category:
  - Programming (Java, Python, OOP, Design Patterns)
  - Networking (TCP/IP, HTTP/HTTPS, DNS, VPN)
  - Databases (SQL, NoSQL, Normalization, ACID)
  - DevOps (CI/CD, Kubernetes, AWS, Azure)
  - Security (OAuth, JWT, XSS, CSRF)
  - Mobile Development (Android, iOS, React Native)
  - Web Development (HTML5, CSS3, React, Angular)
  - Cloud Computing (IaaS, PaaS, SaaS, Serverless)
  - AI/ML (Neural Networks, Deep Learning, NLP)
  - Architecture (Microservices, Monolith, Event-Driven)

### 1.2 Update Database Schema to Version 2
**File:** `app/src/main/java/.../data/database/AppDatabase.java`
- Change version from 1 to 2
- Add Migration if needed (fallback to destructive since this is development)
- Update `DatabaseCallback` to read from JSON asset on first launch
- Insert in batches of 100 with progress tracking

### 1.3 Add Paging3 Support to DAO
**File:** `app/src/main/java/.../data/dao/TermDao.java`
- Add: `PagedList<TermEntity> getAllTermsPaged()`
- Add: `DataSource.Factory<Integer, TermEntity> getTermsByCategory(String category)`
- Keep existing search methods but add Paging variants

## Phase 2: Repository Layer with Paging3

### 2.1 Add Paging3 Dependencies
**File:** `gradle/libs.versions.toml`
```toml
paging = "3.2.1"
paging-runtime = { group = "androidx.paging", name = "paging-runtime", version.ref = "paging" }
```

### 2.2 Update TermRepository
**File:** `app/src/main/java/.../data/repository/TermRepository.java`
- Add: `Pager<Integer, TermEntity> getAllTermsPaged()`
- Add: `Pager<Integer, TermEntity> searchTermsPaged(String query)`
- Add: `Flow<PagingData<TermEntity>>` for reactive streams
- Maintain backwards compatibility with existing methods

## Phase 3: UI Enhancements

### 3.1 Modernize Term Item Card
**File:** `app/src/main/res/layout/item_term.xml`
- Add: Expandable/collapsible definition (show first 2 lines, expand on click)
- Add: "Read More" button for long definitions
- Add: Copy button to copy definition to clipboard
- Better typography hierarchy with Material Design 3

### 3.2 Create Detail Bottom Sheet
**New File:** `app/src/main/res/layout/bottom_sheet_term_detail.xml`
- Full definition display
- Category badge with color coding
- Related terms section (terms in same category)
- Share button
- Mark as favorite button

### 3.3 Add Category Filter Chips
**New File:** `app/src/main/res/layout/item_category_chip.xml`
**Update:** `app/src/main/res/layout/activity_main.xml`
- Add HorizontalScrollView with ChipGroup for category filters
- Categories: All, Programming, Networking, Database, DevOps, Security, Mobile, Web, Cloud, AI/ML
- Single selection mode with checkable chips

### 3.4 Empty & Loading States
- Skeleton screens (Shimmer effect) while loading first page
- Better empty state with search suggestions
- Error state with retry button

### 3.5 Update MainActivity
**File:** `app/src/main/java/.../MainActivity.java`
- Integrate Paging3 with LoadStateAdapter for footer loading
- Add category chip click handlers
- Show detail bottom sheet on term click
- Handle PagingData flow collection

## Phase 4: Paging3 Adapter Implementation

### 4.1 Update TermAdapter
**File:** `app/src/main/java/.../ui/adapter/TermAdapter.java`
- Extend `PagingDataAdapter<TermEntity, TermViewHolder>` instead of `ListAdapter`
- Add `LoadStateAdapter` for showing loading spinner at bottom
- Implement retry mechanism for failed loads

### 4.2 Add Load State Listener
- Show/hide loading spinner in RecyclerView footer
- Show error state with retry button when page fails
- Auto-retry on network recovery (if applicable)

## Implementation Strategy for 1000 Terms

### For Data Import (Performance Consideration):
Since inserting 1000 terms via Room one-by-one is slow, use this approach:

1. **First app launch**: Read JSON, parse in background thread
2. **Batch insert**: Use `dao.insertAll(terms)` with arrays of 50-100 terms
3. **Progress tracking**: Show "Importing dictionary... X%" on splash/loading screen
4. **Future launches**: Skip import if database already has data

### For Search Performance:
- SQLite `LIKE '%term%'` is O(n) scan - acceptable for 1000 rows (~5-10ms)
- Add `PRAGMA case_sensitive_like=OFF;` for faster case-insensitive search
- Debounce search input (300ms delay) to avoid excessive queries

### For UI Performance:
- Paging3 loads 20-30 items at a time (configurable page size)
- RecyclerView view holders are recycled - smooth 60fps scrolling
- DiffUtil built into PagingDataAdapter handles efficient updates

## Files to Modify

| File | Changes |
|------|---------|
| `gradle/libs.versions.toml` | Add paging dependency |
| `app/build.gradle.kts` | Add paging-runtime |
| `app/src/main/assets/it_terms.json` | Create with 500-1000 terms |
| `AppDatabase.java` | Update to version 2, add JSON import |
| `TermDao.java` | Add Paging3 methods |
| `TermRepository.java` | Add Pager factories |
| `TermViewModel.java` | Add PagingData Flow |
| `TermAdapter.java` | Convert to PagingDataAdapter |
| `MainActivity.java` | Add category chips, detail sheet |
| `activity_main.xml` | Add category filter bar |
| `item_term.xml` | Modernize with expand/collapse |
| `bottom_sheet_term_detail.xml` | New detail view |
| `item_category_chip.xml` | New category filter chip |

## Timeline Estimate

- Phase 1 (Data): 1 hour - JSON creation and import logic
- Phase 2 (Repository): 30 min - Paging3 integration
- Phase 3 (UI): 1.5 hours - Cards, chips, detail sheet
- Phase 4 (Adapter): 30 min - Paging adapter conversion

**Total: ~3.5 hours of development work**