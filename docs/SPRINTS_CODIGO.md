# Organización del código por sprints

Esta clasificación relaciona las historias de usuario del TB1 con el código del repositorio. Los commits se prepararon al organizar el proyecto para la entrega; sus fechas no representan las fechas originales de desarrollo. Los archivos compartidos se asignan a infraestructura común o a la primera historia que los necesita. Las versiones ejecutables verificadas son las variantes finales `localDebug` y `cloudDebug`.

## Sprint 1: registro y almacenamiento

| Historia | Funcionalidad | Código principal |
|---|---|---|
| HU001 | Registro de visitante | `presentation/screens/registro`, `funUsuarios` |
| HU002 | Inicio de sesión según rol | `presentation/screens/login`, `presentation/screens/sesion`, `domain/usecase/IniciarSesion.kt` |
| HU003 | Recuperación de contraseña | `presentation/screens/recuperacion`, `funRecuperaciones` |
| HU004 | Registro de objeto perdido | `presentation/screens/formulario/FormularioObjeto*`, `funReportesPerdida` |
| HU006 | Registro de hallazgo por personal | `presentation/screens/formulario/FormularioHallazgoScreen.kt`, `funObjetosEncontrados` |
| HU007 | Persistencia local y conexión cloud | `data/local`, `data/repository`, `data/remote/api`, `di` |
| HU008 | Fotografías de cámara/galería y S3 | `presentation/common/SelectorFotografia.kt`, `funFotografias` |

## Sprint 2: edición y coincidencias

| Historia | Funcionalidad | Código principal |
|---|---|---|
| HU005 | Edición de reporte en estado Registrado | `presentation/screens/reportes/DetalleReporteVisitante.kt` y `domain/usecase/GuardarReportePerdido.kt` |
| HU009 | Cálculo de posibles coincidencias | `domain/validation/ComparadorObjetos.kt` y lógica de `funReportesPerdida`/`funNotificaciones` |
| HU010 | Consulta de coincidencias | `presentation/screens/coincidencias/Coincidencias*` |
| HU011 | Detalle de coincidencia y fotografía | `presentation/screens/coincidencias/DetalleCoincidencia*` |

## Sprint 3: avisos y seguimiento

| Historia | Funcionalidad | Código principal o estado |
|---|---|---|
| HU012 | Bandeja de avisos | `presentation/screens/notificaciones`, `funNotificaciones`. **Push FCM pendiente**. |
| HU013 | Seguimiento de reportes propios | `presentation/screens/reportes/MisReportesVisitante.kt`, `InicioVisitante.kt` |
| HU014 | Actualización de estado por personal | `presentation/screens/reportes/ActualizarReportePersonal.kt`, `GestionReportesPersonal.kt` |
| HU015 | Indicaciones para recuperación presencial | `presentation/screens/coincidencias/DetalleCoincidenciaScreen.kt` y pantallas de detalle |

Las historias comparten modelos, navegación, casos de uso, repositorios y funciones Lambda. Por ello, algunos archivos contienen código de más de una historia y aparecen citados en varios renglones. Cada archivo físico se registra una sola vez en Git. `plaza_dispositivos` está creada en AWS, pero no se declara como integración push terminada.
