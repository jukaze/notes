SHELL := /bin/bash
.DEFAULT_GOAL := debug

ROOT_DIR          := $(CURDIR)
BUILD_DIR         := $(ROOT_DIR)/.build
TMP_BASE          := $(BUILD_DIR)/tmp
FAKE_HOME         := $(BUILD_DIR)/user-home
OUT_DIR           := $(BUILD_DIR)/out

JAVA_SRC          := $(ROOT_DIR)/Anotacoes.java
MANIFEST          := $(ROOT_DIR)/AndroidManifest.xml

JDK_DIR           := $(BUILD_DIR)/jdk
JDK_URL           := https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse

ANDROID_HOME      ?= $(BUILD_DIR)/android-sdk
ANDROID_USER_HOME := $(BUILD_DIR)/android-user-home
CMDLINE_DIR       := $(ANDROID_HOME)/cmdline-tools/latest
CMDLINE_URL       := https://dl.google.com/android/repository/commandlinetools-linux_latest.zip
SDKMANAGER        := $(CMDLINE_DIR)/bin/sdkmanager
ADB               := $(ANDROID_HOME)/platform-tools/adb

COMPILE_SDK       := 35
MIN_SDK           := 31
TARGET_SDK        := 35
VERSION_CODE      := 9
VERSION_NAME      := 2.2.0
BUILD_TOOLS       := 35.0.0

BUILD_TOOLS_DIR   := $(ANDROID_HOME)/build-tools/$(BUILD_TOOLS)
AAPT2             := $(BUILD_TOOLS_DIR)/aapt2
ZIPALIGN          := $(BUILD_TOOLS_DIR)/zipalign
D8_JAR            := $(BUILD_TOOLS_DIR)/lib/d8.jar
APKSIGNER_JAR     := $(BUILD_TOOLS_DIR)/lib/apksigner.jar
ANDROID_JAR       := $(ANDROID_HOME)/platforms/android-$(COMPILE_SDK)/android.jar

MAX_HEAP          := 384m

KEYSTORE          ?= $(BUILD_DIR)/debug.keystore
ifeq ($(strip $(KEYSTORE)),)
override KEYSTORE := $(BUILD_DIR)/debug.keystore
endif
KEY_ALIAS         ?= androiddebugkey
ifeq ($(strip $(KEY_ALIAS)),)
override KEY_ALIAS := androiddebugkey
endif
KEY_PASS          ?= android
ifeq ($(strip $(KEY_PASS)),)
override KEY_PASS := android
endif
STORE_PASS        ?= $(KEY_PASS)
ifeq ($(strip $(STORE_PASS)),)
override STORE_PASS := $(KEY_PASS)
endif

DEBUG_APK         := $(OUT_DIR)/app-debug.apk
RELEASE_APK       := $(OUT_DIR)/app-release.apk

JAVA_HOME_AUTO     = $(shell [ -x "$(JDK_DIR)/bin/javac" ] && echo "$(JDK_DIR)" || ([ -n "$$JAVA_HOME" ] && echo "$$JAVA_HOME" || (command -v javac >/dev/null 2>&1 && dirname $$(dirname $$(readlink -f $$(command -v javac))))))

.PHONY: help setup init-dirs install-deps install-jdk install-sdk keystore build debug release install log clean distclean

help: ## Mostra os comandos disponíveis
	@echo "Anotações v$(VERSION_NAME) (Diretório plano / Java puro / sem Gradle)"
	@grep -E '^[a-zA-Z_-]+:.*?## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-14s\033[0m %s\n", $$1, $$2}'

init-dirs:
	@mkdir -p "$(BUILD_DIR)" "$(TMP_BASE)" "$(FAKE_HOME)/.android" "$(ANDROID_HOME)" "$(ANDROID_USER_HOME)" "$(OUT_DIR)"

setup: install-deps init-dirs install-jdk install-sdk keystore ## Configura JDK 17 portátil (Temurin) e Android SDK 35 em .build/

install-deps: ## Instala utilitários base no Debian 12+
	sudo apt-get update
	sudo apt-get install -y curl unzip zip ca-certificates tar

