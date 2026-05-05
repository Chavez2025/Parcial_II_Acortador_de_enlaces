# 📖 GUÍA DE REFERENCIA - Estructura y Componentes

## 🏗️ Arquitectura Hexagonal - Mapa Visual

```
┌─────────────────────────────────────────────────────┐
│                    FRONTEND (React)                  │
│  LinkShortenerForm.jsx + LinksList.jsx              │
└────────────────────┬────────────────────────────────┘
                     │ HTTP REST
                     ↓
┌─────────────────────────────────────────────────────┐
│         INFRASTRUCTURE - Input Adapter              │
│              LinkController.java                     │
│  POST/GET /api/links endpoints                      │
└────────────────────┬────────────────────────────────┘
                     │
                     ↓
┌─────────────────────────────────────────────────────┐
│      APPLICATION - Service Layer                    │
│    LinkApplicationService.java ⭐ CONCURRENCIA     │
│  - Orquesta validaciones                            │
│  - Ejecuta guardado paralelo (CompletableFuture)   │
│  - Implementa lógica de negocio                     │
└────────────┬─────────────────────────────┬──────────┘
             │                             │
    ┌────────┴──────────┐       ┌──────────┴─────────┐
    │ ValidationService │       │Base62EncoderService │
    │ - isValidUrl()    │       │- generateHash()    │
    │ - isValidDesc()   │       │- encode/decode()   │
    └───────────────────┘       └────────────────────┘
             │
             ↓
┌─────────────────────────────────────────────────────┐
│      DOMAIN LAYER - Business Logic                  │
│  (Sin dependencias de frameworks)                   │
│                                                      │
│  Puertos (Interfaces):                             │
│  ├─ LinkRepositoryPort     (para MySQL)            │
│  ├─ LinkMetadataRepositoryPort (para MongoDB)      │
│  └─ LinkCachePort          (para Redis)            │
│                                                      │
│  Entidades:                                        │
│  ├─ Link               (MySQL)                      │
│  └─ LinkMetadata       (MongoDB)                    │
│                                                      │
│  DTOs:                                             │
│  ├─ CreateLinkRequest                              │
│  └─ LinkResponse                                   │
└────────────┬──────────────────────────────┬────────┘
             │                              │
    ┌────────┴─────────┐         ┌──────────┴──────────┐
    │ Implementaciones  │         │                     │
    │ (Adaptadores)    │         │ (Output Adapters)   │
    ↓                  ↓         ↓                      ↓
┌─────────────────────────────────────────────────────┐
│    INFRASTRUCTURE - Output Adapters                 │
│                                                      │
│  MySQL:                                            │
│  ├─ LinkJpaRepository (Spring Data JPA)            │
│  └─ LinkRepositoryAdapter (→ LinkRepositoryPort)   │
│                                                      │
│  MongoDB:                                          │
│  ├─ LinkMetadataMongoRepository                    │
│  └─ LinkMetadataRepositoryAdapter                  │
│                                                      │
│  Redis:                                            │
│  └─ LinkCacheAdapter (→ LinkCachePort)             │
│                                                      │
│  Configuración:                                    │
│  ├─ AsyncConfiguration (ThreadPool @Async)         │
│  └─ RedisConfiguration (StringRedisTemplate)       │
└─────────────────────────────────────────────────────┘
             ↓
    ┌────────┼────────┐
    ↓        ↓        ↓
  MySQL  MongoDB   Redis
```

---

## 📂 Árbol de Archivos Importante

```
src/main/java/com/example/demo/

DOMAIN (Lógica pura, sin frameworks)
└── domain/
    ├── entity/
    │   ├── Link.java                    ← Entidad MySQL
    │   └── LinkMetadata.java            ← Entidad MongoDB
    ├── ports/                           ← Interfaces/Contratos
    │   ├── LinkRepositoryPort.java      ← Puerto para MySQL
    │   ├── LinkMetadataRepositoryPort.java
    │   └── LinkCachePort.java           ← Puerto para Redis
    └── dto/                             ← Transfer Objects
        ├── CreateLinkRequest.java
        └── LinkResponse.java

APPLICATION (Orquestación y Servicios)
└── application/
    └── service/
        ├── LinkApplicationService.java  ⭐ Concurrencia
        ├── ValidationService.java       ← Validaciones
        └── Base62EncoderService.java    ← Generador hash

INFRASTRUCTURE (Implementaciones concretas)
└── infrastructure/
    ├── adapters/
    │   ├── input/
    │   │   └── rest/
    │   │       └── LinkController.java  ← REST Endpoints
    │   └── output/
    │       └── persistence/
    │           ├── mysql/
    │           │   ├── LinkJpaRepository.java
    │           │   └── LinkRepositoryAdapter.java
    │           ├── mongodb/
    │           │   ├── LinkMetadataMongoRepository.java
    │           │   └── LinkMetadataRepositoryAdapter.java
    │           └── redis/
    │               └── LinkCacheAdapter.java
    └── config/
        ├── AsyncConfiguration.java      ← ThreadPool
        └── RedisConfiguration.java
```

