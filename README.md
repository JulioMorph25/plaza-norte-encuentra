# Plaza Norte Encuentra

Aplicación Android académica de UPC para registrar objetos perdidos, consultar posibles coincidencias y coordinar su recuperación presencial con personal autorizado.

## Abrir y ejecutar

1. En Android Studio, abrir esta carpeta y esperar la sincronización de Gradle.
2. Usar el JDK integrado de Android Studio. Instalar Android SDK 37 si se solicita; mínimo de instalación: Android 8 (API 26).
3. En **Build Variants**, seleccionar **localDebug** para el módulo `app`.
4. Elegir un emulador o teléfono y ejecutar `app`.

Para probar AWS, elegir **cloudDebug** en lugar de `localDebug` y usar una cuenta real creada en `plaza_usuarios`. La URL de API Gateway está en `gradle.properties`; si cambia el laboratorio, actualizar `API_BASE_URL` y reconstruir la app. Las credenciales de demostración de la tabla siguiente solo funcionan en `localDebug`.

La versión local funciona sin AWS. Guarda los datos en el dispositivo, cifrados mediante Android Keystore. Las fotografías permanecen en el almacenamiento privado de la aplicación. Cerrar y abrir conserva los registros; borrar datos o desinstalar los elimina. Se solicita iniciar sesión al volver a abrir el proceso.

| Perfil de demostración | Correo | Contraseña |
|---|---|---|
| Visitante | visitante@demo.pe | Visitante123 |
| Personal autorizado | personal@demo.pe | Personal123 |

Estas cuentas y los reportes de ejemplo existen únicamente en el modo local. Los botones de demostración completan las credenciales. También se pueden registrar visitantes nuevos.

## Qué se puede probar

- Registro, inicio de sesión por rol y recuperación de contraseña simulada localmente con enlace de un solo uso.
- Reportes propios: crear, consultar y editar mientras estén en estado Registrado.
- Cámara y galería; fotografía opcional para pérdida y obligatoria para hallazgo.
- Posibles coincidencias por categoría y palabras del nombre/descripción; detalle e instrucciones de recuperación.
- Bandeja de notificaciones y avisos del dispositivo cuando se concede permiso.
- Personal: registrar hallazgos, buscar reportes y actualizar estados. Recuperado exige seleccionar el hallazgo y confirmar la verificación y entrega presencial.
- Validaciones, indicadores de carga, mensajes de error y restricciones por propietario y rol.

Las fotos iniciales usan ilustraciones de demostración; las fotos que se agregan se muestran realmente. El diseño reproduce los flujos y el estilo azul del prototipo, adaptados a componentes Android y pantallas con desplazamiento.

## Arquitectura y nube

Kotlin, Jetpack Compose, Navigation Compose, ViewModel, StateFlow, casos de uso y repositorios con inyección manual. Se siguieron los temas de las semanas 4 y 5 y el proyecto de clase como referencia, sin modificarlo.

El modo **cloudDebug** utiliza Retrofit y la HTTP API de API Gateway configurada en `gradle.properties`. Los servicios de usuarios, recuperación por código enviado con Brevo, fotografías privadas en S3, reportes, hallazgos y bandeja de avisos se desplegaron y probaron en el laboratorio. La URL del laboratorio puede caducar; actualiza `API_BASE_URL` si cambia. Las notificaciones push FCM y el registro remoto de dispositivos siguen pendientes. El modo local no depende de AWS.

- [Arquitectura del sistema](docs/ARQUITECTURA_SISTEMA_DOCUMENTO.md)
- [Organización del código por sprints](docs/SPRINTS_CODIGO.md)
- [Tablas, campos y endpoints](TABLAS_CAMPOS_ENDPOINTS.txt)

## Comandos de desarrollo

```powershell
.\gradlew.bat :app:assembleLocalDebug :app:testLocalDebugUnitTest
.\gradlew.bat :app:connectedLocalDebugAndroidTest -PisolatedUiTest=true
.\gradlew.bat :app:lintLocalDebug :app:lintCloudDebug :app:assembleCloudDebug
```

El APK local se genera en `app/build/outputs/apk/local/debug/`. No subir contraseñas, credenciales AWS, archivos privados de Firebase o configuración personal al repositorio.

### Organización por pantalla

Cada pantalla tiene su `Screen`, `ViewModel` y `UiState` dentro de `presentation/screens`. `presentation/common` contiene los componentes y el manejo común de operaciones; la sesión compartida guarda usuario y datos, sin mezclar los errores de las pantallas. `presentation/event` conecta los ViewModel con la navegación.

`data/remote/dto` separa todos los mensajes de la API de los modelos de dominio. `di/ModuloRed` configura Retrofit y los clientes HTTP; `di/AppContainer` proporciona repositorios, casos de uso y ViewModel con inyección manual (sin Hilt). Los contratos JSON de AWS y el almacenamiento local se conservan. Más detalles en `docs/ARQUITECTURA.md`.
