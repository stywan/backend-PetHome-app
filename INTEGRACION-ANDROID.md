# 🤖 GUÍA DE INTEGRACIÓN CON ANDROID

Esta guía explica cómo conectar tu aplicación Android (PetHome Mobile) con el backend Spring Boot.

---

## 📋 PREREQUISITOS

1. ✅ Backend corriendo en `http://localhost:8080`
2. ✅ Android Studio instalado
3. ✅ Emulador o dispositivo físico

---

## 🔧 PASO 1: CONFIGURAR RETROFIT EN ANDROID

### **1.1 Actualizar dependencias en `app/build.gradle.kts`**

```kotlin
dependencies {
    // Retrofit (ya lo tienes)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    
    // OkHttp Interceptor (NUEVO - para logging y JWT)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Coroutines (ya lo tienes implícito)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}
```

---

## 🌐 PASO 2: CREAR LA CAPA DE RED

### **2.1 Crear `data/remote/ApiService.kt`**

```kotlin
package com.example.pethome.data.remote

import com.example.pethome.data.model.Pet
import retrofit2.http.*

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val password: String)
data class AuthResponse(
    val token: String,
    val type: String,
    val id: String,
    val email: String,
    val name: String,
    val role: String
)

data class PetRequest(
    val name: String,
    val species: String,
    val breed: String,
    val age: Int,
    val weight: Double,
    val gender: String,
    val color: String,
    val imageUrl: String? = null
)

interface AuthApiService {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse
    
    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse
}

interface PetApiService {
    @GET("/api/pets")
    suspend fun getPets(): List<Pet>
    
    @GET("/api/pets/{id}")
    suspend fun getPetById(@Path("id") petId: String): Pet
    
    @POST("/api/pets")
    suspend fun createPet(@Body pet: PetRequest): Pet
    
    @PUT("/api/pets/{id}")
    suspend fun updatePet(@Path("id") petId: String, @Body pet: PetRequest): Pet
    
    @DELETE("/api/pets/{id}")
    suspend fun deletePet(@Path("id") petId: String)
}
```

---

### **2.2 Crear `data/remote/RetrofitClient.kt`**

```kotlin
package com.example.pethome.data.remote

import com.example.pethome.data.SessionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Para emulador Android, usar 10.0.2.2 que apunta a localhost de tu PC
    private const val BASE_URL = "http://10.0.2.2:8080/"
    
    // Para dispositivo físico, usar la IP de tu máquina
    // private const val BASE_URL = "http://192.168.1.100:8080/"
    
    private lateinit var sessionManager: SessionManager
    
    fun initialize(sessionManager: SessionManager) {
        this.sessionManager = sessionManager
    }
    
    private val authInterceptor = Interceptor { chain ->
        val token = runBlocking {
            // Obtener token del SessionManager
            sessionManager.authToken.first()
        }
        
        val request = chain.request().newBuilder()
        
        if (!token.isNullOrEmpty()) {
            request.addHeader("Authorization", "Bearer $token")
        }
        
        chain.proceed(request.build())
    }
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()
    
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    val authApi: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }
    
    val petApi: PetApiService by lazy {
        retrofit.create(PetApiService::class.java)
    }
}
```

---

## 💾 PASO 3: ACTUALIZAR SessionManager

### **3.1 Modificar `data/SessionManager.kt`**

Añadir soporte para guardar el token JWT:

```kotlin
package com.example.pethome.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")

class SessionManager(private val context: Context) {
    companion object {
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")  // NUEVO
    }

    // NUEVO: Guardar token
    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[AUTH_TOKEN_KEY] = token
        }
    }
    
    // NUEVO: Leer token
    val authToken: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[AUTH_TOKEN_KEY]
        }

    suspend fun saveUserSession(userId: String, email: String, name: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
            preferences[USER_EMAIL_KEY] = email
            preferences[USER_NAME_KEY] = name
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    val userId: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[USER_ID_KEY] }

    val userEmail: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[USER_EMAIL_KEY] }

    val userName: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[USER_NAME_KEY] }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[USER_ID_KEY] != null && preferences[AUTH_TOKEN_KEY] != null
        }
}
```

---

## 🔄 PASO 4: ACTUALIZAR AuthRepository

### **4.1 Modificar `repository/AuthRepository.kt`**

```kotlin
package com.example.pethome.repository

import com.example.pethome.data.SessionManager
import com.example.pethome.data.model.User
import com.example.pethome.data.remote.LoginRequest
import com.example.pethome.data.remote.RegisterRequest
import com.example.pethome.data.remote.RetrofitClient

class AuthRepository(private val sessionManager: SessionManager) {

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = RetrofitClient.authApi.login(LoginRequest(email, password))
            
            // Guardar token y datos de usuario
            sessionManager.saveAuthToken(response.token)
            sessionManager.saveUserSession(
                userId = response.id,
                email = response.email,
                name = response.name
            )
            
            val user = User(
                id = response.id,
                email = response.email,
                name = response.name
            )
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, password: String, name: String): Result<User> {
        return try {
            val response = RetrofitClient.authApi.register(
                RegisterRequest(name, email, password)
            )
            
            // Guardar token y datos de usuario
            sessionManager.saveAuthToken(response.token)
            sessionManager.saveUserSession(
                userId = response.id,
                email = response.email,
                name = response.name
            )
            
            val user = User(
                id = response.id,
                email = response.email,
                name = response.name
            )
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}
```

---

## 🐾 PASO 5: ACTUALIZAR PetRepository (HÍBRIDO)

### **5.1 Modificar `repository/PetRepository.kt`**

Estrategia: **Online-first con fallback a caché local**

