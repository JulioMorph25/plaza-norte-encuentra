# Diagrama de arquitectura del sistema

Plaza Norte Encuentra es una aplicación Android desarrollada con el patrón **Modelo–Vista–ViewModel (MVVM)** y organizada según los principios de **Clean Architecture**. Esta combinación separa la interfaz, las reglas del negocio y el acceso a los datos, de modo que las pantallas no dependan directamente de los servicios de AWS.

En la **capa de presentación**, las pantallas de Jetpack Compose muestran la información y envían las acciones del usuario a los ViewModels. Estos mantienen el estado de la interfaz y ejecutan los casos de uso. La **capa de dominio** contiene los modelos, las validaciones, los casos de uso y el contrato `RepositorioPlaza`. La **capa de datos** implementa dicho contrato: `RepositorioPlazaRemoto` usa Retrofit y OkHttp para comunicarse con la API, mientras que `RepositorioPlazaLocal` proporciona almacenamiento local cifrado para la variante de pruebas. `AppContainer` conecta las dependencias mediante inyección manual por constructor.

En el entorno remoto, la aplicación envía solicitudes HTTPS a **Amazon API Gateway**, que las dirige a seis funciones **AWS Lambda**: usuarios, recuperación de contraseña, fotografías, reportes de pérdida, objetos encontrados y notificaciones. Las funciones validan las solicitudes, aplican las reglas y permisos del servidor y utilizan **Amazon DynamoDB** para almacenar los registros. Las imágenes se guardan de forma privada en **Amazon S3**; DynamoDB conserva su referencia. La recuperación de contraseña envía un código al correo mediante **Brevo**. La tabla `plaza_dispositivos` está creada, pero la integración de notificaciones push aún está pendiente.

**Figura. Arquitectura del sistema Plaza Norte Encuentra.** Las flechas muestran el recorrido principal de una acción desde la pantalla Android hasta los servicios externos.

![Diagrama de arquitectura del sistema Plaza Norte Encuentra](diagrama_arquitectura_sistema_v2.svg)
