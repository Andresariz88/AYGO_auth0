# 📘 Zero Trust Message Feed (Spring Boot + Auth0)

## 📌 1. Descripción general

Este proyecto implementa un **message feed** compuesto por:

### **Cliente (HTML + JS + CSS)**

* Caja de texto para escribir mensajes.
* Botón para enviarlos al backend de forma asíncrona.
* Lista de los últimos 10 mensajes.
* Obtiene un **JWT de Auth0** y lo envía en cada request.

### **Backend (Spring Boot)**

* Recibe mensajes enviados por el cliente.
* Guarda cada mensaje como JSON en memoria con:

    * `message`
    * `clientIp`
    * `timestamp`
* Devuelve los últimos 10 mensajes.
* Expone un API REST protegida usando **Autorización con JWT (Auth0)**.

Este proyecto se desarrolla en dos fases:

1. **Versión sin seguridad**
2. **Versión con Zero Trust + Auth0 (JWT Resource Server)**

---

## 📌 2. Arquitectura

### 🔹 **Componentes**

| Componente    | Tecnología  | Rol                                               |
| ------------- | ----------- | ------------------------------------------------- |
| Cliente web   | HTML + JS   | Interfaz simple para escribir y ver mensajes      |
| API Backend   | Spring Boot | Recibe mensajes, guarda estado y expone endpoints |
| Auth Provider | Auth0       | Emite tokens JWT para autorización                |

---

## 📌 3. Diagrama de arquitectura

```
┌───────────────────┐         ┌──────────────────────────────────────────┐
│    Cliente Web     │         │              Spring Boot API            │
│  (HTML + JS + CSS) │         │             /api/messages/*             │
└─────────┬──────────┘         └───────────────┬─────────────────────────┘
          │                                    │
          │ 1. Pide token a Auth0              │
          │----------------------------------->│
          │                                    │
          │ 2. Recibe JWT                      │
          │<-----------------------------------│
          │                                    │
          │ 3. Envía mensaje con Authorization: Bearer <token>  
          │------------------------------------------>│
          │                                           │
          │ 4. API valida JWT con JWKS de Auth0        │
          │                                           │
          │ 5. API responde últimos 10 mensajes        │
          │<------------------------------------------│
```

---

## 📌 4. Endpoints del backend

### **POST /api/messages**

Recibe un mensaje del cliente.

Body:

```json
{
  "message": "Hola mundo"
}
```

Spring agrega:

* IP del cliente
* timestamp
* lo agrega a la lista de los 10 últimos mensajes

### **GET /api/messages**

Devuelve los 10 mensajes más recientes:

Ejemplo:

```json
[
  {
    "message": "Hola",
    "clientIp": "192.168.0.10",
    "timestamp": "2025-01-01T10:20:30"
  }
]
```

---

## 📌 5. Seguridad — Zero Trust con Auth0

Después de implementar la versión sin seguridad, se aplica **Zero Trust**:

### ✔ Cada request debe traer un JWT válido

No se confía en sesiones, IP, cookies ni estados previos.

### ✔ Spring Boot valida estrictamente:

* **Firma** del token usando JWKS de Auth0
* **Issuer (`iss`)**
* **Audience (`aud`)**
* **Expiración (`exp`)**
* Sin confianza implícita.

### ✔ Resource Server sin estado

Spring Security **no guarda sesiones**.
Cada request se valida de forma independiente.

### ✔ Cliente separado del backend

El cliente obtiene el token desde Auth0 directamente.
El backend no maneja autenticación ni usuarios.

---

## 📌 6. SecurityConfig usado en el backend

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${auth0.audience}")
    private String audience;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuer;

    @Bean
    JwtDecoder jwtDecoder() {
        NimbusJwtDecoder jwtDecoder = JwtDecoders.fromOidcIssuerLocation(issuer);
        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(issuer);
        OAuth2TokenValidator<Jwt> audienceValidator = new AudienceValidator(audience);
        OAuth2TokenValidator<Jwt> withBoth = new DelegatingOAuth2TokenValidator<>(withIssuer, audienceValidator);

        jwtDecoder.setJwtValidator(withBoth);
        return jwtDecoder;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/messages/**").authenticated()
                        .anyRequest().permitAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
```

---

## 📌 7. Cliente Web (JavaScript)

```js
fetch("/api/messages", {
    method: "POST",
    headers: {
        "Authorization": "Bearer " + token,
        "Content-Type": "application/json"
    },
    body: JSON.stringify({ message })
})
```

---

## 📌 8. ¿Cómo esto aplica Zero Trust?

### 🔐 1. **Never trust, always verify**

Cada request valida firma, issuer, audience y expiración del token.

### 🔒 2. **Autenticación y autorización en cada petición**

Sin sesiones, sin cookies. Todo es stateless.

### 🧱 3. **Superficie mínima expuesta**

Solo existe `/api/messages`.
El login ocurre en Auth0, no en el backend.

### 🔑 4. **Separación de cliente y API**

El cliente obtiene el JWT.
El backend solo consume tokens, nunca los genera.

### 🧼 5. **Menos responsabilidades, más seguridad**

Auth0 se encarga de:

* gestión de usuarios
* emisión de tokens
* firmas
* rotación de claves (JWKS)

El backend solo valida.

---

## 📌 9. Cómo correr el proyecto

### 1. Corre Spring Boot:

```bash
./mvnw spring-boot:run
```

### 2. Abre el cliente

```
http://localhost:8080/index.html
```

### 3. Inicia sesión con Auth0 y obtén el token

El cliente lo guardará y comenzará a enviar mensajes autorizados.

---

## 📌 10. Reflexión final

Este proyecto demuestra cómo un sistema **simple** puede aplicar principios **reales de Zero Trust**:

* Las aplicaciones no deben confiar en la red interna.
* La identidad (JWT) importa más que la ubicación.
* La autorización debe ser explícita y constante.
* La superficie de ataque se reduce delegando la autenticación a un proveedor confiable.
* La arquitectura desacoplada permite escalar y auditar fácilmente.
