# Vehicle Search Query Parser

A Spring Boot REST microservice that parses natural language vehicle search queries into structured JSON attributes suitable for building Elasticsearch `bool` filter queries.

## Overview

Users often search for vehicles using natural language: _"red SUV under $30k with low mileage"_ or _"2019 Toyota Camry automatic"_. This service extracts structured attributes from those queries so a calling service can build precise Elasticsearch filters without any ad-hoc string parsing.

The parser supports **English, French, Spanish, and Portuguese** out of the box, preserving extracted values in the input language.

## Features

- Extracts make, model, body type, exterior/interior colour, price range, year range, mileage range, fuel type, transmission, and VIN
- Language-aware: keywords and dictionaries are loaded per language at startup
- Hybrid NLP pipeline: regex rules for structured data + Apache OpenNLP `DictionaryNameFinder` for named entities
- Color disambiguation: routes colours to `exteriorBaseColor` or `interiorBaseColor` based on context keywords (interior/exterior/leather/cloth)
- VIN detection: 17-character ISO 3779 alphanumeric, extracted from the original query before normalisation
- Confidence score: fraction of fields matched relative to the total possible fields
- Upgrade path to trained ML models (OpenNLP `MaxEntNameFinder`) documented below

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| NLP | Apache OpenNLP 2.3.3 |
| Build | Maven |
| Testing | JUnit 5, Spring Boot Test |

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+

### Build and run

```bash
git clone https://github.com/pritspatel/search-parser-poc.git
cd search-parser-poc
mvn spring-boot:run
```

The service starts on port **8080**.

### Run tests

```bash
mvn test
```

55 tests across unit and integration levels.

## API

### `POST /api/v1/parse`

**Request**

```json
{
  "query": "red SUV under $30k with low mileage",
  "language": "en"
}
```

| Field | Type | Required | Description |
|---|---|---|---|
| `query` | string | yes | Natural language search query |
| `language` | string | no | `en` (default), `fr`, `es`, `pt` |

**Response**

```json
{
  "rawQuery": "red SUV under $30k with low mileage",
  "language": "en",
  "vin": null,
  "make": null,
  "model": null,
  "yearRange": null,
  "exteriorBaseColor": "red",
  "interiorBaseColor": null,
  "priceRange": { "min": null, "max": 30000 },
  "mileageRange": { "min": null, "max": 50000 },
  "fuelType": null,
  "transmission": null,
  "bodyType": "suv",
  "confidence": 0.27
}
```

All fields are nullable. Null means the attribute was not found in the query. One side of a range may be null (e.g. `"min": null, "max": 30000` means "up to $30k").

### Sample queries

| Query | Language | Key extracted fields |
|---|---|---|
| `"red SUV under $30k with low mileage"` | en | exteriorBaseColor=red, bodyType=suv, priceRange.max=30000, mileageRange.max=50000 |
| `"2019 Toyota Camry automatic"` | en | yearRange={2019,2019}, make=toyota, model=camry, transmission=automatic |
| `"1HGCM82633A004352 red sedan"` | en | vin=1HGCM82633A004352, exteriorBaseColor=red, bodyType=sedan |
| `"electric hatchback black interior between 20k and 35k"` | en | fuelType=electric, bodyType=hatchback, interiorBaseColor=black, priceRange={20000,35000} |
| `"SUV rouge sous 30 000€ faible kilométrage"` | fr | bodyType=suv, exteriorBaseColor=rouge, priceRange.max=30000, mileageRange.max=50000 |
| `"sedán azul automático menos de 25000"` | es | bodyType=sedán, exteriorBaseColor=azul, transmission=automático, priceRange.max=25000 |
| `"SUV preto abaixo de 40000 baixa quilometragem"` | pt | bodyType=suv, exteriorBaseColor=preto, priceRange.max=40000, mileageRange.max=50000 |

### curl examples

```bash
# English
curl -X POST http://localhost:8080/api/v1/parse \
  -H 'Content-Type: application/json' \
  -d '{"query": "red SUV under $30k with low mileage", "language": "en"}'

# VIN lookup
curl -X POST http://localhost:8080/api/v1/parse \
  -H 'Content-Type: application/json' \
  -d '{"query": "1HGCM82633A004352 red sedan", "language": "en"}'

# French
curl -X POST http://localhost:8080/api/v1/parse \
  -H 'Content-Type: application/json' \
  -d '{"query": "SUV rouge sous 30 000€ faible kilométrage", "language": "fr"}'

# Spanish
curl -X POST http://localhost:8080/api/v1/parse \
  -H 'Content-Type: application/json' \
  -d '{"query": "sedán azul automático menos de 25000", "language": "es"}'

# Portuguese
curl -X POST http://localhost:8080/api/v1/parse \
  -H 'Content-Type: application/json' \
  -d '{"query": "SUV preto abaixo de 40000 baixa quilometragem", "language": "pt"}'
```

