# pg_search_poc

Vehicle search POC on Postgres 18 + Timescale extensions (`pg_textsearch` BM25 + `pgvectorscale` DiskANN) with Spring Boot 4.0 / Java 21.

## Modes

Single endpoint `POST /api/v1/search` with `mode`:
- `keyword` — BM25 via `pg_textsearch`
- `semantic` — vector similarity via `pgvectorscale` DiskANN, embeddings from local `all-MiniLM-L6-v2` (DJL + ONNX)
- `hybrid` — candidate fan-out + Reciprocal Rank Fusion

## Running

```bash
# boot Postgres + app
docker compose -f docker/docker-compose.yml up -d

# seed 10k vehicles (runs once, exits)
docker compose -f docker/docker-compose.yml run --rm app \
    java -jar /app/app.jar --spring.profiles.active=seed

# perf test
docker compose -f docker/docker-compose.yml --profile perf up --abort-on-container-exit k6
```

## Targets

- 10,000 seed vehicles, 70% NEW / 30% USED (of which 15% of total are CERTIFIED_USED)
- SLA: p95 < 500 ms @ 50 QPS across all three modes
- Resource limits: Postgres 2 CPU / 12 GB, app 2 CPU / 4 GB

## Layout

See `db/migration/` for schema, `docker/` for compose + postgresql.conf, `k6/` for perf script, `seed/` for GM catalog.
