# Bellpuig Prebenjamí

App Android de consulta de l'Escola Futbol Bellpuig, Prebenjamí S7 Grup 16 (FCF 2026-2027): calendari, resultats i classificació per jornada (1-30), amb el Bellpuig ressaltat. Les dades es llegeixen en directe de fcf.cat; cada secció enllaça amb la pàgina oficial de la Federació Catalana de Futbol.

## Compilar

Sense Gradle: `javac` + `aapt2` + `d8` + `zipalign` + `apksigner` (JDK 17 i Android SDK 34).

```bash
export KEYSTORE_PASSWORD='la-teva-contrasenya'
# opcional: export JAVA_HOME=... ANDROID_SDK=...
./build.sh
```

Les icones PNG es regeneren amb `make_icons.py` (el `build.sh` ho fa sol si falten). El primer cop es genera `keystore.jks` (no es puja al repo). L'APK surt a `build/bellpuig-prebenjami.apk`.
