# GnomeClub Migration Checklist

## Project Overview
Migrating OrcPub character builder and orcbrew processing to Java 21 + Spring Boot 3 microservice.

**Technology Stack:**
- Java 21
- Spring Boot 3
- PostgreSQL
- Docker
- EDN parser library

**Test File:** `/home/talesrodrigo/Área de Trabalho/pessoal/orcpub/gnomeclub/test-plugin.orcbrew`

**Application URL:** http://localhost:8081
**Swagger UI:** http://localhost:8081/swagger-ui/index.html

---

## Phase 1: Project Setup ✓

### Infrastructure
- [x] Create PostgreSQL Docker container
- [x] Create Spring Boot 3 project structure
- [x] Configure database connection
- [x] Spring Boot Starter Web
- [x] Spring Boot Starter Data JPA
- [x] PostgreSQL JDBC Driver
- [x] Lombok (reduce boilerplate)
- [x] EDN-Java parser (us.bpsm:edn-java:0.7.1)
- [x] MapStruct (for mappings)
- [x] Liquibase (database migrations)
- [x] Hypersistence Utils (JSONB support)
- [x] SpringDoc OpenAPI (API documentation)
## Phase 2: Orcbrew File Processing ✓
- EDN-Java parser
- MapStruct (for mappings)
- [x] Add EDN-Java library dependency
- [x] Create OrcbrewParser service
- [x] Parse orcbrew file structure
- [x] Map EDN to Java objects
- [x] Handle Clojure keywords and data structures
  - **Key Fix:** Use `Keyword.newKeyword("name")` instead of string keys for EDN map lookups
### EDN Parser Integration
- [ ] Add EDN-Java library dependency
- [x] Races and Subraces
- [x] Classes and Subclasses
- [x] Spells
- [x] Feats
- [x] Backgrounds
- [x] Items/Equipment
- [x] Languages
- [x] Skills

**Note:** Parser extracts all content types from orcbrew files and stores them with JSONB for flexible data structures.
## Phase 3: Database Schema ✓
- [ ] Feats
- [ ] Backgrounds
- [x] `plugins` - Orcbrew source files metadata
- [x] `races` - Race definitions (includes subraces in JSONB)
- [x] `classes` - Class definitions (includes subclasses in JSONB)
- [x] `spells` - Spell definitions
- [x] `feats` - Feat definitions
- [x] `backgrounds` - Background definitions
- [x] `items` - Items/equipment
- [x] All tables use JSONB for flexible data storage
- [ ] `subraces` - Subrace definitions
- [ ] `classes` - Class definitions
- [x] Using JSONB fields instead of separate tables for flexibility
- [x] Modifiers stored in JSONB columns
- [x] Features stored in JSONB columns
- [x] Traits stored in JSONB columns
- [ ] `items` - Items/equipment
- [ ] `modifiers` - Modifier definitions
- [x] Store complex modifier logic as JSONB
- [x] Store selection options as JSONB arrays
- [x] Store metadata as JSONB
- [x] Using Hypersistence Utils for JSONB mapping

**Schema Management:** Liquibase changelogs in `/src/main/resources/db/changelog/`
- [ ] `class_spell_lists` - Class-to-spell mappings
- [ ] `class_features` - Features by class level
- [ ] `racial_traits` - Race trait definitions
## Phase 4: REST API Endpoints ✓

### JSONB Fields
- [x] `POST /api/plugins/upload` - Upload orcbrew file
- [ ] Store selection options as JSONB arrays
- [ ] Store metadata as JSONB

---
- [x] `GET /api/plugins` - List loaded plugins
- [x] `GET /api/plugins/{id}` - Get plugin details
- [x] `DELETE /api/plugins/{id}` - Remove plugin
### Plugin Management
- [ ] `POST /api/plugins/upload` - Upload orcbrew file
- [x] `GET /api/races` - List all races
- [x] `GET /api/races/{id}` - Get race details with traits
- [x] `GET /api/classes` - List all classes
- [x] `GET /api/classes/{id}` - Get class details with features
- [x] `GET /api/spells` - List spells (with filters)
- [x] `GET /api/spells/{id}` - Get spell details
- [x] `GET /api/feats` - List feats
- [x] `GET /api/backgrounds` - List backgrounds
- [x] `GET /api/items` - List items
### Content Queries
- [ ] `GET /api/races` - List all races
- [ ] `GET /api/races/{id}` - Get race details with traits
- [ ] `GET /api/classes` - List all classes
- [ ] `GET /api/classes/{id}` - Get class details with features
**Note:** All endpoints documented in Swagger UI at http://localhost:8081/swagger-ui/index.html

- [ ] `GET /api/spells` - List spells (with filters)
- [ ] `GET /api/spells/{id}` - Get spell details
- [x] Start PostgreSQL container
- [x] Start Spring Boot application
- [x] Verify database connection
### Template Building
- [ ] `GET /api/template` - Get full template structure
- [ ] `GET /api/template/selections` - Get selection tree
curl -X POST http://localhost:8081/api/plugins/upload \
  -F "file=@/home/talesrodrigo/Área de Trabalho/pessoal/orcpub/gnomeclub/test-plugin.orcbrew" \
  -F "name=Test Plugin"
## Phase 5: Testing with curl

### Setup Tests
- [ ] Start PostgreSQL container
# List all plugins
curl http://localhost:8081/api/plugins

- [ ] Start Spring Boot application
curl http://localhost:8081/api/races

