# Gnomeclub - Orcbrew Parser API

Java 21 + Spring Boot 3 microservice for parsing and storing D&D 5e orcbrew files.

## Features

- Parse .orcbrew files (EDN format)
- Store all D&D 5e data: races, classes, spells, feats, backgrounds, items
- PostgreSQL database with JSONB support for flexible schema
- REST API for querying all data
- OpenAPI/Swagger documentation

## Prerequisites

- Java 21
- Docker & Docker Compose (for PostgreSQL)
- Maven

## Quick Start

### 1. Start PostgreSQL

```bash
cd gnomeclub
docker-compose up -d
```

### 2. Start the application

```bash
./mvnw spring-boot:run
```

The API will be available at: `http://localhost:8081`

Swagger UI: `http://localhost:8081/swagger-ui.html`

## Testing with curl

### Upload orcbrew file

```bash
curl -X POST http://localhost:8081/api/plugins/upload \
  -F "file=@/home/talesrodrigo/Downloads/MegaPak - WotC Books.orcbrew" \
  -H "Content-Type: multipart/form-data"
```

### Get all races

```bash
curl http://localhost:8081/api/races
```

### Get race by ID

```bash
curl http://localhost:8081/api/races/1
```

### Get race by key

```bash
curl http://localhost:8081/api/races/key/dwarf
```

### Get all classes

```bash
curl http://localhost:8081/api/classes
```

### Get class by ID

```bash
curl http://localhost:8081/api/classes/1
```

### Get class by key

```bash
curl http://localhost:8081/api/classes/key/fighter
```

### Get all spells

```bash
curl http://localhost:8081/api/spells
```

### Get spells by level (e.g., cantrips)

```bash
curl http://localhost:8081/api/spells/level/0
```

### Get 1st level spells

```bash
curl http://localhost:8081/api/spells/level/1
```

### Get spell by key

```bash
curl http://localhost:8081/api/spells/key/fireball
```

### Get all feats

```bash
curl http://localhost:8081/api/feats
```

### Get feat by key

```bash
curl http://localhost:8081/api/feats/key/alert
```

### Get all backgrounds

```bash
curl http://localhost:8081/api/backgrounds
```

### Get background by key

```bash
curl http://localhost:8081/api/backgrounds/key/acolyte
```

### Get all items

```bash
curl http://localhost:8081/api/items
```

### Get items by type (e.g., weapon)

```bash
curl http://localhost:8081/api/items/type/weapon
```

### Get item by key

```bash
curl http://localhost:8081/api/items/key/longsword
```

## Pretty Print JSON with jq

If you have `jq` installed, pipe the output for prettier formatting:

```bash
curl http://localhost:8081/api/races | jq .
curl http://localhost:8081/api/spells/level/1 | jq .
```

## Database

PostgreSQL 16 running in Docker:
- Host: localhost
- Port: 5432
- Database: gnomeclub
- User: gnome
- Password: gnome123

Connect with psql:

```bash
docker exec -it gnomeclub-postgres psql -U gnome -d gnomeclub
```

## Tech Stack

- Java 21
- Spring Boot 3.2.0
- Spring Data JPA
- PostgreSQL 16
- edn-java (EDN parser)
- Lombok
- Hypersistence Utils (JSONB support)
- SpringDoc OpenAPI 3
- Maven

## Project Structure

```
src/main/java/com/gnomeclub/
├── GnomeclubApplication.java      # Main class
├── controller/                     # REST endpoints
│   ├── PluginController.java
│   ├── RaceController.java
│   ├── CharacterClassController.java
│   ├── SpellController.java
│   ├── FeatController.java
│   ├── BackgroundController.java
│   └── ItemController.java
├── entity/                         # JPA entities
│   ├── Plugin.java
│   ├── Race.java
│   ├── CharacterClass.java
│   ├── Spell.java
│   ├── Feat.java
│   ├── Background.java
│   └── Item.java
├── repository/                     # Spring Data repositories
│   ├── PluginRepository.java
│   ├── RaceRepository.java
│   ├── CharacterClassRepository.java
│   ├── SpellRepository.java
│   ├── FeatRepository.java
│   ├── BackgroundRepository.java
│   └── ItemRepository.java
└── service/
    └── OrcbrewParserService.java  # EDN parsing logic
```
