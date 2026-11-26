# AGENTS.md

## Project

Single-module Spring Boot app: a Turing machine simulator exposed as `POST /api/simular` plus a vanilla HTML/CSS/JS UI served by the same process. No frontend build, npm, database, or separate server.

- Entrypoint: `src/main/java/com/br/unifor/simulador_maquina_turing/SimuladorMaquinaTuringApplication.java`
- REST controller: `SimuladorController.java`
- Engine: `MaquinaTuring.java` (control flow), `Fita.java` (tape/head), `Transicao.java` / `Passo.java`
- UI: `src/main/resources/static/` (`index.html`, `script.js`, `style.css`). Edit these sources, never the copies under `build/`.

## Critical toolchain constraints

- Use the wrapper: `.\gradlew.bat` (Gradle 8.7). **Do not use Gradle 9.x** — the Spring Boot 3.2.5 plugin fails during `bootJar`.
- Java 21 required. `gradle.properties` hardcodes `org.gradle.java.home=C:\Users\atila\.jdks\ms-21.0.12.1`; on another machine update that path or the build fails. The system JDK 25 is incompatible with this Gradle version.
- Java package is `com.br.unifor.simulador_maquina_turing` (underscore). The directory/project name uses hyphens, but Java imports and `--tests` filters must use the underscore form.
- Lombok is used for DTO getters/setters; keep the annotation processor dependencies in place.

## Commands (PowerShell, repo root)

```powershell
.\gradlew.bat bootRun        # serves UI and API at http://localhost:8080/
.\gradlew.bat test           # all tests
.\gradlew.bat build          # compile + tests + executable JAR in build\libs
```

Single test: `.\gradlew.bat test --tests "com.br.unifor.simulador_maquina_turing.SimuladorMaquinaTuringApplicationTests"`

Existing tests only verify the Spring context loads. Engine behavior has no automated coverage; verify changes by running `bootRun` and posting the example payload from `README.md`, or add focused JUnit tests.

## Engine/API behavior that is easy to break

- `MaquinaTuring.executar()` has **no step limit**. It stops only on reaching `estadoFinal` or on a missing transition; a looping machine hangs the HTTP request. Add a guard if introducing looping behavior.
- Acceptance is simply `estadoAtual.equals(estadoFinal)` after execution.
- Transition lookup is exact `(estadoAtual, simboloLido)` and first match wins (`findFirst`). Duplicate transition rows silently shadow later ones.
- The controller skips transitions with any null field and reads only the first character of `simboloLido`, `simboloEscrito`, and `movimento`. Movement is uppercased; `Fita.mover` acts only on `R`/`L`, so `S` is a no-op.
- Tape construction always adds `B` padding on both sides; the head starts at index 1. Keep this indexing when changing `Fita` or step output.
- Request/response JSON keys are Portuguese camelCase (`estadoInicial`, `estadoFinal`, `cadeia`, `transicoes`, `simboloLido`, `simboloEscrito`, `movimento`, `aceita`, `fitaFinal`, `passos`, `cabecote`). Changing them requires updating `script.js` too.
- UI calls the API with `fetch`; opening `index.html` via `file://` will not work. Use `bootRun` and `http://localhost:8080/`.

## Notes

- `build/` is generated and git-ignored; do not edit or commit artifacts.
- Port 8080 may already be in use; override with `server.port` in `src/main/resources/application.properties`.
- `README.md` has the canonical example payload/response. `HELP.md` is git-ignored and mostly generic Spring links, despite also documenting the package-name change.
