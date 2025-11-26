# PetHome Backend API

Microservicio Spring Boot para la gestión de mascotas de la aplicación PetHome Mobile.

## Tecnologías

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Security + JWT**
- **Spring Data JPA**
- **H2 Database** (en memoria)
- **Gradle**
- **SpringDoc OpenAPI 3** (Swagger)

## Requisitos Previos

- Java 17 o superior
- Gradle 8.x (o usar el wrapper incluido)

## Configuración

### Base de Datos H2

El proyecto está configurado para usar H2 Database en memoria. La base de datos se crea automáticamente al iniciar la aplicación y se carga con datos de prueba desde `data.sql`.

**Consola H2:** http://localhost:8080/h2-console

Credenciales:
- JDBC URL: `jdbc:h2:mem:pethomedb`
- Usuario: `sa`
- Contraseña: (vacío)

### Usuarios de Prueba

El sistema viene con dos usuarios pre-registrados:

1. **Carla Rojas**
   - Email: `carla.rojas@gmail.com`
   - Password: `123456`
   - Mascotas: Max, Luna, Rocky

2. **Test User**
   - Email: `test@test.com`
   - Password: `123456`
   - Mascotas: Bella, Milo

## Ejecución

### Usando Gradle Wrapper (Recomendado)

```bash
# Linux/Mac
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

### Usando Gradle instalado

```bash
gradle bootRun
```

La aplicación estará disponible en: **http://localhost:8080**

## Endpoints API

### Autenticación

#### Registrar nuevo usuario
```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "Juan Pérez",
  "email": "juan@example.com",
  "password": "123456"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "carla.rojas@gmail.com",
  "password": "123456"
}
```

Respuesta:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": "550e8400-e29b-41d4-a716-446655440001",
  "email": "carla.rojas@gmail.com",
  "name": "Carla Rojas",
  "role": "USER"
}
```

### Mascotas (Requiere Autenticación)

Todas las peticiones a `/api/pets/*` requieren el header:
```
Authorization: Bearer {token}
```

#### Obtener todas las mascotas del usuario
```http
GET /api/pets
Authorization: Bearer {token}
```

#### Obtener una mascota por ID
```http
GET /api/pets/{petId}
Authorization: Bearer {token}
```

#### Crear nueva mascota
```http
POST /api/pets
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Max",
  "species": "Dog",
  "breed": "Labrador",
  "age": 5,
  "weight": 30.5,
  "gender": "Male",
  "color": "Golden",
  "imageUrl": null
}
```

#### Actualizar mascota
```http
PUT /api/pets/{petId}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Max Updated",
  "species": "Dog",
  "breed": "Labrador Retriever",
  "age": 6,
  "weight": 32.0,
  "gender": "Male",
  "color": "Golden",
  "imageUrl": null
}
```

#### Eliminar mascota
```http
DELETE /api/pets/{petId}
Authorization: Bearer {token}
```

#### Obtener mascotas por especie
```http
GET /api/pets/species/{species}
Authorization: Bearer {token}
```

## Documentación API (Swagger)

La documentación interactiva de la API está disponible en:

- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

En Swagger puedes:
1. Ver todos los endpoints disponibles
2. Probar las peticiones directamente
3. Ver los esquemas de request/response

### Cómo usar Swagger con JWT

1. Haz login en `/api/auth/login`
2. Copia el token de la respuesta
3. Click en el botón "Authorize" en Swagger UI
4. Escribe: `Bearer {tu-token}` (sin las llaves)
5. Click en "Authorize"
6. Ahora puedes probar los endpoints protegidos

## Estructura del Proyecto

```
pethome-backend/
├── src/main/java/com/pethome/backend/
│   ├── config/           # Configuraciones (Security, CORS, OpenAPI)
│   ├── controller/       # REST Controllers
│   ├── dto/              # Data Transfer Objects
│   ├── entity/           # JPA Entities
│   ├── exception/        # Exception Handlers
│   ├── repository/       # JPA Repositories
│   ├── security/         # JWT Security
│   └── service/          # Business Logic
├── src/main/resources/
│   ├── application.properties
│   └── data.sql          # Datos iniciales
└── build.gradle
```

## CORS

El servidor está configurado para aceptar peticiones desde:
- `http://localhost:8080`
- `http://10.0.2.2:8080` (Android Emulator)
- Cualquier origen (*) - Solo para desarrollo

**Nota:** En producción, configurar orígenes específicos en `CorsConfig.java`

## Integración con Android

### Configuración en Android

1. **Para emulador Android:** Usar `http://10.0.2.2:8080`
2. **Para dispositivo físico:** Usar la IP local de tu máquina

### Ejemplo de Retrofit en Android

```kotlin
// RetrofitClient.kt
object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    
    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}

// PetApiService.kt
interface PetApiService {
    @GET("/api/pets")
    suspend fun getPets(@Header("Authorization") token: String): List<Pet>
    
    @POST("/api/pets")
    suspend fun createPet(
        @Header("Authorization") token: String,
        @Body pet: PetRequest
    ): Pet
}
```

## Testing

Los datos de prueba se cargan automáticamente desde `data.sql`:
- 2 usuarios con contraseña `123456` (BCrypt)
- 5 mascotas de ejemplo

## Próximos Pasos

1. **Migrar a PostgreSQL/MySQL** para producción
2. **Implementar upload de imágenes** (S3, Cloudinary)
3. **Añadir módulos:**
   - VeterinaryService API
   - Appointment API
   - Medicine Schedule API
4. **Deploy a AWS/Railway**
5. **Implementar refresh tokens**
6. **Añadir paginación** en listados

## Troubleshooting

### Puerto 8080 ocupado
```bash
# Cambiar puerto en application.properties
server.port=8081
```

### Problemas con Gradle
```bash
# Limpiar y reconstruir
./gradlew clean build

# Ejecutar sin caché
./gradlew bootRun --no-daemon
```

## Contacto

Para dudas o sugerencias, contactar al equipo de PetHome.