install-jdk: init-dirs ## Baixa Eclipse Temurin JDK 17 portátil em .build/jdk
	@if [ ! -x "$(JDK_DIR)/bin/javac" ]; then \
		echo "==> Baixando Eclipse Temurin JDK 17 portátil..."; \
		TMP_TAR=$$(mktemp -p "$(TMP_BASE)" jdk-XXXXXX.tar.gz); \
		TMP_DIR=$$(mktemp -d -p "$(TMP_BASE)" jdk-XXXXXX); \
		trap 'rm -rf "$$TMP_TAR" "$$TMP_DIR"' EXIT; \
		curl -fL --retry 3 -o "$$TMP_TAR" "$(JDK_URL)"; \
		tar -xzf "$$TMP_TAR" -C "$$TMP_DIR"; \
		EXTRACTED=$$(find "$$TMP_DIR" -mindepth 1 -maxdepth 1 -type d | head -n 1); \
		rm -rf "$(JDK_DIR)"; \
		mv "$$EXTRACTED" "$(JDK_DIR)"; \
	fi

install-sdk: init-dirs install-jdk ## Instala Android SDK 35 e adb em .build/android-sdk
	@if [ ! -x "$(SDKMANAGER)" ]; then \
		echo "==> Baixando Android Command-line Tools..."; \
		mkdir -p "$(ANDROID_HOME)/cmdline-tools"; \
		TMP_ZIP=$$(mktemp -p "$(TMP_BASE)" cmdline-XXXXXX.zip); \
		TMP_DIR=$$(mktemp -d -p "$(TMP_BASE)" cmdline-XXXXXX); \
		trap 'rm -rf "$$TMP_ZIP" "$$TMP_DIR"' EXIT; \
		curl -fL --retry 3 -o "$$TMP_ZIP" "$(CMDLINE_URL)"; \
		unzip -q -o "$$TMP_ZIP" -d "$$TMP_DIR"; \
		rm -rf "$(CMDLINE_DIR)"; \
		mv "$$TMP_DIR/cmdline-tools" "$(CMDLINE_DIR)"; \
	fi
	@if [ ! -f "$(ANDROID_JAR)" ] || [ ! -x "$(AAPT2)" ] || [ ! -x "$(ADB)" ]; then \
		JAVA_HOME="$(JAVA_HOME_AUTO)"; \
		export JAVA_HOME HOME="$(FAKE_HOME)" TMPDIR="$(TMP_BASE)" ANDROID_HOME="$(ANDROID_HOME)" ANDROID_SDK_ROOT="$(ANDROID_HOME)" ANDROID_USER_HOME="$(ANDROID_USER_HOME)"; \
		yes | "$(SDKMANAGER)" --sdk_root="$(ANDROID_HOME)" --licenses >/dev/null || true; \
		"$(SDKMANAGER)" --sdk_root="$(ANDROID_HOME)" "platform-tools" "platforms;android-$(COMPILE_SDK)" "build-tools;$(BUILD_TOOLS)"; \
	fi

keystore: init-dirs install-jdk ## Gera .build/debug.keystore localmente
	@if [ ! -f "$(KEYSTORE)" ]; then \
		JAVA_HOME="$(JAVA_HOME_AUTO)"; \
		HOME="$(FAKE_HOME)" TMPDIR="$(TMP_BASE)" "$$JAVA_HOME/bin/keytool" \
			-J-Xmx$(MAX_HEAP) -J-Duser.home="$(FAKE_HOME)" \
			-genkeypair -keystore "$(KEYSTORE)" -storepass "$(STORE_PASS)" -keypass "$(KEY_PASS)" \
			-alias "$(KEY_ALIAS)" -keyalg RSA -keysize 2048 -validity 10000 \
			-dname "CN=Anotacoes Debug,O=Anotacoes,C=BR"; \
	fi

build: debug ## Alias para 'make debug'

