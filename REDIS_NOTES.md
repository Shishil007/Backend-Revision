# Redis with Spring Boot: Short Notes

✅ learned · 🟡 understood, not used yet · ⬜ not studied

## Progress
| Topic | Status |
|---|---|
| Why cache, cache-aside | ✅ |
| How Spring integrates Redis | ✅ |
| Serializers, TTL | ✅ |
| `@Cacheable` / `@CachePut` / `@CacheEvict` | ✅ |
| SpEL keys, proxy rule | ✅ |
| `RedisTemplate` | 🟡 |
| `@Caching`, per-user keys | 🟡 |
| `condition` / `unless` | ⬜ |
| JWT blacklist, refresh tokens | ⬜ |
| Cache problems, Redis-down handling | ⬜ |
| Data types, rate limiting | ⬜ |

## 1. Why Redis ✅
- PostgreSQL = **source of truth** (disk, slower). Redis = **fast in-memory copy**, shared by all app instances, with built-in expiry.
- **Cache-aside:** read → in Redis? hit → return; miss → DB → store in Redis → return. Write → update DB → update/delete the key.

## 2. How Spring integrates it ✅
```
starter-data-redis → Boot auto-config → RedisConnectionFactory (Lettuce, localhost:6379)
                                          ├── RedisTemplate       (way 1)
                                          └── RedisCacheManager   (way 2, needs @EnableCaching)
```
- Your own bean replaces Boot's default. The connection is lazy (opens on the first call).

## 3. Way 1 vs way 2
| | Way 1: `RedisTemplate` | Way 2: `@Cacheable` |
|---|---|---|
| Idea | call Redis yourself | annotate a method |
| Bean | `RedisTemplate<String,Object>` (only for objects) | `RedisCacheManager` |
| TTL | per write: `set(k, v, Duration)` | per cache, in config |
| Best for | blacklist, refresh tokens, counters | product catalog |

## 4. Serializers ✅
| Part | Use |
|---|---|
| Keys | `StringRedisSerializer` → readable keys |
| Values | JSON with `@class` (`RedisSerializer.json()` / `GenericJacksonJsonRedisSerializer`) |
| Default (Java) | ❌ binary, needs `Serializable` |

`GenericJackson2JsonRedisSerializer` is deprecated in Spring Boot 4 (Jackson 2). Cached DTOs need a no-args constructor.

## 5. Way 2 setup ✅
```java
@Configuration @EnableCaching
public class RedisConfig {
  @Bean RedisCacheManager cacheManager(RedisConnectionFactory cf) {
    var defaults = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofMinutes(10))
        .serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()))
        .serializeValuesWith(SerializationPair.fromSerializer(RedisSerializer.json()))
        .disableCachingNullValues();
    return RedisCacheManager.builder(cf)               // pass the connection!
        .cacheDefaults(defaults)
        .withInitialCacheConfigurations(Map.of("products", defaults.entryTtl(Duration.ofHours(1))))
        .build();
  }
}
```

## 6. Annotations ✅
| Annotation | Method runs? | Redis | Use on |
|---|---|---|---|
| `@Cacheable` | only on miss | stores result | reads |
| `@CachePut` | always | overwrites key with return value | updates |
| `@CacheEvict` | always | deletes key (`allEntries = true` → all) | deletes / when unsure |

`@CachePut` needs the **same key and return type** as the read method. Lists stay stale → also evict them (`@Caching`).

## 7. Keys and the proxy rule ✅
| Key | Meaning |
|---|---|
| `#productId` | parameter by name |
| `#p0` | first parameter |
| `'all'` | fixed text |
| `productId` (no `#`) | ❌ error → 500 |

- Caching works only on **public** methods called **from another bean**. `private` methods and same-class calls are ignored.
- **Per-user data needs the user in the key**, or users see each other's cache.

## 8. Not studied yet ⬜
| Topic | One-line idea |
|---|---|
| `condition` / `unless` | cache only for some inputs / skip some results (`unless = "#result == null"`) |
| JWT blacklist | on logout `set("blacklist:"+token, "true", remainingLifetime)`; filter rejects listed tokens |
| Refresh tokens | long-lived `refresh:<userId>` in Redis; `/auth/refresh` issues new access tokens |
| Cache stampede | hot key expires, many DB hits → `@Cacheable(sync = true)` |
| Cache penetration | missing ids always hit DB → cache "not found" briefly |
| Cache avalanche | many keys expire together → random TTL jitter |
| Redis down | `CacheErrorHandler` logs and falls back to DB instead of failing |
| Data types | hash, list, set, sorted set (leaderboards) |
| Rate limiting | `INCR` + `EXPIRE` per user/IP → 429 when over the limit |

## 9. Handy commands
`redis-cli`: `KEYS products::*` · `GET products::1` · `TTL products::1`. RedisInsight UI: `localhost:8001`.
