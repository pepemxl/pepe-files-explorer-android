@echo off
rem FileDeck - build shortcuts for Windows (cmd) without GNU make.
rem Usage:  make <target>
rem   debug           APK debug (firmado con la clave debug de AGP)
rem   release         APK release SIN firmar (app-release-unsigned.apk)
rem   release-signed  APK release firmado (necesita keystore.properties)
rem   bundle          AAB release firmado (Play Store)
rem   keystore        genera app\release.jks + keystore.properties
rem   install         instala el debug en el dispositivo conectado
rem   rust-test       tests del core Rust (host)
rem   clean           limpia la build
rem
rem Overrides para keystore:  set KEY_ALIAS=miapp& set STORE_PASS=secreto& make keystore

setlocal enabledelayedexpansion
set "GRADLEW=gradlew.bat"
set "APK_DIR=app\build\outputs\apk"
set "AAB=app\build\outputs\bundle\release\app-release.aab"

rem Defaults del keystore (sobrescribibles por variables de entorno)
if not defined KEYSTORE   set "KEYSTORE=app\release.jks"
if not defined KEY_ALIAS  set "KEY_ALIAS=filedeck"
if not defined STORE_PASS set "STORE_PASS=changeit"
if not defined KEY_PASS   set "KEY_PASS=changeit"
if not defined DNAME      set "DNAME=CN=FileDeck, OU=Dev, O=pepe, L=CDMX, C=MX"

set "TARGET=%~1"
if "%TARGET%"=="" set "TARGET=help"

if /i "%TARGET%"=="help"           goto help
if /i "%TARGET%"=="debug"          goto debug
if /i "%TARGET%"=="release"        goto release
if /i "%TARGET%"=="release-signed" goto release_signed
if /i "%TARGET%"=="bundle"         goto bundle
if /i "%TARGET%"=="keystore"       goto keystore
if /i "%TARGET%"=="install"        goto install
if /i "%TARGET%"=="rust-test"      goto rust_test
if /i "%TARGET%"=="clean"          goto clean
echo Target desconocido: %TARGET%
goto help

:help
echo Targets: debug ^| release ^| release-signed ^| bundle ^| keystore ^| install ^| rust-test ^| clean
goto end

:debug
call %GRADLEW% assembleDebug || goto fail
echo    APK: %APK_DIR%\debug\app-debug.apk
goto end

:release
call %GRADLEW% assembleRelease || goto fail
echo    APK: %APK_DIR%\release\app-release-unsigned.apk
goto end

:release_signed
call %GRADLEW% assembleRelease -Psigned || goto fail
echo    APK: %APK_DIR%\release\app-release.apk
goto end

:bundle
call %GRADLEW% bundleRelease -Psigned || goto fail
echo    AAB: %AAB%
goto end

:install
call %GRADLEW% installDebug || goto fail
goto end

:rust_test
pushd rust\filedeck-core
cargo test
set "RC=%ERRORLEVEL%"
popd
if not "%RC%"=="0" goto fail
goto end

:clean
call %GRADLEW% clean || goto fail
goto end

:keystore
rem Requiere keytool (JDK) en el PATH.
keytool -genkeypair -v -keystore "%KEYSTORE%" -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 -alias "%KEY_ALIAS%" -storepass "%STORE_PASS%" -keypass "%KEY_PASS%" -dname "%DNAME%" || goto fail
rem storeFile es relativo al modulo app\, asi que basta el nombre del archivo.
for %%F in ("%KEYSTORE%") do set "STORE_FILE=%%~nxF"
(
  echo storeFile=%STORE_FILE%
  echo storePassword=%STORE_PASS%
  echo keyAlias=%KEY_ALIAS%
  echo keyPassword=%KEY_PASS%
) > keystore.properties
echo    Keystore en %KEYSTORE% y credenciales en keystore.properties
goto end

:fail
echo BUILD FALLIDO (target %TARGET%)
endlocal
exit /b 1

:end
endlocal
exit /b 0
