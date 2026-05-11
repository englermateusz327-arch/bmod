# BMod – Fabric 1.21.4

## Moduły
| Moduł       | Domyślny klawisz | Opis |
|-------------|-----------------|------|
| AutoSprint  | (ustaw sam)     | Auto-sprint przy W |
| FreeLook    | ALT (trzymaj)   | Rozglądanie bez obracania postaci |
| Widgets     | (ustaw sam)     | FPS / Ping / TPS / RAM / XYZ / Biom |
| Waypoints   | (ustaw sam)     | Dodaj/zarządzaj punktami na mapie |
| ViewModel   | (ustaw sam)     | Przesuń model ręki |
| FastPlace   | (ustaw sam)     | Brak cooldown przy stawianiu bloków |

Klawisze ustaw w: **Opcje → Sterowanie → BMod**

---

## Wymagania do budowania
- **Java 21** (JDK, nie JRE) – https://adoptium.net
- **Git** (opcjonalnie)
- Internet (Gradle pobiera Fabric automatycznie)

---

## Jak zbudować (terminal / cmd)

### 1. Wejdź do folderu projektu
```
cd bmod
```

### 2. Pobierz wrapper Gradle
Windows:
```
curl -L https://services.gradle.org/distributions/gradle-8.10-bin.zip -o gradle.zip
tar -xf gradle.zip
```

LUB zainstaluj Gradle globalnie: https://gradle.org/install/
i użyj `gradle` zamiast `./gradlew`.

### Łatwiej – użyj Gradle Wrapper (zalecane):
```
gradle wrapper --gradle-version 8.10
```
Wtedy:
- Windows: `gradlew.bat build`
- Linux/Mac: `./gradlew build`

### 3. Zbuduj moda
```
gradlew.bat build
```
(lub `gradle build` jeśli masz Gradle globalnie)

### 4. Znajdź gotowy plik
```
build/libs/bmod-1.0.0.jar
```

### 5. Skopiuj do .minecraft/mods/
```
copy build\libs\bmod-1.0.0.jar %appdata%\.minecraft\mods\
```

---

## Wymagane mody (wrzuć też do mods/)
- **Fabric API** – https://modrinth.com/mod/fabric-api (pobierz dla 1.21.4)

---

## Konfiguracja
Plik konfiguracyjny tworzony automatycznie:
```
%appdata%\.minecraft\config\bmod.json
```

---

## Skróty klawiaturowe (zmień w grze)
- FreeLook trzymany: domyślnie **ALT**
- Reszta: domyślnie nieprzypisana – ustaw w Opcje → Sterowanie

---

## Struktura projektu
```
bmod/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── src/main/
    ├── java/com/bmod/
    │   ├── BModClient.java        (główna klasa)
    │   ├── BModConfig.java        (zapis ustawień)
    │   ├── modules/
    │   │   ├── AutoSprintModule.java
    │   │   ├── FreeLookModule.java
    │   │   ├── ViewModelModule.java
    │   │   └── FastPlaceModule.java
    │   ├── widgets/
    │   │   └── WidgetRenderer.java
    │   ├── waypoints/
    │   │   ├── Waypoint.java
    │   │   ├── WaypointManager.java
    │   │   └── WaypointScreen.java
    │   └── mixin/
    │       ├── ClientPlayerEntityMixin.java
    │       ├── GameRendererMixin.java
    │       ├── KeyboardMixin.java
    │       ├── InGameHudMixin.java
    │       └── PlayerMoveC2SPacketMixin.java
    └── resources/
        ├── fabric.mod.json
        └── bmod.mixins.json
```