---

## 🔑 Componentes Clave

### 1. LinkApplicationService.java ⭐

**Responsabilidad**: Orquestar la creación de enlaces con concurrencia

**Métodos principales**:
```java
public CompletableFuture<LinkResponse> createShortLink(CreateLinkRequest request)
// → Valida, genera hash, ejecuta 3 BDs en paralelo

public CompletableFuture<List<LinkResponse>> getAllLinks()
// → Obtiene todos los enlaces combinando MySQL y MongoDB

@Async
private CompletableFuture<Link> saveToMySQL(Link link)
// → Guarda en thread pool separado

@Async
private CompletableFuture<LinkMetadata> saveToMongoDB(LinkMetadata metadata)
// → Guarda en thread pool separado

@Async
private CompletableFuture<Void> cacheInRedis(String original, String shortened)
// → Cachea si length >= 50, en thread pool separado
```

---

### 2. ValidationService.java

**Responsabilidad**: Validar datos de entrada

**Métodos**:
```java
static boolean isValidUrl(String url)
// → Valida que sea URL válida

static boolean isValidDescription(String description)
// → Valida: 5+ palabras, ≤500 caracteres

static int getWordCount(String description)
// → Cuenta palabras
```

---

### 3. Base62EncoderService.java

**Responsabilidad**: Generar códigos únicos

**Métodos**:
```java
static String generateHash()
// → Genera 6-8 caracteres aleatorios en Base62

static String generateUniqueHash(Set<String> existing)
// → Genera hash verificando unicidad

static String encode(long number)
// → Convierte número a Base62

static long decode(String encoded)
// → Convierte Base62 a número
```

---

### 4. LinkController.java

**Responsabilidad**: Exponer endpoints REST

**Endpoints**:
```
POST   /api/links                    → Crear enlace
GET    /api/links                    → Obtener todos
GET    /api/links/{shortCode}        → Obtener uno
GET    /api/links/health             → Health check
```

---

### 5. Adaptadores (Implementations)

#### MySQL (LinkRepositoryAdapter)
```java
implements LinkRepositoryPort
// Delega a LinkJpaRepository (Spring Data)
// Guarda/obtiene de tabla 'enlaces'
```

#### MongoDB (LinkMetadataRepositoryAdapter)
```java
implements LinkMetadataRepositoryPort
// Delega a LinkMetadataMongoRepository
// Guarda/obtiene de colección 'link_metadata'
```

#### Redis (LinkCacheAdapter)
```java
implements LinkCachePort
// Usa StringRedisTemplate
// Cachea si length >= 50, TTL 7 días
```

---

## 🔄 Flujo de una Petición

### Crear Enlace: POST /api/links

```
1. Client (React)
   └─ POST http://localhost:3000/api/links
      {enlaceOriginal, enlaceImagen, descripcion}

2. LinkController.createLink()
   └─ Delega a LinkApplicationService.createShortLink()

3. LinkApplicationService.createShortLink()
   a) Validar
      ├─ ValidationService.isValidUrl(original)
      ├─ ValidationService.isValidUrl(imagen)
      └─ ValidationService.isValidDescription(desc)
   
   b) Generar hash
      └─ Base62EncoderService.generateHash()
   
   c) Crear entidades
      ├─ new Link(original, hash)
      └─ new LinkMetadata(hash, imagen, desc)
   
   d) Ejecutar en paralelo (CompletableFuture.allOf)
      ├─ saveToMySQL(link)        @Async → Thread #1
      │  └─ LinkRepositoryAdapter.save()
      │     └─ LinkJpaRepository.save()
      │
      ├─ saveToMongoDB(metadata)  @Async → Thread #2
      │  └─ LinkMetadataRepositoryAdapter.save()
      │     └─ LinkMetadataMongoRepository.save()
      │
      └─ cacheInRedis(original)   @Async → Thread #3
         └─ LinkCacheAdapter.cacheLink()
            └─ si length >= 50: redisTemplate.set()
   
   e) thenApply() → Combinar resultados
      └─ Construir LinkResponse

4. ResponseEntity.status(201).body(response)
   └─ HTTP 201 Created + JSON response

5. Client recibe
   └─ Actualiza tabla con el nuevo enlace
      └─ Muestra código acortado
```

---

## ⚙️ Configuraciones

### application.yml (Conexiones)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/link_shortener_db
    username: root
    password: root
  
  data:
    mongodb:
      uri: mongodb://localhost:27017/link_shortener_db
  
  redis:
    host: localhost
    port: 6379
    database: 0