define write_res
	@mkdir -p "$(1)/values" "$(1)/drawable" "$(1)/xml"
	@printf '%s\n' \
		'<?xml version="1.0" encoding="utf-8"?>' \
		'<resources>' \
		'    <string name="app_name">Anotações</string>' \
		'    <style name="Theme.Anotacoes" parent="@android:style/Theme.DeviceDefault.NoActionBar">' \
		'        <item name="android:windowBackground">#2D2A2E</item>' \
		'        <item name="android:windowNoTitle">true</item>' \
		'        <item name="android:windowActionBar">false</item>' \
		'    </style>' \
		'</resources>' \
		> "$(1)/values/app.xml"
	@printf '%s\n' \
		'<?xml version="1.0" encoding="utf-8"?>' \
		'<vector xmlns:android="http://schemas.android.com/apk/res/android"' \
		'    android:width="108dp"' \
		'    android:height="108dp"' \
		'    android:viewportWidth="200"' \
		'    android:viewportHeight="200">' \
		'    <path' \
		'        android:fillColor="#212121"' \
		'        android:pathData="M0,0h200v200h-200z" />' \
		'    <path' \
		'        android:fillColor="#00000000"' \
		'        android:strokeColor="#F7D560"' \
		'        android:strokeWidth="8"' \
		'        android:strokeLineJoin="round"' \
		'        android:pathData="M64,54 H118 L144,80 V134 A12,12 0 0,1 132,146 H64 A12,12 0 0,1 52,134 V66 A12,12 0 0,1 64,54 Z" />' \
		'    <path' \
		'        android:fillColor="#00000000"' \
		'        android:strokeColor="#F7D560"' \
		'        android:strokeWidth="8"' \
		'        android:strokeLineJoin="round"' \
		'        android:pathData="M118,54 V80 H144" />' \
		'    <path' \
		'        android:fillColor="#00000000"' \
		'        android:strokeColor="#F45D7A"' \
		'        android:strokeWidth="7.5"' \
		'        android:strokeLineCap="round"' \
		'        android:pathData="M68,94 L124,94" />' \
		'    <path' \
		'        android:fillColor="#00000000"' \
		'        android:strokeColor="#7ED6E3"' \
		'        android:strokeWidth="7.5"' \
		'        android:strokeLineCap="round"' \
		'        android:pathData="M68,111 L115,111" />' \
		'    <path' \
		'        android:fillColor="#00000000"' \
		'        android:strokeColor="#A3D36B"' \
		'        android:strokeWidth="7.5"' \
		'        android:strokeLineCap="round"' \
		'        android:pathData="M68,128 L96,128" />' \
		'</vector>' \
		> "$(1)/drawable/ic_launcher.xml"
	@printf '%s\n' \
		'<?xml version="1.0" encoding="utf-8"?>' \
		'<vector xmlns:android="http://schemas.android.com/apk/res/android"' \
		'    android:width="24dp"' \
		'    android:height="24dp"' \
		'    android:viewportWidth="24"' \
		'    android:viewportHeight="24">' \
		'    <path' \
		'        android:fillColor="#FFFFFF"' \
		'        android:pathData="M14,2H6C4.9,2 4,2.9 4,4v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V8L14,2zM16,18H8v-2h8V18zM16,14H8v-2h8V14zM13,9V3.5L18.5,9H13z" />' \
		'</vector>' \
		> "$(1)/drawable/ic_notification.xml"
	@printf '%s\n' \
		'<?xml version="1.0" encoding="utf-8"?>' \
		'<full-backup-content>' \
		'    <include domain="sharedpref" path="anotacoes_prefs.xml" />' \
		'    <include domain="file" path="anotacoes_data.json" />' \
		'</full-backup-content>' \
		> "$(1)/xml/backup_rules.xml"
	@printf '%s\n' \
		'<?xml version="1.0" encoding="utf-8"?>' \
		'<data-extraction-rules>' \
		'    <cloud-backup>' \
		'        <include domain="sharedpref" path="anotacoes_prefs.xml" />' \
		'        <include domain="file" path="anotacoes_data.json" />' \
		'    </cloud-backup>' \
		'    <device-transfer>' \
		'        <include domain="sharedpref" path="anotacoes_prefs.xml" />' \
		'        <include domain="file" path="anotacoes_data.json" />' \
		'    </device-transfer>' \
		'</data-extraction-rules>' \
		> "$(1)/xml/data_extraction_rules.xml"
endef

