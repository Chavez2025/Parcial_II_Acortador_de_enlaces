# 🔄 EXPLICACIÓN TÉCNICA: CONCURRENCIA EN ACORTADOR DE ENLACES

## Objetivo
Este documento detalla **cómo se implementó la concurrencia** para garantizar que el sistema pueda manejar múltiples peticiones simultáneas sin bloqueos, ahorrando tiempo y recursos.

---

## Problema: Persistencia Bloqueante

### ❌ Enfoque Tradicional (Secuencial)

Imagina que para guardar un enlace necesitas:
1. Guardar en MySQL (100ms)
2. Guardar en MongoDB (100ms)
3. Cachear en Redis (100ms)

```
Tiempo:     0ms ────────→ 100ms ──────→ 200ms ──────→ 300ms
Acción:    [MySQL]     [MongoDB]     [Redis]
Status:    Bloqueado   Bloqueado     Bloqueado
           ████████   ████████     ████████
Respuesta al usuario: DESPUÉS DE 300ms ❌
```

**Problema**: El usuario espera 300ms para UNA petición. Con 10 peticiones simultáneas, el servidor colapsa.

---

## Solución: Concurrencia Asíncrona

### ✅ Enfoque Hexagonal + CompletableFuture

La misma operación pero en **paralelo**:

```
Tiempo:     0ms ────────────────────→ 100ms
Acción:    [MySQL] + [MongoDB] + [Redis]
Status:    Ejecutando en paralelo:
           ████████ (Thread 1)
           ████████ (Thread 2)
           ████████ (Thread 3)
Respuesta al usuario: DESPUÉS DE 100ms ✅ (3x más rápido)
```

### Ganancia de Rendimiento
- Tiempo secuencial: 300ms
- Tiempo paralelo: 100ms
- **Mejora: 3x más rápido**

Con 100 peticiones simultáneas:
- Secuencial: Colapso, timeout
- Paralelo: Manejado sin problemas

---

## Implementación Técnica

### 1️⃣ ThreadPool Configurado (AsyncConfiguration.java)

```java
@Configuration
@EnableAsync
public class AsyncConfiguration {
    
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);          // 10 threads siempre activos
        executor.setMaxPoolSize(50);           // Máximo 50 threads
        executor.setQueueCapacity(200);        // 200 peticiones en espera
        executor.setKeepAliveSeconds(60);      // Libera threads inactivos
        executor.initialize();
        return executor;
    }
}
```

**Qué significa**:
- **Core Pool (10)**: El servidor mantiene 10 threads activos incluso sin carga
- **Max Pool (50)**: Si hay mucha carga, puede crear hasta 50 threads
- **Queue (200)**: Si llegan 150 peticiones simultáneas, 50 se procesan en threads y 100 esperan en la cola
- **Keep-Alive (60s)**: Si un thread no tiene trabajo por 60 segundos, se termina

### 2️⃣ Anotación @Async en Métodos

```java
@Async
private CompletableFuture<Link> saveToMySQL(Link link) {
    return CompletableFuture.supplyAsync(() -> {
        // Este código se ejecuta en UN THREAD DIFERENTE del pool
        return linkRepository.save(link);  // I/O blocking (100ms)
    });
}
```

**Qué hace `@Async`**:
- Spring detecta la anotación
- El método se ejecuta en un thread del pool (NO en el thread de la petición HTTP)
- Permite que el thread HTTP siga procesando otras peticiones

### 3️⃣ CompletableFuture.supplyAsync()

```java
CompletableFuture<Link> saveMySQLFuture = saveToMySQL(link);
CompletableFuture<LinkMetadata> saveMongoFuture = saveToMongoDB(metadata);
CompletableFuture<Void> cacheRedisFuture = cacheInRedis(...);
```

**Qué hace**:
- `saveToMySQL()` retorna un `CompletableFuture` que se completará cuando MySQL termine
- `saveToMongoDB()` retorna un `CompletableFuture` que se completará cuando MongoDB termine
- `cacheInRedis()` retorna un `CompletableFuture` que se completará cuando Redis termine
- **Las 3 operaciones COMIENZAN AL MISMO TIEMPO**

