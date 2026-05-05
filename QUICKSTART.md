# ⚡ QUICKSTART - Ejecutar en 5 minutos

## Prerequisitos (instalar si no tienes)

```bash
# Java 21
java -version

# Maven
mvn -version

# MySQL (en localhost:3306)
mysql --version

# MongoDB (en localhost:27017)
mongosh --version

# Redis (en localhost:6379)
redis-cli --version

# Node.js + npm
node -v && npm -v
```

---

## 🚀 Pasos de Ejecución

### 1️⃣ Preparar Bases de Datos (5 minutos)

```bash
# Terminal 1: MySQL
mysql -u root -p
# Ingresa contraseña: root

mysql> source c:\Users\panto\Downloads\Parcial2\dbs\script.sql;
mysql> exit;
```

```bash
# Terminal 2: MongoDB
mongosh

> use acortador_enlaces
> db.link_metadata.insertMany([
    {
      "_id": "ABC123",
      "enlaceAcortado": "ABC123",
      "enlaceImagen": "https://images.ejemplo.com/javascript.jpg",
      "descripcion": "Curso completo de JavaScript avanzado con ejemplos prácticos",
      "fechaCreacion": new Date(),
      "views": 0
    }
  ])
> exit
```

```bash
# Terminal 3: Redis
redis-server
# Dejar funcionando
```

---

### 2️⃣ Backend (2 minutos)

```bash
cd c:\Users\panto\Downloads\Parcial2

# Compilar y ejecutar
mvn clean package
mvn spring-boot:run

# O directamente
mvn spring-boot:run

# Esperado:
# Started DemoApplication in X.XXX seconds
# Tomcat started on port(s): 8080
```

---

### 3️⃣ Frontend (1 minuto)

```bash
cd c:\Users\panto\Downloads\Parcial2\frontend

npm install
npm run dev

# Esperado:
# VITE v... ready in XXX ms
# ➜ Local: http://localhost:3000
# ➜ press h + enter to show help
```

---

## ✅ Verificar que todo funciona

Abre navegador: **http://localhost:3000**

```
Deberías ver:
1. ✅ Página con 2 columnas
2. ✅ Formulario con 3 inputs en la izquierda
3. ✅ Tabla vacía en la derecha
4. ✅ Botón "🚀 ACORTAR"
```

### Test rápido

1. **Llenar formulario**:
   - Link: `https://www.ejemplo-muy-largo.com/ruta/profunda/con/parametros`
   - Imagen: `https://ejemplo.com/imagen.jpg`
   - Descripción: `Esta es una descripción con más de cinco palabras para validar correctamente`

2. **Presionar "ACORTAR"**
   - Esperar ~100ms
   - ✅ Deberías ver el código acortado (ej: "aBcD12")

3. **Verificar datos guardados**

```bash
# MySQL
mysql -u root -p1234 acortador_enlaces -e "SELECT enlace_acortado FROM enlaces;"
# Salida: aBcD12 ✅

# MongoDB
mongosh acortador_enlaces --eval "db.link_metadata.findOne({enlaceAcortado: 'aBcD12'})"
# Salida: { _id: 'aBcD12', enlaceImagen: ..., descripcion: ... } ✅

# Redis
redis-cli GET "link:https://www.ejemplo-muy-largo.com/..."
# Salida: "aBcD12" ✅ (si longitud >= 50)
```

---

## 🐛 Troubleshooting Rápido

### Error: "Connection refused" en MySQL
```bash
# Windows: Iniciar servicio MySQL
# Windows: Buscar "Services" → MySQL → Start

# Verificar
mysql -u root -p -e "SELECT 1"
```

### Error: "MongoServerSelectionError"
```bash
# Asegúrate de que mongod está corriendo
mongosh
# Debe conectar sin error
```

### Error: "Could not connect to Redis"
```bash
# Asegúrate de que redis-server está corriendo
redis-cli ping
# Debe responder: PONG
```

### Error: "Port 8080 already in use"
```bash
# Cambiar puerto en src/main/resources/application.yml
server:
  port: 8081  # En lugar de 8080

# Luego modificar frontend vite.config.js:
proxy: {
  '/api': 'http://localhost:8081'
}
```

### Error: "npm ERR! code ERESOLVE"
```bash
cd frontend
npm install --legacy-peer-deps
```

---

## 📡 API Rápida (Test sin Frontend)

```bash
# Crear enlace
curl -X POST http://localhost:8080/api/links \
  -H "Content-Type: application/json" \
  -d '{
    "enlaceOriginal": "https://www.ejemplo-muy-largo.com/ruta/profunda",
    "enlaceImagen": "https://ejemplo.com/imagen.jpg",
    "descripcion": "Esta es una descripción con más de cinco palabras"
  }'

# Obtener todos
curl http://localhost:8080/api/links

# Health check
curl http://localhost:8080/api/links/health
```

---

## 📚 Documentación Completa

- **README.md**: Instalación detallada y API
- **ARQUITECTURA_HEXAGONAL.md**: Explicación de patrones
- **CONCURRENCIA_EXPLICACION.md**: Cómo funciona la concurrencia
- **CHECKLIST.md**: Verificación de entregables

---

## 🎯 Lo Más Importante

| Componente | Status | Ubicación |
|-----------|--------|-----------|
| Backend | ✅ Running en 8080 | src/main/java |
| MySQL | ✅ Running en 3306 | dbs/script.sql |
| MongoDB | ✅ Running en 27017 | dbs/data_mongo.json |
| Redis | ✅ Running en 6379 | Terminal |
| Frontend | ✅ Running en 3000 | frontend/src |

---

## ⏱️ Timeline Estimado

```
Prerequisitos:         ✅ Ya instalado
Preparar BDs:          🕐 5 minutos
Ejecutar Backend:      🕐 2 minutos (espera compilación)
Ejecutar Frontend:     🕐 1 minuto
Test rápido:           🕐 1 minuto
TOTAL:                 🕐 9 minutos
```

---

**¡Listo!** Ahora puedes empezar a crear enlaces acortados. 🚀
