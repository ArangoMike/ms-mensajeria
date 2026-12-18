# ms-mensajeria

Microservicio de **mensajería** del reto *Plazoleta de comidas* (Pragma).
Envía los SMS de la plazoleta, por ejemplo el aviso al cliente de que su pedido está listo con su pin de seguridad.

## Stack
- Java 21 · Spring Boot 4.2 · Gradle 9
- AWS SDK for Java v2 (Amazon SNS)
- Spring Security · OAuth2 Resource Server (JWT RS256 con Nimbus)
- MapStruct · Lombok
- OpenAPI / Swagger (springdoc)
- JUnit 5 · Mockito · JaCoCo

No tiene base de datos.

## Arquitectura
Arquitectura hexagonal (puertos y adaptadores):

```
domain/          → modelo SmsMessage, caso de uso SendSmsUseCase y puertos (api / spi). Sin dependencias de frameworks.
application/     → DTO, handler y mapper.
infrastructure/  → REST y seguridad (entrada), adaptadores SNS y log (salida), configuración.
```

El puerto `ISmsSenderPort` tiene dos adaptadores y se elige uno con la propiedad `SMS_PROVIDER`:

| Valor | Adaptador | Uso |
|---|---|---|
| `log` (por defecto) | `LogSmsSenderAdapter` | Escribe el SMS en la consola. Para desarrollo, demo y tests. |
| `sns` | `SnsSmsSenderAdapter` | Envía el SMS real con Amazon SNS (tipo `Transactional`). |

## Cómo correrlo
**Requisitos:** JDK 21. Para `sns`, además una cuenta de AWS.

1. Copiar `.env.example` a `.env` y completar los valores.
2. Copiar la llave pública de `ms-plazoleta-usuarios` (solo la pública):
   ```
   mkdir keys
   copy ..\ms-plazoleta-usuarios\keys\public.pem keys\public.pem
   ```
3. Compilar y ejecutar pruebas:
   ```
   ./gradlew build
   ```
4. Ejecutar la aplicación (`MessagingApplication`) y abrir:
   http://localhost:8083/swagger-ui.html

### Envío real con Amazon SNS
1. Configurar credenciales con `aws configure` (o con las variables `AWS_ACCESS_KEY_ID` y `AWS_SECRET_ACCESS_KEY`). Las credenciales **no** van en el repositorio: el SDK las toma de la cadena de credenciales por defecto.
2. El usuario IAM necesita el permiso `sns:Publish`.
3. Las cuentas nuevas están en el **SMS sandbox**: en la consola de SNS → *Text messaging (SMS)* → *Sandbox destination phone numbers*, agregar y verificar el celular de destino.
4. En `.env`: `SMS_PROVIDER=sns` y `AWS_REGION` con la región donde verificaste el número.

Los números sin `+` se envían con el indicativo `SMS_DEFAULT_COUNTRY_CODE` (por defecto `+57`), porque SNS exige formato E.164.

## Endpoints
| Endpoint | Acceso |
|---|---|
| `POST /api/v1/sms` | Solo `EMPLOYEE` (lo invoca Plazoleta reenviando el token del empleado) |
| Swagger (`/swagger-ui.html`, `/v3/api-docs`) | Público |

Respuestas: `204` enviado, `400` datos inválidos, `401` sin token, `403` rol no permitido, `503` el proveedor no pudo enviarlo.

## Flujo de trabajo
- Una rama por historia de usuario (`feature/HU-XX-descripcion`), integrada por Pull Request.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/).