```kotlin
package com.example.pethome.repository

import com.example.pethome.data.dao.PetDao
import com.example.pethome.data.model.Pet
import com.example.pethome.data.remote.PetRequest
import com.example.pethome.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID

class PetRepository(private val petDao: PetDao) {

    // Obtener mascotas: Intenta API, si falla usa Room
    fun getPetsByUser(userId: String): Flow<List<Pet>> = flow {
        try {
            // Intenta obtener de la API
            val remotePets = RetrofitClient.petApi.getPets()
            
            // Actualiza caché local
            petDao.deleteAll() // Limpiar primero
            remotePets.forEach { petDao.insertPet(it) }
            
            emit(remotePets)
        } catch (e: Exception) {
            // Si falla, usa datos locales
            val localPets = petDao.getPetsByUser(userId).first()
            emit(localPets)
        }
    }

    suspend fun addPet(pet: Pet): Result<Pet> {
        return try {
            val request = PetRequest(
                name = pet.name,
                species = pet.species,
                breed = pet.breed,
                age = pet.age,
                weight = pet.weight,
                gender = pet.gender,
                color = pet.color,
                imageUrl = pet.imageUrl
            )
            
            // Crear en API
            val createdPet = RetrofitClient.petApi.createPet(request)
            
            // Guardar en caché local
            petDao.insertPet(createdPet)
            
            Result.success(createdPet)
        } catch (e: Exception) {
            // Si falla, guardar solo local (sincronizar después)
            val petWithId = pet.copy(id = UUID.randomUUID().toString())
            petDao.insertPet(petWithId)
            Result.success(petWithId)
        }
    }

    suspend fun updatePet(pet: Pet): Result<Pet> {
        return try {
            val request = PetRequest(
                name = pet.name,
                species = pet.species,
                breed = pet.breed,
                age = pet.age,
                weight = pet.weight,
                gender = pet.gender,
                color = pet.color,
                imageUrl = pet.imageUrl
            )
            
            // Actualizar en API
            val updatedPet = RetrofitClient.petApi.updatePet(pet.id, request)
            
            // Actualizar caché local
            petDao.updatePet(updatedPet)
            
            Result.success(updatedPet)
        } catch (e: Exception) {
            // Si falla, actualizar solo local
            petDao.updatePet(pet)
            Result.success(pet)
        }
    }

    suspend fun deletePet(petId: String): Result<Unit> {
        return try {
            // Eliminar de API
            RetrofitClient.petApi.deletePet(petId)
            
            // Eliminar de caché local
            petDao.deletePetById(petId)
            
            Result.success(Unit)
        } catch (e: Exception) {
            // Si falla, eliminar solo local
            petDao.deletePetById(petId)
            Result.success(Unit)
        }
    }

    suspend fun getPetById(petId: String): Pet? {
        return try {
            RetrofitClient.petApi.getPetById(petId)
        } catch (e: Exception) {
            petDao.getPetById(petId)
        }
    }
}
```

---

## 🚀 PASO 6: INICIALIZAR EN MainActivity

### **6.1 Modificar `MainActivity.kt`**

```kotlin
package com.example.pethome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.pethome.data.SessionManager
import com.example.pethome.data.remote.RetrofitClient
import com.example.pethome.navigation.NavGraph
import com.example.pethome.ui.theme.PetHomeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // IMPORTANTE: Inicializar Retrofit con SessionManager
        val sessionManager = SessionManager(applicationContext)
        RetrofitClient.initialize(sessionManager)
        
        setContent {
            PetHomeTheme {
                NavGraph()
            }
        }
    }
}
```

---

## ✅ PASO 7: TESTING

### **7.1 Probar Login**
1. Ejecuta el backend: `./gradlew bootRun`
2. Ejecuta la app Android
3. Intenta login con: `carla.rojas@gmail.com` / `123456`

### **7.2 Verificar en Logcat**
Deberías ver logs de Retrofit con las peticiones HTTP:
```
D/OkHttp: --> POST http://10.0.2.2:8080/api/auth/login
D/OkHttp: {"email":"carla.rojas@gmail.com","password":"123456"}
D/OkHttp: <-- 200 http://10.0.2.2:8080/api/auth/login
```

---

## 🐛 TROUBLESHOOTING

### **Error: Unable to resolve host**
- Verifica que el backend esté corriendo
- Para emulador, usa `10.0.2.2` (NO `localhost`)
- Para dispositivo físico, usa la IP de tu PC en la misma red

### **Error 401 Unauthorized**
- El token JWT no se está enviando correctamente
- Verifica que `authInterceptor` esté configurado
- Revisa que el token se guardó en DataStore

### **Error: Connection refused**
- El puerto 8080 está ocupado o el backend no está corriendo
- Ejecuta: `curl http://localhost:8080/api/auth/login` desde terminal

---

## 📱 CONFIGURACIÓN PARA DISPOSITIVO FÍSICO

Si usas un dispositivo físico conectado a la misma red WiFi:

1. Obtén la IP de tu PC:
   ```bash
   # Mac/Linux
   ifconfig | grep inet
   
   # Windows
   ipconfig
   ```

2. Actualiza `BASE_URL` en `RetrofitClient.kt`:
   ```kotlin
   private const val BASE_URL = "http://192.168.1.100:8080/"  // Tu IP
   ```

3. Asegúrate de que el firewall permita conexiones en puerto 8080

---

## 🎯 PRÓXIMOS PASOS

Una vez que funcione el login:

1. ✅ Probar CRUD de mascotas
2. ✅ Implementar sincronización periódica (WorkManager)
3. ✅ Añadir indicadores de carga (loading states)
4. ✅ Manejar errores de red (Snackbar/Toast)
5. ✅ Añadir pull-to-refresh

---

**¡Listo para integrar!** 🚀