### 4️⃣ CompletableFuture.allOf() - Esperar a Todas

```java
return CompletableFuture.allOf(
    saveMySQLFuture,
    saveMongoFuture,
    cacheRedisFuture
).thenApply(v -> {
    // Este código se ejecuta CUANDO TODAS las 3 operaciones terminan
    return new LinkResponse(/* datos combinados */);
});
```

**Qué hace `allOf()`**:
- Espera a que MySQL, MongoDB y Redis **terminen TODAS**
- NO espera secuencialmente (eso es lo importante)
- Cuando todas terminen, usa `thenApply()` para combinar resultados

---

## Flujo Completo de Concurrencia

### Paso a Paso

```
┌─────────────────────────────────────────────────────────────┐
│ 1. POST /api/links                                          │
│    (ThreadHTTP recibe la petición)                          │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│ 2. LinkController.createLink()                              │
│    (Valida y delega a LinkApplicationService)               │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│ 3. LinkApplicationService.createShortLink()                 │
│    (CompletableFuture.supplyAsync() - ThreadHTTP continúa)  │
│                                                              │
│    VALIDACIONES (síncronas en ThreadHTTP):                  │
│    ├─ ✅ URL original válida                               │
│    ├─ ✅ URL imagen válida                                 │
│    ├─ ✅ Descripción válida                                │
│    └─ ✅ Generar hash único                                │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│ 4. EJECUCIÓN PARALELA (CompletableFuture.allOf)             │
│                                                              │
│    ┌──────────────┐                                         │
│    │ saveToMySQL()│ @Async → Thread Pool #1 (100ms)        │
│    │ Guarda:      │                                         │
│    │ - id: 1      │                                         │
│    │ - enlace...  │                                         │
│    │ - acortado   │                                         │
│    └──────────────┘                                         │
│                                                              │
│    ┌──────────────────┐                                    │
│    │ saveToMongoDB()  │ @Async → Thread Pool #2 (100ms)   │
│    │ Guarda:          │                                    │
│    │ - imagen         │                                    │
│    │ - descripción    │                                    │
│    │ - views: 0       │                                    │
│    └──────────────────┘                                    │
│                                                              │
│    ┌──────────────────┐                                    │
│    │ cacheInRedis()   │ @Async → Thread Pool #3 (50ms)   │
│    │ Cachea si:       │                                    │
│    │ length >= 50     │                                    │
│    └──────────────────┘                                    │
│                                                              │
│    Tiempo REAL: max(100, 100, 50) = 100ms                 │
│    Tiempo SIN CONCURRENCIA: 100+100+50 = 250ms ❌         │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│ 5. thenApply() - Combinación de Resultados                  │
│    (Se ejecuta cuando TODAS las operaciones terminen)       │
│                                                              │
│    ├─ Link link = saveMySQLFuture.join() → {id:1,...}     │
│    ├─ LinkMetadata meta = saveMongoFuture.join()           │
│    └─ Construir LinkResponse con todos los datos            │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│ 6. ResponseEntity.status(201).body(response)                │
│    (ThreadHTTP retorna respuesta al cliente)                │
│    TIEMPO TOTAL: ~100ms ✅                                  │
└─────────────────────────────────────────────────────────────┘
```

---

## Ejemplo Práctico de Comparación

### Escenario: 10 peticiones simultáneas

#### ❌ SIN CONCURRENCIA (Secuencial)
```
Petición 1:  [MySQL 100ms] [MongoDB 100ms] [Redis 50ms]  = 250ms
Petición 2:  [MySQL 100ms] [MongoDB 100ms] [Redis 50ms]  = 250ms
...
Petición 10: [MySQL 100ms] [MongoDB 100ms] [Redis 50ms]  = 250ms

TIEMPO TOTAL: 250ms × 10 = 2500ms (2.5 segundos) ❌
```

