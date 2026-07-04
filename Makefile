# FileDeck — build shortcuts around the Gradle wrapper.
#
#   make debug           APK debug (firmado con la clave debug de AGP)
#   make release         APK release SIN firmar (app-release-unsigned.apk)
#   make release-signed  APK release firmado con tu keystore (necesita keystore.properties)
#   make bundle          AAB release firmado (para Play Store)
#   make keystore        genera app/release.jks + keystore.properties (shell POSIX)
#   make install         instala el debug en el dispositivo/emulador conectado
#   make rust-test       corre los tests del core Rust (host)
#   make clean           limpia la build
#
# Sobrescribe variables:  make keystore KEY_ALIAS=miapp STORE_PASS=secreto

# gradlew.bat en Windows nativo, ./gradlew en Unix/Git-Bash/WSL.
ifeq ($(OS),Windows_NT)
  GRADLEW := gradlew.bat
else
  GRADLEW := ./gradlew
endif

APK_DIR   := app/build/outputs/apk
AAB       := app/build/outputs/bundle/release/app-release.aab

# --- Parámetros del keystore (para `make keystore`) ---
KEYSTORE  := app/release.jks
KEY_ALIAS := filedeck
STORE_PASS := changeit
KEY_PASS  := changeit
DNAME     := CN=FileDeck, OU=Dev, O=pepe, L=CDMX, C=MX

.PHONY: help debug release release-signed bundle keystore install rust-test clean

help:
	@echo "Targets: debug | release | release-signed | bundle | keystore | install | rust-test | clean"

debug:
	$(GRADLEW) assembleDebug
	@echo ">> $(APK_DIR)/debug/app-debug.apk"

release:
	$(GRADLEW) assembleRelease
	@echo ">> $(APK_DIR)/release/app-release-unsigned.apk"

release-signed:
	$(GRADLEW) assembleRelease -Psigned
	@echo ">> $(APK_DIR)/release/app-release.apk"

bundle:
	$(GRADLEW) bundleRelease -Psigned
	@echo ">> $(AAB)"

install:
	$(GRADLEW) installDebug

rust-test:
	cd rust/filedeck-core && cargo test

clean:
	$(GRADLEW) clean

# Genera un keystore de firma y el keystore.properties correspondiente.
# Requiere `keytool` (JDK) en el PATH y un shell POSIX (Git Bash / WSL / Linux / macOS).
keystore:
	keytool -genkeypair -v -keystore $(KEYSTORE) -storetype PKCS12 -keyalg RSA -keysize 2048 \
		-validity 10000 -alias $(KEY_ALIAS) -storepass $(STORE_PASS) -keypass $(KEY_PASS) \
		-dname "$(DNAME)"
	@printf 'storeFile=%s\nstorePassword=%s\nkeyAlias=%s\nkeyPassword=%s\n' \
		"$(notdir $(KEYSTORE))" "$(STORE_PASS)" "$(KEY_ALIAS)" "$(KEY_PASS)" > keystore.properties
	@echo ">> keystore en $(KEYSTORE) y credenciales en keystore.properties"
