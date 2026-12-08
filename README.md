# StudyBloom para Android

Proyecto Android nativo (Java) con el nombre **StudyBloom**.

## Incluye
- Pantalla de inicio con el nombre **Grecia Mellado Juárez**.
- Lista de tareas: agregar, marcar como completadas y eliminar.
- Calendario para consultar tareas por fecha.
- Zona de estudio con temporizador Pomodoro de 25 minutos y descanso de 5 minutos.
- Seguimiento del progreso.
- Horario de clases de ejemplo.
- Guardado local de tareas en el dispositivo.

## Cómo generar e instalar el APK
Este paquete contiene el proyecto fuente; no contiene un APK compilado.
1. Instala Android Studio en una computadora.
2. Abre la carpeta `StudyBloom_Android` desde Android Studio.
3. Espera a que Gradle sincronice el proyecto.
4. Conecta un teléfono Android con depuración USB activada o usa un emulador.
5. Selecciona **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Android Studio generará `app-debug.apk` en `app/build/outputs/apk/debug/`.
7. Copia ese APK al teléfono y ábrelo para instalarlo. Si Android lo solicita, permite instalar aplicaciones desde esa fuente.

Requisitos: Android Studio reciente, JDK 17 o superior y Android SDK 35. El proyecto usa Android Gradle Plugin 8.7.3.

## Nota
El horario de clases está cargado con materias de ejemplo porque el folleto no especifica materias ni horas reales. Se puede personalizar en `MainActivity.java`.

## Compilación automática en la nube (sin instalar Android Studio)
1. Entra a GitHub desde el navegador y crea una cuenta gratuita si no tienes una.
2. Crea un repositorio nuevo llamado `StudyBloom` y súbele el contenido de esta carpeta (incluida la carpeta oculta `.github`).
3. Abre la pestaña **Actions** del repositorio. El flujo **Build StudyBloom APK** se ejecutará automáticamente al subir los archivos.
4. Cuando termine en verde, abre esa ejecución, baja a **Artifacts** y descarga `StudyBloom-APK`.
5. Descomprime el archivo descargado: dentro estará `app-debug.apk`. Pásalo al Android e instálalo.

El APK generado por este flujo es una compilación de depuración (debug), adecuada para instalar y probar. No es todavía una versión firmada para publicar en Google Play.
