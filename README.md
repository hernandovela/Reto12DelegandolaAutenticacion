# Reto 12 · Delegando la autenticación

Actividad universitaria de la asignatura **Desarrollo de Aplicaciones para Dispositivos Móviles**. La aplicación muestra cómo delegar el inicio de sesión a GitHub mediante Firebase Authentication desde Android.

## Cómo funciona

1. El usuario pulsa **Continuar con GitHub**.
2. Firebase abre una pestaña del navegador. GitHub muestra el selector de cuentas y puede solicitar credenciales o autorización según la sesión del navegador.
3. Firebase procesa el regreso a la aplicación. Si el acceso es exitoso, Android muestra el resultado y abre el perfil de la cuenta elegida en GitHub. Al regresar a Android, **Abrir perfil en GitHub** permite abrirlo de nuevo.
4. **Volver al inicio** cierra el mensaje de resultado y conserva la sesión si el acceso fue exitoso.
5. **Cerrar sesión** termina la sesión de Firebase en Android. Al pulsar nuevamente **Continuar con GitHub**, puedes elegir una cuenta en GitHub. Para que GitHub pida otra vez las credenciales de una cuenta que ya aparece conectada, cierra su sesión en el navegador del emulador.

La aplicación no solicita ni almacena contraseñas. El SDK de Firebase gestiona la sesión. La interfaz se construyó con Kotlin y Jetpack Compose.

## 1. Abrir el proyecto

1. Instala Android Studio con el SDK de Android 36, las herramientas del SDK y Android Emulator. Usa el JDK integrado de Android Studio para Gradle.
2. Clona el repositorio.

   ```powershell
   git clone https://github.com/hernandovela/Reto12DelegandolaAutenticacion.git
   cd Reto12DelegandolaAutenticacion
   ```

3. En Android Studio, abre la carpeta raíz con **File > Open**. Espera que termine la sincronización de Gradle.

## 2. Configurar Firebase y GitHub

1. Crea o selecciona un proyecto en [Firebase Console](https://console.firebase.google.com/). Agrega una app Android con el nombre de paquete `co.edu.ucc.reto12.auth`.
2. Desde la raíz del proyecto, ejecuta `.\gradlew.bat :app:signingReport`. En la variante `debug`, copia la huella **SHA-1** y agrégala a la app Android en **Configuración del proyecto > Tus apps** de Firebase.
3. Abre **Authentication > Sign-in method** en Firebase y selecciona **GitHub**. Copia la URL de devolución de llamada que muestra Firebase. Su formato habitual es `https://<id-del-proyecto>.firebaseapp.com/__/auth/handler`.
4. En [GitHub OAuth Apps](https://github.com/settings/developers), crea una **OAuth App**. Como URL de inicio puedes usar la del repositorio. Pega la URL de Firebase en **Authorization callback URL** y registra la aplicación.
5. Genera un **Client Secret** en la OAuth App. En Firebase, pega el **Client ID** y el **Client Secret**, habilita el proveedor y guarda. El secreto se introduce solo en Firebase.
6. Descarga `google-services.json` desde la configuración de la app Android en Firebase y guárdalo en `app/google-services.json`. Vuelve a sincronizar Gradle. Git ignora este archivo para que cada instalación use su propio proyecto Firebase.

Referencia oficial para el proveedor. [Autenticación con GitHub en Android](https://firebase.google.com/docs/auth/android/github-auth)

## 3. Compilar y ejecutar

1. Abre **Tools > Device Manager** y arranca `Small_Phone` o un dispositivo virtual con acceso a Internet y un navegador compatible con Custom Tabs, como Chrome.
2. Selecciona el dispositivo y ejecuta la configuración **app** con **Run**.
3. Para generar el APK y ejecutar el análisis estático desde PowerShell, usa el siguiente comando.

   ```powershell
   .\gradlew.bat :app:assembleDebug :app:lintDebug
   ```

   El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`. En macOS o Linux, usa `./gradlew` en lugar de `.\gradlew.bat`.

## 4. Verificar el flujo

| Caso | Acción | Resultado esperado |
| --- | --- | --- |
| Éxito y acceso al perfil | Pulsa **Continuar con GitHub**, elige una cuenta y autoriza la OAuth App si GitHub lo solicita. | Tras el acceso se abre el perfil de esa cuenta. Al volver a Android se muestra **Autenticación exitosa** y puedes pulsar **Abrir perfil en GitHub** para abrirlo otra vez. |
| Cancelación | Abre el acceso y cierra la pestaña con **Atrás** antes de autorizar. | Android muestra **Inicio de sesión cancelado** y permite reintentar. |
| Fallo | En un proyecto Firebase de prueba, deshabilita temporalmente el proveedor GitHub e intenta iniciar sesión. Habilítalo de nuevo al terminar. | Si Firebase devuelve un error, Android muestra **Autenticación fallida** y permite reintentar. |
| Cierre de sesión | Después de un acceso exitoso, pulsa **Cerrar sesión** y luego **Continuar con GitHub**. | Aparece **Inicio** sin una sesión activa. Al iniciar de nuevo, GitHub muestra el selector de cuentas. |
| Volver al inicio | Después de un acceso exitoso, pulsa **Volver al inicio**. | Aparece **Inicio** con la sesión activa y el botón **Cerrar sesión**. |
| Configuración ausente | Compila sin `app/google-services.json` y pulsa **Continuar con GitHub**. | Aparece **Autenticación fallida** con instrucciones para configurar Firebase. |
