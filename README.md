# Reto 12 · Delegando la autenticación

Actividad universitaria de la asignatura **Desarrollo de Aplicaciones para Dispositivos Móviles**. La aplicación muestra cómo delegar el inicio de sesión a GitHub mediante Firebase Authentication desde Android.

## Cómo funciona

La interfaz usa español y combina el verde institucional con blanco y gris, siguiendo la [guía de identidad visual de la Universidad Nacional de Colombia](https://identidad.unal.edu.co/guia-identidad-visual/b-directrices-y-especificaciones/b1-elementos-de-identidad-visual/). GitHub presenta su propio selector. Si aparece en inglés, en Chrome abre **⋮ > Translate / Traducir** y elige **Español**.

1. El usuario pulsa **Continuar con GitHub**.
2. Firebase abre una pestaña del navegador. GitHub muestra el selector de cuentas y puede solicitar credenciales o autorización según la sesión del navegador.
3. Firebase procesa el regreso a la aplicación. Si el acceso es exitoso, Android muestra el resultado y abre el perfil de la cuenta elegida en una pestaña del navegador vinculada a la app.
4. **Volver al inicio** cierra el mensaje de resultado y conserva la sesión si el acceso fue exitoso.
5. Si cierras sesión en GitHub, cierra después la pestaña con **✕**. Cerrar la pestaña termina la sesión de Firebase en Android y te devuelve a **Inicio**. Desde allí, **Continuar con GitHub** abre el selector de cuentas. También puedes terminar la sesión de Firebase con **Cerrar sesión** dentro de la app.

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

Si clonaste este repositorio para realizar la práctica, usa un proyecto Firebase y una aplicación OAuth que administres tú. Cada participante inicia sesión en GitHub con su propia cuenta. La URL pública del repositorio identifica el código y puede compartirse.

1. Crea o selecciona un proyecto en [Firebase Console](https://console.firebase.google.com/). Agrega una app Android con el nombre de paquete `co.edu.ucc.reto12.auth`.
2. Desde la raíz del proyecto, ejecuta `.\gradlew.bat :app:signingReport`. En la variante `debug`, copia la huella **SHA-1** y agrégala a la app Android en **Configuración del proyecto > Tus apps** de Firebase.
3. Abre **Authentication > Sign-in method** en Firebase y selecciona **GitHub**. Copia la URL de devolución de llamada que muestra Firebase. Su formato habitual es `https://<id-del-proyecto>.firebaseapp.com/__/auth/handler`.
4. En [GitHub OAuth Apps](https://github.com/settings/developers), crea una **OAuth App**. Como URL de inicio puedes usar la del repositorio. Pega la URL de Firebase en **Authorization callback URL** y registra la aplicación.
5. Genera un **Client Secret** en la OAuth App. En Firebase, pega el **Client ID** y el **Client Secret**, habilita el proveedor y guarda. El secreto se introduce solo en Firebase.
6. Descarga `google-services.json` desde la configuración de la app Android en Firebase y guárdalo en `app/google-services.json`. Vuelve a sincronizar Gradle. Git ignora este archivo para que cada instalación use su propio proyecto Firebase.

Referencia oficial para el proveedor. [Autenticación con GitHub en Android](https://firebase.google.com/docs/auth/android/github-auth)

### Protección de las cuentas

- Guarda el **Client Secret** de GitHub en la configuración del proveedor de Firebase. Mantén los tokens personales, las claves privadas y los archivos de cuentas de servicio fuera del código, los APK, las capturas y los informes de errores.
- Conserva `app/google-services.json` en tu equipo. Contiene identificadores de configuración del cliente Android. Los permisos sobre los servicios de Firebase se administran en el proyecto. [Claves de API de Firebase](https://firebase.google.com/docs/projects/api-keys)
- Antes de publicar, revisa los archivos preparados con `git diff --cached --name-only` y su contenido con `git diff --cached`. La regla de exclusión de un archivo local se comprueba con `git check-ignore -v app/google-services.json`.
- En un emulador compartido, cierra también tu sesión en **github.com** al terminar. Cerrar la pestaña del perfil termina la sesión de Firebase, pero Chrome puede conservar la cuenta de GitHub para el siguiente usuario. Puedes revisar y revocar el permiso de la práctica en **GitHub → Settings → Applications → Authorized OAuth Apps**. [Aplicaciones OAuth autorizadas](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/reviewing-your-authorized-oauth-apps)
- Si publicas una credencial por accidente, revócala en el servicio que la emitió. Si fue el secreto OAuth, reemplázalo también en Firebase. Borrar el archivo en un commit posterior deja copias en el historial.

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
| Éxito y acceso al perfil | Pulsa **Continuar con GitHub**, elige una cuenta y autoriza la OAuth App si GitHub lo solicita. | Se muestra **Autenticación exitosa** y se abre el perfil de esa cuenta. |
| Cancelación | Abre el acceso y cierra la pestaña con **Atrás** antes de autorizar. | Android muestra **Inicio de sesión cancelado** y permite reintentar. |
| Fallo | En un proyecto Firebase de prueba, deshabilita temporalmente el proveedor GitHub e intenta iniciar sesión. Habilítalo de nuevo al terminar. | Si Firebase devuelve un error, Android muestra **Autenticación fallida** y permite reintentar. |
| Cierre de sesión | Después de un acceso exitoso, pulsa **Cerrar sesión** y luego **Continuar con GitHub**. | Aparece **Inicio** sin una sesión activa. Al iniciar de nuevo, GitHub muestra el selector de cuentas. |
| Regreso desde GitHub | Cierra la pestaña del perfil con **✕**. | Regresas a **Inicio** sin una sesión de Firebase activa. Al pulsar **Continuar con GitHub**, puedes elegir otra cuenta. |
| Volver al inicio | Después de un acceso exitoso, pulsa **Volver al inicio**. | Aparece **Inicio** con la sesión activa y el botón **Cerrar sesión**. |
| Configuración ausente | Compila sin `app/google-services.json` y pulsa **Continuar con GitHub**. | Aparece **Autenticación fallida** con instrucciones para configurar Firebase. |