### Plugin Upload Test
curl http://localhost:8081/api/races/1
curl -X POST http://localhost:8080/api/plugins/upload \
  -F "file=@/home/talesrodrigo/Downloads/MegaPak - WotC Books.orcbrew" \
curl http://localhost:8081/api/classes

# List all spells
curl http://localhost:8081/api/spells
```
# List all feats
curl http://localhost:8081/api/feats
```bash
# List all backgrounds
curl http://localhost:8081/api/backgrounds

# List all items
curl http://localhost:8081/api/items

# Get specific race
curl http://localhost:8080/api/races/1
- [x] Plugin upload returns 200 with plugin ID
- [x] Race list returns all races from orcbrew
- [x] Class list returns all classes with subclasses
- [x] Spell queries return filtered results
- [x] Connection pooling (HikariCP - default in Spring Boot)
curl "http://localhost:8080/api/spells?level=1&class=wizard"

- [x] Use DTOs for API responses (entities used as DTOs currently)
- [x] Implement proper error handling (GlobalExceptionHandler with stack traces)
- [x] Add API documentation (SpringDoc OpenAPI)
- [x] Add logging (SLF4J via Spring Boot)
### Expected Results
- [ ] Plugin upload returns 200 with plugin ID
- [ ] Race list returns all races from orcbrew
- [ ] Class list returns all classes with subclasses
- [ ] Spell queries return filtered results
- [ ] Template returns complete selection structure

---

## Phase 6: Optimization

### Performance
- [ ] Add database indexes
- [ ] Implement caching (Spring Cache)
- [ ] Connection pooling (HikariCP)

### Code Quality
- [ ] Use DTOs for API responses
- [ ] Implement proper error handling
- [ ] Add API documentation (SpringDoc OpenAPI)
- [ ] Add logging (SLF4J)

---

## Future Phases (Not in Initial Scope)

### Phase 7: Character Building Engine
- [ ] Entity system implementation
- [ ] Template system
- [ ] Modifier application
- [ ] Character validation

### Phase 8: Character Management
- [ ] Character CRUD endpoints
- [ ] Character building validation
- [ ] Character storage

### Phase 9: Advanced Features
- [ ] PDF generation integration
- [ ] Character sharing
- [ ] Export formats

---

## Commands Reference

### Docker
```bash
# Start PostgreSQL
docker-compose up -d postgres

# Stop
docker-compose down

# View logs
docker-compose logs -f postgres
```

### Maven
```bash
# Run application
./mvnw spring-boot:run

# Build
./mvnw clean package
**Current Phase:** Phase 5 - Testing & Validation
**Current Phase:** Phase 5 - Testing & Validation

**Status:**
- ✓ Phase 1: Project Setup
- ✓ Phase 2: Orcbrew File Processing (single plugin + MegaPak files)
- ✓ Phase 3: Database Schema
- ✓ Phase 4: REST API Endpoints (core endpoints)
- 🔄 Phase 5: Testing MegaPak file upload

**Recent Fixes (2025-11-08):**
- ✅ Added MegaPak file support
  - Parser detects and handles multi-plugin files
  - Each book processed as separate plugin
  - Graceful error handling per plugin
- ✅ Refactored OrcbrewParserService into smaller services
  - EdnToJsonMapper - EDN conversion
  - JsonValidator - Pre-save validation  
  - EntityParserService - Entity parsing
- ✅ Fixed null key filtering in JSON conversion

**Next Steps:**
1. Test MegaPak upload (WotC Books)
2. Verify all plugins created
3. Check entity counts per plugin
# Connect to database
docker exec -it gnomeclub-postgres psql -U gnomeclub -d gnomeclub

# List tables
\dt
1. ✅ Restart Spring Boot application
2. ✅ Test plugin upload endpoint with curl
3. ✅ Verify data extraction (races, classes, spells, etc.)
4. Add more comprehensive error handling
5. Implement template building endpoints (Phase 4 - Template Building)
6. Add database indexes for performance (Phase 6)

**Known Issues:**
- Template endpoints not yet implemented
- Need to add proper DTO layer (currently using entities directly)
- Database indexing not optimized yet

---

## Architecture Notes

### Key Technical Decisions

**EDN Parser:**
- Using `us.bpsm.edn:edn-java:0.7.1`
- **Critical:** EDN map keys are `us.bpsm.edn.Keyword` objects, NOT strings
- Use `Keyword.newKeyword("key-name")` to create proper lookup keys
- Import: `import us.bpsm.edn.Keyword;`

**Database Design:**
- PostgreSQL with JSONB columns for flexible content storage
- Entities: Plugin, Race, CharacterClass, Spell, Feat, Background, Item
- Using Hypersistence Utils for JSONB type handling
- Liquibase for schema migrations

**API Design:**
- RESTful endpoints under `/api/*`
- SpringDoc OpenAPI for automatic API documentation
- Global exception handler with detailed error responses
- Application runs on port 8081

**Project Structure:**
```
src/main/java/com/gnomeclub/
├── GnomeclubApplication.java
├── controller/          # REST endpoints
├── entity/             # JPA entities
├── exception/          # Global exception handler
├── repository/         # Spring Data JPA repos
└── service/            # Business logic (OrcbrewParserService)
```
---

## Progress Tracking

**Current Phase:** Phase 1 - Project Setup

**Completed:**
- None yet

**In Progress:**
- Project structure creation

**Blocked:**
- None

**Next Steps:**
1. Create Spring Boot project
2. Setup PostgreSQL
3. Implement EDN parser
4. Design database schema
5. Create REST endpoints