```

### AsyncConfiguration.java (ThreadPool)

```java
@Bean
public Executor taskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(10);      // Min threads
    executor.setMaxPoolSize(50);       // Max threads
    executor.setQueueCapacity(200);    // Queue size
    executor.setKeepAliveSeconds(60);  // Timeout
    return executor;
}
```

---

## 📊 Modelos de Datos

### MySQL: tabla 'enlaces'
```sql
CREATE TABLE enlaces (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  enlace_original TEXT NOT NULL,
  enlace_acortado VARCHAR(8) NOT NULL UNIQUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  version BIGINT DEFAULT 0
);
```

**Ejemplo**:
```
id | enlace_original | enlace_acortado | fecha_creacion | version
1  | https://...long | aBcD12         | 2024-05-04...  | 0
```

### MongoDB: colección 'link_metadata'
```javascript
{
  "_id": "aBcD12",
  "enlaceAcortado": "aBcD12",
  "enlaceImagen": "https://...",
  "descripcion": "Descripción...",
  "fechaCreacion": ISODate("2024-05-04..."),
  "views": 0
}
```

### Redis: keys
```
Clave: "link:https://www.ejemplo-muy-largo.com/..."
Valor: "aBcD12"
TTL: 604800 segundos (7 días)
```

---

## 🔀 Flujo de Validación

```
CreateLinkRequest
    ↓
LinkController.createLink()
    ↓
LinkApplicationService.createShortLink()
    ↓
ValidationService.isValidUrl(original)
    ├─ try: new URL(urlString) ✓
    └─ startsWith("http://" || "https://") ✓
    ↓
ValidationService.isValidUrl(imagen)
    ├─ try: new URL(urlString) ✓
    └─ startsWith("http://" || "https://") ✓
    ↓
ValidationService.isValidDescription(desc)
    ├─ Not null/empty ✓
    ├─ Length <= 500 ✓
    └─ Word count >= 5 ✓
    ↓
✅ Validaciones exitosas → Procesar
❌ Falla → ResponseEntity 400 Bad Request
```

---

## 🧵 Concurrencia - Detalles

### Sin @Async (Bloqueante)
```
HTTP Thread: ━━━ saveMySQL() ━━━ saveMongo() ━━━ cacheRedis() ━━━►
            100ms            100ms            50ms
            Total: 250ms ❌ (thread bloqueado)
```

### Con @Async (No bloqueante)
```
HTTP Thread: ━━━ dispatch tasks ━━━ (libre para otras peticiones) ━━━►
             
Pool Thread 1: saveMySQL() ━━━►
              100ms
              
Pool Thread 2: saveMongo() ━━━►
              100ms
              
Pool Thread 3: cacheRedis() ━━►
              50ms
              
Total: max(100,100,50) = 100ms ✅
```

---

## 🎯 Puntos de Entrada (Entry Points)

1. **Frontend**: http://localhost:3000
2. **Backend API**: http://localhost:8080
3. **Health Check**: http://localhost:8080/api/links/health

---

## 📝 Archivos de Configuración

| Archivo | Propósito |
|---------|-----------|
| pom.xml | Dependencias Maven |
| application.yml | Config de BDs y servidor |
| .gitignore | Archivos a ignorar en Git |
| vite.config.js | Config de Vite (frontend) |
| package.json | Dependencias npm |

---

## 🔍 Dónde Buscar...

| Necesito... | Está en... |
|-----------|----------|
| Entidades | domain/entity/ |
| Interfaces | domain/ports/ |
| Servicios de negocio | application/service/ |
| Endpoints REST | infrastructure/adapters/input/rest/ |
| Conexiones BD | infrastructure/adapters/output/persistence/ |
| Validaciones | ValidationService.java |
| Caché | LinkCacheAdapter.java + Redis |
| Concurrencia | LinkApplicationService.java + AsyncConfiguration |

---

## 📚 Documentación

- **README.md**: Instrucciones de instalación
- **ARQUITECTURA_HEXAGONAL.md**: Patrones y diseño
- **CONCURRENCIA_EXPLICACION.md**: Detalles técnicos
- **QUICKSTART.md**: Ejecución rápida
- **Este archivo**: Referencia rápida

---

## 🚀 Resumen Ejecutivo

| Aspecto | Detalles |
|--------|---------|
| **Arquitectura** | Hexagonal (Domain/Application/Infrastructure) |
| **Concurrencia** | CompletableFuture + @Async |
| **Bases de Datos** | MySQL (JPA) + MongoDB + Redis |
| **Frontend** | React 18+ con Vite |
| **Validaciones** | URLs, descripción (5+ palabras, ≤500 chars) |
| **Hash** | Base62 de 6-8 caracteres |
| **Caché** | Redis si length >= 50 (TTL 7 días) |
| **ThreadPool** | 10 core, 50 max, 200 queue |
| **API REST** | POST/GET /api/links |
| **Status** | ✅ Completo y funcional |

---

¡Ahora entiendes toda la estructura! 🎓