define run_apk_pipeline
	$(call write_res,$(OUT_DIR)/$(1)/res)
	@set -euo pipefail; \
	JAVA_HOME="$(JAVA_HOME_AUTO)"; \
	export HOME="$(FAKE_HOME)" TMPDIR="$(TMP_BASE)" ANDROID_USER_HOME="$(ANDROID_USER_HOME)"; \
	WORK="$(OUT_DIR)/$(1)"; \
	mkdir -p "$$WORK/gen" "$$WORK/classes" "$$WORK/dex"; \
	"$(AAPT2)" compile --dir "$$WORK/res" -o "$$WORK/compiled_res.zip"; \
	"$(AAPT2)" link -o "$$WORK/base.apk" -I "$(ANDROID_JAR)" --manifest "$(MANIFEST)" \
		--java "$$WORK/gen" --min-sdk-version "$(MIN_SDK)" --target-sdk-version "$(TARGET_SDK)" \
		--version-code "$(VERSION_CODE)" --version-name "$(VERSION_NAME)" --auto-add-overlay \
		$(3) "$$WORK/compiled_res.zip"; \
	find "$$WORK/gen" -name '*.java' > "$$WORK/sources.txt"; \
	echo "$(JAVA_SRC)" >> "$$WORK/sources.txt"; \
	"$$JAVA_HOME/bin/javac" -J-Xmx$(MAX_HEAP) -J-Djava.io.tmpdir="$(TMP_BASE)" \
		-encoding UTF-8 --release 17 -cp "$(ANDROID_JAR)" -d "$$WORK/classes" @"$$WORK/sources.txt"; \
	"$$JAVA_HOME/bin/jar" -J-Xmx128m cf "$$WORK/classes.jar" -C "$$WORK/classes" .; \
	"$$JAVA_HOME/bin/java" -Xmx$(MAX_HEAP) -Djava.io.tmpdir="$(TMP_BASE)" \
		-cp "$(D8_JAR)" com.android.tools.r8.D8 --min-api "$(MIN_SDK)" $(4) \
		--lib "$(ANDROID_JAR)" --output "$$WORK/dex" "$$WORK/classes.jar"; \
	cp "$$WORK/base.apk" "$$WORK/unaligned.apk"; \
	(cd "$$WORK/dex" && zip -q -j -u "$$WORK/unaligned.apk" classes*.dex); \
	"$(ZIPALIGN)" -f -p 4 "$$WORK/unaligned.apk" "$$WORK/aligned.apk"; \
	"$$JAVA_HOME/bin/java" -Xmx$(MAX_HEAP) -Djava.io.tmpdir="$(TMP_BASE)" -Duser.home="$(FAKE_HOME)" \
		-jar "$(APKSIGNER_JAR)" sign --ks "$(KEYSTORE)" --ks-key-alias "$(KEY_ALIAS)" \
		--ks-pass "pass:$(STORE_PASS)" --key-pass "pass:$(KEY_PASS)" --out "$(2)" "$$WORK/aligned.apk"; \
	"$$JAVA_HOME/bin/java" -Xmx$(MAX_HEAP) -jar "$(APKSIGNER_JAR)" verify "$(2)"; \
	echo "==> APK ($(1)) pronto em: $(2)"
endef

debug: init-dirs install-jdk install-sdk keystore ## Compila APK Debug (e baixa dependências em .build/ se necessário)
	$(call run_apk_pipeline,debug,$(DEBUG_APK),--debug-mode,--debug)

release: init-dirs install-jdk install-sdk keystore ## Compila APK Release
	$(call run_apk_pipeline,release,$(RELEASE_APK),,--release)

install: debug ## Instala APK Debug via adb
	HOME="$(FAKE_HOME)" ANDROID_USER_HOME="$(ANDROID_USER_HOME)" "$(ADB)" install -r "$(DEBUG_APK)"

log: ## Mostra logs do app via adb
	HOME="$(FAKE_HOME)" ANDROID_USER_HOME="$(ANDROID_USER_HOME)" "$(ADB)" logcat -s AndroidRuntime:E Anotacoes:*

clean: ## Limpa saídas de compilação
	@rm -rf "$(OUT_DIR)" "$(TMP_BASE)"

distclean: clean ## Remove .build/ inteiro
	@rm -rf "$(BUILD_DIR)"
