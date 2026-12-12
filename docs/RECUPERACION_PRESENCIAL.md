# HU015 · Indicaciones para recuperar una pertenencia

La aplicación muestra las posibles coincidencias entre un reporte de pérdida y los objetos registrados por el personal. Una coincidencia es preliminar y no confirma la propiedad del objeto.

El visitante consulta los detalles de la coincidencia y acude al personal autorizado de Plaza Norte para verificar su pertenencia. El personal revisa el reporte y el hallazgo, y registra la entrega mediante la actualización del reporte a `RECUPERADO`. Esta operación exige la confirmación de la verificación presencial y el identificador del objeto encontrado. La función `funReportesPerdida` actualiza el reporte y marca el hallazgo como no disponible dentro de una transacción de DynamoDB.

La explicación para el visitante está integrada en `presentation/screens/coincidencias/DetalleCoincidenciaScreen.kt`. Esta pantalla también implementa el detalle requerido por HU011; por ello, el archivo se incorporó una sola vez al historial de Git y se comparte entre ambas historias.