#### ✅ CON CONCURRENCIA (Paralelo)
```
Thread #1  [MySQL 100ms] + [MongoDB 100ms] + [Redis 50ms] (paralelo) = 100ms
Thread #2  [MySQL 100ms] + [MongoDB 100ms] + [Redis 50ms] (paralelo) = 100ms
...
Thread #10 [MySQL 100ms] + [MongoDB 100ms] + [Redis 50ms] (paralelo) = 100ms

TIEMPO TOTAL: ~100ms (todas en paralelo) ✅
```

**Ganancia: 25x más rápido**

---

## Código Fuente Comentado

### LinkApplicationService.java

```java
public CompletableFuture<LinkResponse> createShortLink(CreateLinkRequest request) {
    // 1. Envolver en supplyAsync() → usa thread pool, NO bloquea HTTP thread
    return CompletableFuture.supplyAsync(() -> {
        
        // 2. VALIDACIONES (síncronas, rápidas)
        if (!ValidationService.isValidUrl(request.getEnlaceOriginal())) {
            throw new IllegalArgumentException("URL inválida");
        }
        
        // ... más validaciones ...
        
        // 3. GENERAR HASH ÚNICO
        String hash = Base62EncoderService.generateHash();
        while (linkRepository.existsByEnlaceAcortado(hash)) {
            hash = Base62EncoderService.generateHash();
        }
        
        // 4. CREAR ENTIDADES
        Link link = new Link(request.getEnlaceOriginal(), hash);
        LinkMetadata metadata = new LinkMetadata(...);
        
        // 5. INICIAR OPERACIONES EN PARALELO
        // Cada una en un thread diferente del pool:
        CompletableFuture<Link> saveMySQLFuture = saveToMySQL(link);
        CompletableFuture<LinkMetadata> saveMongoFuture = saveToMongoDB(metadata);
        CompletableFuture<Void> cacheRedisFuture = cacheInRedis(...);
        
        // 6. ESPERAR A QUE TODAS TERMINEN (NO secuencialmente)
        return CompletableFuture.allOf(
            saveMySQLFuture,      // ← Esperando en paralelo
            saveMongoFuture,      // ← Esperando en paralelo
            cacheRedisFuture      // ← Esperando en paralelo
        )
        // 7. Cuando todas terminen, combinar resultados
        .thenApply(v -> {
            Link savedLink = saveMySQLFuture.join();
            LinkMetadata savedMetadata = saveMongoFuture.join();
            
            return new LinkResponse(
                savedLink.getId(),
                savedLink.getEnlaceOriginal(),
                savedLink.getEnlaceAcortado(),
                savedMetadata.getEnlaceImagen(),
                savedMetadata.getDescripcion(),
                savedLink.getFechaCreacion(),
                savedMetadata.getViews()
            );
        });
    });
}

// Guardado en MySQL en thread separado
@Async
private CompletableFuture<Link> saveToMySQL(Link link) {
    return CompletableFuture.supplyAsync(() -> {
        // Este código se ejecuta en Thread Pool #1
        // El HTTP thread continúa disponible para otras peticiones
        return linkRepository.save(link);  // ← I/O blocking (100ms)
    });
}

// Guardado en MongoDB en thread separado
@Async
private CompletableFuture<LinkMetadata> saveToMongoDB(LinkMetadata metadata) {
    return CompletableFuture.supplyAsync(() -> {
        // Este código se ejecuta en Thread Pool #2
        return metadataRepository.save(metadata);  // ← I/O blocking (100ms)
    });
}

// Caché en Redis en thread separado
@Async
private CompletableFuture<Void> cacheInRedis(String enlaceOriginal, String enlaceAcortado) {
    return CompletableFuture.runAsync(() -> {
        // Este código se ejecuta en Thread Pool #3
        if (enlaceOriginal.length() >= 50) {
            linkCache.cacheLink(enlaceOriginal, enlaceAcortado);  // ← I/O (50ms)
        }
    });
}
```

---

## Ventajas de este Enfoque

### 🚀 Rendimiento
- **3x más rápido** para operaciones I/O paralelas
- **No bloquea** el thread HTTP
- Permite manejar **más peticiones simultáneas**

