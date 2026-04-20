/**
 * pg_search_poc – k6 performance test
 *
 * Three scenarios (keyword, semantic, hybrid), each ramping to 50 VUs.
 * Thresholds: p(95) < 500ms per mode, error rate < 1%.
 *
 * Run:
 *   docker compose --profile perf up --abort-on-container-exit k6
 *
 * Or locally against a running app:
 *   BASE_URL=http://localhost:8080 k6 run k6/search.js
 */
import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Trend } from 'k6/metrics';

// ---------------------------------------------------------------------------
// Config
// ---------------------------------------------------------------------------

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const SEARCH_URL = `${BASE_URL}/api/v1/search`;

// Load query corpus embedded at test start.
const QUERIES = JSON.parse(open('./queries.json'));

// ---------------------------------------------------------------------------
// Options
// ---------------------------------------------------------------------------

export const options = {
  scenarios: {
    keyword: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '30s', target: 50 },
        { duration: '2m',  target: 50 },
        { duration: '30s', target: 0  },
      ],
      env: { MODE: 'keyword' },
      tags: { mode: 'keyword' },
    },
    semantic: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '30s', target: 50 },
        { duration: '2m',  target: 50 },
        { duration: '30s', target: 0  },
      ],
      env: { MODE: 'semantic' },
      tags: { mode: 'semantic' },
      startTime: '3m30s',
    },
    hybrid: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '30s', target: 50 },
        { duration: '2m',  target: 50 },
        { duration: '30s', target: 0  },
      ],
      env: { MODE: 'hybrid' },
      tags: { mode: 'hybrid' },
      startTime: '7m',
    },
  },

  thresholds: {
    // Per-mode p95 < 500ms.
    'http_req_duration{mode:keyword}':  ['p(95)<500'],
    'http_req_duration{mode:semantic}': ['p(95)<500'],
    'http_req_duration{mode:hybrid}':   ['p(95)<500'],
    // Overall error rate < 1%.
    'http_req_failed': ['rate<0.01'],
  },
};

// ---------------------------------------------------------------------------
// Custom metrics
// ---------------------------------------------------------------------------

const hitCount = new Counter('search_hits_total');
const latencyTrend = new Trend('search_latency_ms', true);

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

function randomItem(arr) {
  return arr[Math.floor(Math.random() * arr.length)];
}

function buildPayload(mode) {
  const query = randomItem(QUERIES[mode]);

  const base = {
    mode: mode.toUpperCase(),
    query: query,
    k: 20,
  };

  if (mode === 'hybrid') {
    base.weights = { keyword: 0.5, semantic: 0.5 };
  }

  // 30% chance of adding a price filter to exercise WHERE clause path.
  if (Math.random() < 0.3) {
    base.filters = { priceMax: 60000 };
  }

  return JSON.stringify(base);
}

// ---------------------------------------------------------------------------
// VU entrypoint
// ---------------------------------------------------------------------------

export default function () {
  const mode = (__ENV.MODE || 'keyword').toLowerCase();

  const payload = buildPayload(mode);
  const params = {
    headers: { 'Content-Type': 'application/json' },
    tags: { mode: mode },
  };

  const res = http.post(SEARCH_URL, payload, params);

  const ok = check(res, {
    'status 200':         (r) => r.status === 200,
    'has hits array':     (r) => {
      try {
        const body = r.json();
        return Array.isArray(body.hits);
      } catch { return false; }
    },
    'took < 1000ms':      (r) => r.timings.duration < 1000,
  });

  if (ok) {
    try {
      const body = res.json();
      hitCount.add(body.total || 0);
    } catch (_) { /* ignore */ }
  }

  latencyTrend.add(res.timings.duration);

  // Think time: 300–800 ms.
  sleep(0.3 + Math.random() * 0.5);
}

// ---------------------------------------------------------------------------
// Summary hook
// ---------------------------------------------------------------------------

export function handleSummary(data) {
  // Write JSON summary for CI consumption.
  return {
    '/scripts/summary.json': JSON.stringify(data, null, 2),
  };
}
