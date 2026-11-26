# Simulador de Máquina de Turing

Projeto acadêmico (Java + Spring Boot) que simula uma **Máquina de Turing** e a expõe através de uma **API REST** com uma **página web** (HTML/CSS/JS puro, sem framework de frontend).

A página permite configurar a máquina (estados e transições), informar uma cadeia de entrada e visualizar passo a passo a validação da cadeia, com a fita e o cabeçote destacado.

## Arquitetura

O projeto tem duas partes, mas **rodam em um único processo** (o frontend é servido pelo próprio Spring Boot):

| Parte | Tecnologia | Onde está |
|---|---|---|
| **Backend** (API REST) | Java 21 + Spring Boot 3.2.5 | `src/main/java/.../SimuladorController.java` |
| **Frontend** (página web) | HTML, CSS e JavaScript puro | `src/main/resources/static/` |

```
┌─────────────────────────────┐         ┌──────────────────────────────┐
│  Frontend (navegador)       │  fetch  │  Backend (Spring Boot)       │
│  http://localhost:8080/     │ ──────► │  POST /api/simular           │
│  index.html + script.js     │ ◄────── │  SimuladorController →       │
│                             │  JSON   │  MaquinaTuring (algoritmo)   │
└─────────────────────────────┘         └──────────────────────────────┘
```

## Pré-requisitos

- **JDK 21** instalado. Nesta máquina o caminho é `C:\Users\atila\.jdks\ms-21.0.12.1` — se mudar de máquina, atualize o caminho em `gradle.properties` (campo `org.gradle.java.home`).
- **Gradle**: não precisa instalar — o projeto usa o **wrapper** (`gradlew.bat`), que baixa a versão correta automaticamente (Gradle 8.7, compatível com o plugin do Spring Boot 3.2.5).

> ⚠️ Não use o Gradle 9.x com este projeto: o plugin do Spring Boot 3.2.5 é incompatível e o build falha. O wrapper já está pinado na versão correta.

---

## 1) Executar o Backend (API REST)

Abra um terminal na pasta do projeto e rode:

```powershell
.\gradlew.bat bootRun
```

Aguarde a mensagem de inicialização. O backend sobe em `http://localhost:8080`.

Para validar a API sem abrir o navegador (PowerShell):

```powershell
$payload = @{
    estadoInicial = "q0"
    estadoFinal   = "q3"
    cadeia        = "000100"
    transicoes = @(
        @{ estadoAtual = "q0"; simboloLido = "0"; novoEstado = "q0"; simboloEscrito = "0"; movimento = "R" },
        @{ estadoAtual = "q0"; simboloLido = "1"; novoEstado = "q1"; simboloEscrito = "0"; movimento = "R" },
        @{ estadoAtual = "q1"; simboloLido = "0"; novoEstado = "q1"; simboloEscrito = "0"; movimento = "R" },
        @{ estadoAtual = "q1"; simboloLido = "B"; novoEstado = "q2"; simboloEscrito = "B"; movimento = "R" },
        @{ estadoAtual = "q2"; simboloLido = "B"; novoEstado = "q3"; simboloEscrito = "B"; movimento = "R" }
    )
} | ConvertTo-Json -Depth 5

Invoke-RestMethod -Uri "http://localhost:8080/api/simular" -Method Post `
    -ContentType "application/json" -Body $payload
```

Resposta esperada: `aceita = True`, `estadoFinal = "q3"`, `fitaFinal = "B000000BBB"` e 8 passos.

### Endpoint

**`POST /api/simular`** — simula a validação de uma cadeia na máquina configurada.

**Corpo da requisição (JSON):**

```json
{
  "estadoInicial": "q0",
  "estadoFinal": "q3",
  "cadeia": "000100",
  "transicoes": [
    {
      "estadoAtual": "q0",
      "simboloLido": "0",
      "novoEstado": "q0",
      "simboloEscrito": "0",
      "movimento": "R"
    }
  ]
}
```

| Campo | Descrição |
|---|---|
| `estadoInicial` | Estado em que a máquina começa |
| `estadoFinal` | Estado de aceitação (se a máquina chegar nele, a cadeia é aceita) |
| `cadeia` | Cadeia de entrada (use `B` para branco, se necessário) |
| `transicoes[]` | Lista de transições; cada uma com estado atual, símbolo lido, novo estado, símbolo escrito e direção (`R` direita, `L` esquerda, `S` parado) |

**Resposta (JSON):**

```json
{
  "aceita": true,
  "estadoFinal": "q3",
  "fitaFinal": "B000000BBB",
  "passos": [
    {
      "passo": 0,
      "estadoAtual": "q0",
      "simboloLido": "0",
      "fita": "B000100B",
      "cabecote": 1,
      "transicao": {
        "estadoAtual": "q0",
        "simboloLido": "0",
        "novoEstado": "q0",
        "simboloEscrito": "0",
        "movimento": "R"
      }
    }
  ]
}
```

`aceita = true` quando a máquina atinge o estado final; `false` quando para sem transição válida.

---

## 2) Executar o Frontend (página web)

**Não é preciso rodar nada separado.** O frontend é servido pelo próprio backend:

1. Com o backend rodando (`.\gradlew.bat bootRun`), abra o navegador em:
   **http://localhost:8080/**
2. Preencha o formulário:
   - **Cadeia de entrada** — ex.: `000100`;
   - **Estado inicial** e **Estado final** (aceitação);
   - **Transições** — use os botões **+ Adicionar transição** e **Remover** para montar os autômatos (estado atual, símbolo lido, novo estado, símbolo escrito e direção).
3. Clique em **Simular**.
4. O resultado mostra se a cadeia foi **aceita ou rejeitada**, o estado final, a fita final e a **tabela de passos** com a fita e o cabeçote destacado em amarelo.

> A página já vem com a máquina de exemplo pré-carregada (converte todos os `1` em `0`), então dá para testar clicando em **Simular** direto.

> ⚠️ O frontend depende do backend: a página chama `POST /api/simular` via `fetch`. Abrir o `index.html` direto pelo arquivo (duplo clique, `file://`) **não funciona** — o backend precisa estar rodando.

---

## Comandos úteis

| Comando | O que faz |
|---|---|
| `.\gradlew.bat bootRun` | Sobe backend + frontend em `http://localhost:8080` |
| `.\gradlew.bat build` | Compila, roda os testes e gera o JAR executável |
| `.\gradlew.bat test` | Roda apenas os testes |
| `java -jar build\libs\simulador-maquina-turing-0.0.1-SNAPSHOT.jar` | Executa o JAR gerado pelo `build` |

## Solução de problemas

- **`Port 8080 was already in use`**: outro processo está usando a porta. Encerre-o ou mude a porta adicionando ao `application.properties`: `server.port=9090` (e abra `http://localhost:9090`).
- **Erro de JDK ao rodar o Gradle**: confira se o caminho em `gradle.properties` (`org.gradle.java.home`) aponta para um JDK 21 válido.
- **A página abre mas a simulação dá erro**: verifique se o backend está rodando e se o JSON enviado está no formato do endpoint (seções acima).