## Architecture

The parser runs every query through a four-stage pipeline:

```
POST /api/v1/parse
        │
        ▼
  ParseController
        │
        ▼
  QueryParserService  (orchestrator)
        │
        ├─ Stage 0: extractVin(originalQuery)
        │     VIN extracted before normalisation to preserve uppercase
        │
        ├─ Stage 1: QueryNormalizer
        │     lowercase · strip currency symbols ($€£)
        │     normalise numbers: 30k→30000, $30,000→30000, 30 000→30000
        │
        ├─ Stage 2: RuleBasedExtractor  (regex, language-aware)
        │     price range, year range, mileage range,
        │     fuel type, transmission
        │     driven by per-language keywords.properties
        │
        ├─ Stage 3: OpenNLPEntityExtractor  (NER, language-aware)
        │     make, model, colours, body type
        │     DictionaryNameFinder + WhitespaceTokenizer
        │     per-language dictionary files loaded at startup
        │
        └─ Stage 4: SchemaMapper
              merge stages 2+3 · colour disambiguation
              confidence = matched_fields / 11
        │
        ▼
  ParseResult JSON  (200 OK)
```

### Color disambiguation

| Query fragment | Extracted as |
|---|---|
| `"red SUV"` | exteriorBaseColor=red (unqualified → exterior) |
| `"red exterior"` | exteriorBaseColor=red |
| `"black interior"` | interiorBaseColor=black |
| `"black leather seats"` | interiorBaseColor=black (interior material signal) |
| `"red and black"` | exterior=red, interior=black (first→exterior, second→interior) |

### Elasticsearch integration (caller's responsibility)

The parser returns structured JSON. The calling service converts non-null fields into Elasticsearch `filter` clauses:

```json
{
  "query": {
    "bool": {
      "filter": [
        { "term":  { "body_type.keyword":      "suv"   } },
        { "term":  { "exterior_color.keyword": "red"   } },
        { "range": { "price":   { "lte": 30000 } } },
        { "range": { "mileage": { "lte": 50000 } } }
      ]
    }
  }
}
```

| ParseResult field | ES clause | ES field |
|---|---|---|
| `vin` | filter → term | `vin.keyword` |
| `make` | filter → term | `make.keyword` |
| `model` | filter → term | `model.keyword` |
| `bodyType` | filter → term | `body_type.keyword` |
| `fuelType` | filter → term | `fuel_type.keyword` |
| `transmission` | filter → term | `transmission.keyword` |
| `exteriorBaseColor` | filter → term | `exterior_color.keyword` |
| `interiorBaseColor` | filter → term | `interior_color.keyword` |
| `priceRange` | filter → range | `price` |
| `yearRange` | filter → range | `year` |
| `mileageRange` | filter → range | `mileage` |

Null fields are omitted. `filter` clauses do not affect relevance scoring and are cached by Elasticsearch — ideal for faceted vehicle search.

> **Note on language and ES index values:** Extracted values are preserved in the input language (e.g. `"rouge"` not `"red"`). The ES index must store values in the same language, or the caller must apply a canonical mapping before querying.

## Project Structure

```
src/
├── main/
│   ├── java/com/example/searchparser/
│   │   ├── SearchParserApplication.java
│   │   ├── api/
│   │   │   └── ParseController.java          # POST /api/v1/parse
│   │   ├── config/
│   │   │   └── NLPConfig.java                # loads dictionaries + keywords at startup
│   │   ├── model/
│   │   │   ├── AttributeRange.java           # {min, max} — reused for price/year/mileage
│   │   │   ├── ParseRequest.java             # inbound DTO
│   │   │   └── ParseResult.java              # outbound DTO with builder
│   │   ├── parser/
│   │   │   ├── QueryNormalizer.java
│   │   │   ├── RuleBasedExtractor.java
│   │   │   ├── RuleBasedResult.java
│   │   │   ├── OpenNLPEntityExtractor.java
│   │   │   ├── NerResult.java
│   │   │   └── SchemaMapper.java
│   │   └── service/
│   │       └── QueryParserService.java       # pipeline orchestrator
│   └── resources/
│       └── nlp/
│           ├── shared/
│           │   ├── makes.txt                 # ~40 car makes (cross-language)
│           │   └── models.txt                # ~70 car models (cross-language)
│           ├── en/
│           │   ├── colors.txt
│           │   ├── body-types.txt
│           │   └── keywords.properties
│           ├── fr/  (same structure)
│           ├── es/  (same structure)
│           └── pt/  (same structure)
└── test/
    └── java/com/example/searchparser/
        ├── parser/
        │   ├── QueryNormalizerTest.java       # 13 tests
        │   ├── RuleBasedExtractorTest.java    # 22 tests
        │   └── OpenNLPEntityExtractorTest.java # 12 tests
        └── service/
            └── QueryParserServiceIntegrationTest.java  # 8 end-to-end tests
```

