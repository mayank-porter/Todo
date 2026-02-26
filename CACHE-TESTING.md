# Cache Testing Guide

## Log Files

After starting the application, logs are written to:

```
logs/
├── todo-app.log         # All application logs
├── cache.log            # Redis cache operations (hits, misses, puts)
├── sql.log              # SQL queries
└── hibernate-stats.log  # Hibernate L2 cache statistics
```

## Quick Testing Steps

### 1. Start Services
```bash
# Start Redis
redis-server

# Start Application
./gradlew bootRun
```

### 2. Monitor Logs
```bash
# Watch cache operations
tail -f logs/cache.log

# Watch SQL queries
tail -f logs/sql.log
```

### 3. Test Cache

**Open Swagger:** `http://localhost:8080/api/swagger-ui.html`

#### Test Redis Cache (Todos):
1. Create user: `POST /api/users`
2. First GET: `GET /api/users/1/todos` → Check `sql.log` (should see SELECT query)
3. Second GET: `GET /api/users/1/todos` → Check `sql.log` (should be empty - cache hit!)
4. Create todo: `POST /api/users/1/todos` → Check `cache.log` (cache put)
5. GET again: `GET /api/users/1/todos` → No SQL query (served from updated cache)

#### Test Hibernate L2 Cache (Users):
1. Create todo: `POST /api/users/1/todos` → Loads user from DB
2. Create another: `POST /api/users/1/todos` → No user query (L2 cache hit!)

## What to Look For

### ✅ Cache Working:
```
# cache.log
Cache 'userTodos' cache hit for key '1'

# sql.log
(empty - no queries)
```

### ❌ Cache NOT Working:
```
# cache.log
Cache 'userTodos' cache miss for key '1'
Cache 'userTodos' cache miss for key '1'  (repeated)

# sql.log
Hibernate: select ... from todos ...
Hibernate: select ... from todos ...  (repeated queries)
```

## Quick Commands

```bash
# Check Redis cache keys
redis-cli KEYS "userTodos::*"

# Check cache TTL
redis-cli TTL "userTodos::1"

# Clear Redis cache
redis-cli FLUSHALL

# Count cache operations
grep -c "cache hit" logs/cache.log
grep -c "cache miss" logs/cache.log

# Count SQL queries
grep -c "SELECT" logs/sql.log
```

## Expected Results

| Operation | Cache Log | SQL Log | Expected |
|-----------|-----------|---------|----------|
| First GET | cache miss | SELECT query | Populate cache |
| Second GET | cache hit | (empty) | Serve from cache |
| POST todo | cache put | INSERT | Update cache |
| GET after POST | cache hit | (empty) | Serve updated cache |
