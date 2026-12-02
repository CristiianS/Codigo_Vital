# Código Vital
Simulación académica de triaje. Solo datos ficticios; no es un sistema clínico.

## Ejecutar
Abrir esta carpeta (la que contiene pom.xml) en IntelliJ. JDK 21. Recargar Maven.
Crear configuración Maven, Command line: `clean jpro:run` (no javafx:run).
Mantener el proceso activo. Abrir manualmente http://localhost:8080/ si no se abre automáticamente.
Escritorio: `clean javafx:run`. Consola: ejecutar main de org.example.views.ConsoleApp.

## Acceso de demostración
admin / 1234 (Administrador), recepcion / 1234 (Recepcionista, sin permiso de eliminar).
Los archivos data/patients.dat y data/users.txt se crean al ejecutar. No usar datos reales.
La persistencia es local y para una sesión de demostración a la vez; no está diseñada para usuarios concurrentes ni publicación pública segura. Las claves son de demostración en texto plano.

## Capas
entities, repositories, services, views. Los cuatro pilares están señalados en el código. Admission tiene constructores sobrecargados. La GUI usa la misma ventana para evitar diálogos bloqueantes en JPro.

## Verificación
Compilación de entidades, repositorios, servicios y consola con JDK 21; arranque de consola y lectura del archivo en un segundo proceso. GUI y JPro pendientes de prueba en IntelliJ. El pom.xml se conserva de la versión previa. El diseño se aproxima a las referencias, no es una captura exacta. El PDF y los diagramas de entrega académica son entregables separados.

Actualización: navegación separada, historial con tarjetas y reloj de espera simulado. Los archivos antiguos conservan los registros; al migrar, los tiempos antiguos se limitan a 60 minutos. El reloj se guarda cada 30 segundos y al cerrar sesión; un cierre abrupto puede perder el último intervalo. Para conservar datos, copia data/ desde el proyecto anterior con el servidor detenido. No ejecutes dos instancias sobre el mismo archivo.

Actualización: gestión unificada con filtros; antecedentes editables; cronología de ingresos. Para un nuevo ingreso de un paciente atendido, use su mismo documento en Registrar pacientes.