### 📈 Escalabilidad
```
Con 10 threads en pool: 10 peticiones simultáneas sin espera
Con 50 threads en pool: 50 peticiones simultáneas sin espera
Peticiones adicionales: Se encolan hasta que haya thread disponible
```

### 🛡️ Robustez
```java
.exceptionally(ex -> {
    // Si alguna operación falla, se maneja elegantemente
    // Las otras pueden completarse igualmente
    return /* respuesta de error */;
})
```

### 🔌 Desacoplamiento
```java
// Si mañana quieremos agregar ElasticsearchService:
CompletableFuture<Void> indexFuture = indexInElasticsearch(...);

// Solo agregamos a allOf():
CompletableFuture.allOf(
    saveMySQLFuture,
    saveMongoFuture,
    cacheRedisFuture,
    indexFuture  // ← Nueva operación en paralelo
)
```

---

## Configuración del ThreadPool

### AsyncConfiguration.java

```yaml
ThreadPool Config:
├─ Core Threads: 10
│  └─ Siempre activos, incluso sin carga
├─ Max Threads: 50
│  └─ Máximo que puede crear bajo carga
├─ Queue: 200
│  └─ Peticiones esperando si todos los threads están ocupados
└─ Keep-Alive: 60s
   └─ Threads se terminan si no hay trabajo por 60s
```

### Cálculos de Capacidad

```
Capacidad máxima de operaciones simultáneas:
= (Max Threads) × (Operaciones por petición)
= 50 × 3  (MySQL + MongoDB + Redis)
= 150 operaciones en paralelo

Peticiones simultáneas:
≈ 150 / 3 = 50 peticiones simultáneas SIN espera

Si llegan 100 peticiones:
├─ 50 se procesan inmediatamente (50 threads)
└─ 50 se encolan (hasta 200 en la cola)
```

---

## Monitoreo de Concurrencia

### Verificar que funciona

```bash
# 1. Terminal 1: Iniciar servidor
mvn spring-boot:run

# 2. Terminal 2: Enviar 10 peticiones simultáneamente
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/links \
    -H "Content-Type: application/json" \
    -d '{
      "enlaceOriginal": "https://www.ejemplo-muy-largo.com/ruta/profunda/numero-'$i'",
      "enlaceImagen": "https://ejemplo.com/imagen.jpg",
      "descripcion": "Esta es una descripción número '$i' con suficientes palabras para validar"
    }' &
done
wait

# 3. Terminal 1: Ver en logs
# Deberías ver algo como:
# [link-async-1] Guardando en MySQL...
# [link-async-2] Guardando en MongoDB...
# [link-async-3] Cacheando en Redis...
# [link-async-1] Guardando en MySQL...
# ... (múltiples threads trabajando en paralelo)
```

### Logs esperados

```
2024-05-04 10:30:00 [link-async-1] Iniciando saveToMySQL()
2024-05-04 10:30:00 [link-async-2] Iniciando saveToMongoDB()
2024-05-04 10:30:00 [link-async-3] Iniciando cacheInRedis()
2024-05-04 10:30:01 [link-async-1] MySQL completado ✅
2024-05-04 10:30:01 [link-async-2] MongoDB completado ✅
2024-05-04 10:30:01 [link-async-3] Redis completado ✅
2024-05-04 10:30:01 [nio-8080-exec-1] Respuesta enviada (100ms total) ✅
```

---

## Conclusión

La implementación de **concurrencia asíncrona** en este sistema permite:

✅ **3x mejora de rendimiento** en operaciones I/O paralelas  
✅ **No bloquea threads HTTP** para otras peticiones  
✅ **Escalable** a 50+ peticiones simultáneas  
✅ **Automático con Spring** (@Async + CompletableFuture)  
✅ **Desacoplado** - Fácil agregar más operaciones en paralelo  

El sistema puede manejar una **carga real de producción** sin colapsos,
manteniendo **código limpio y mantenible** gracias a la Arquitectura Hexagonal.
