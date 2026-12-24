# Bellpuig Prebenjamí

App Android de consulta de l'Escola Futbol Bellpuig, Prebenjamí S7 Grup 16 (FCF 2026-2027), amb el mateix aspecte que la web «Calendari Bellpuig»: una sola pantalla amb scroll, verd pitch i daurat, capçalera amb l'escut, controls de jornada, targeta destacada del Bellpuig, partits per dia i classificació amb commutador J10/J11. Dades de la FCF consultades el 24/12/2026 i incrustades a `Data.java` (calendari J1-J30, resultats J1-J11, classificació després de J10 i J11), perquè la pàgina de la FCF carrega les taules amb JavaScript; el peu enllaça amb les pàgines oficials de fcf.cat.

## Compilar

Sense Gradle: `javac` + `aapt2` + `d8` + `zipalign` + `apksigner` (JDK 17 i Android SDK 34).

```bash
export KEYSTORE_PASSWORD='la-teva-contrasenya'
# opcional: export JAVA_HOME=... ANDROID_SDK=...
./build.sh
```

Les icones PNG es regeneren amb `make_icons.py` (el `build.sh` ho fa sol si falten). El primer cop es genera `keystore.jks` (no es puja al repo). L'APK surt a `build/bellpuig-prebenjami.apk`.