## Adding a New Language

1. Create `src/main/resources/nlp/{lang}/colors.txt` — one colour per line
2. Create `src/main/resources/nlp/{lang}/body-types.txt` — one body type per line
3. Create `src/main/resources/nlp/{lang}/keywords.properties` — copy from `en/keywords.properties` and translate the values (not the keys)
4. Add the language code to the `LANGUAGES` list in `NLPConfig.java`

The pipeline automatically picks up the new language at startup. No code changes required beyond step 4.

## NER Upgrade Path: From Dictionaries to Trained ML Model

The POC uses `DictionaryNameFinder` — no training data required. Once vehicle data exists in Elasticsearch, it can be used to train a `MaxEntNameFinder` model. The rest of the pipeline is **unchanged** — both finders implement OpenNLP's `NameFinder` interface, so the swap is a one-line change in `NLPConfig`.

### Step-by-step upgrade

**1. Export labeled data from ES**

Pull existing vehicle records. Structured fields are the ground-truth labels:
```json
{ "make": "Toyota", "model": "Camry", "exterior_color": "red", "body_type": "sedan" }
```

**2. Generate OpenNLP training files**

Annotate entity spans with `<START:TYPE>value<END>` tags. One sentence per line:
```
I am looking for a <START:VEHICLE_MAKE>Toyota<END> <START:VEHICLE_MODEL>Camry<END> .
Red <START:BODY_TYPE>sedan<END> under 30000 .
<START:COLOR>blue<END> exterior automatic .
```

**3. Train the model**

```bash
opennlp TokenNameFinderTrainer \
  -model make-en.bin \
  -lang en \
  -data make.train \
  -encoding UTF-8
```

**4. Swap in NLPConfig** (one line change)

```java
// Before (POC)
new DictionaryNameFinder(dictionary, "VEHICLE_MAKE")

// After (trained)
new NameFinderME(new TokenNameFinderModel(new FileInputStream("make-en.bin")))
```

**5. Continuous improvement loop**

```
ES data → export → annotate → retrain → evaluate → deploy
   ↑                                                    │
   └──────────── parse corrections fed back ────────────┘
```

Each language gets its own `.bin` files. `NLPConfig` selects the correct set based on the `language` field — the same switch already used for dictionary files. Keep dictionary files in place as a fallback.

## Configuration

`src/main/resources/application.properties`:

```properties
spring.application.name=search-parser
server.port=8080
```

### keywords.properties keys

Each language's `keywords.properties` uses the same keys. Values are pipe-delimited alternatives:

```properties
price.under=under|less than|below
price.between=between
price.and=and
price.around=around|approximately
price.over=over|more than
mileage.low=low mileage|low km
mileage.high=high mileage|high km
mileage.unit=miles|km|kilometers
year.newer=newer than|after|since
year.before=before|older than
fuel.electric=electric
fuel.hybrid=hybrid
fuel.diesel=diesel
fuel.petrol=petrol|gas|gasoline
transmission.automatic=automatic|auto
transmission.manual=manual|stick shift
color.interior=interior|inside
color.exterior=exterior|outside
color.leather=leather
color.cloth=cloth|fabric
```

## Known Limitations

- **Color disambiguation proximity**: the keyword-context check searches the full remaining query text, not just the tokens adjacent to the colour. `"red SUV black interior"` correctly assigns black to interior, but `"red SUV black something interior"` works by the same logic. Queries with explicit qualifier keywords (`red exterior`, `black interior`) are always handled correctly.
- **Extracted values are language-specific**: `"rouge"` is stored as-is, not canonicalised to `"red"`. The ES index must use consistent language values, or the caller applies a mapping.
- **No global error response envelope**: validation failures (blank query) return Spring Boot's default 400 format.
