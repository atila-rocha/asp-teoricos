# Documento Técnico — Simulador de Linguagens Formais e Modelos Computacionais

|                 |                                                                    |
| --------------- | ------------------------------------------------------------------ |
| **Curso**       | Ciência da Computação                                              |
| **Disciplina**  | Aspectos Teóricos da Computação                                    |
| **Integrantes** | Pedro Lucas - 2320480 \| Átila Silvio - 2320454                    |
| **Repositório** | [Link do repositório](https://github.com/atila-rocha/asp-teoricos) |

---

## 1. Arquitetura

### 1.1 Visão geral

O sistema é um **único processo Spring Boot**. O frontend estático é servido pelo próprio backend a partir de `src/main/resources/static/`, e a comunicação ocorre por `fetch` para endpoints JSON no mesmo domínio (sem CORS).

```mermaid
flowchart LR
    subgraph Navegador
        UI["index.html<br/>style.css + script.js"]
    end

    subgraph "Spring Boot — localhost:8080"
        SC["ScannerController<br/>/api/scanner"]
        LC["LinguagemController<br/>/api/linguagem"]
        AC["AutomatoController<br/>/api/automato"]
        GC["GlicController<br/>/api/glic"]
        PC["APController<br/>/api/ap"]
        TC["SimuladorController<br/>/api/simular"]

        NU["Núcleo<br/>Alfabeto · Tokenizador · Linguagem"]
        MOD["Modelos<br/>AutomatoFormal · GlicFormal<br/>AutomatoPilha · MaquinaTuring"]
    end

    UI -- "JSON" --> SC
    UI -- "JSON" --> LC
    UI -- "JSON" --> AC
    UI -- "JSON" --> GC
    UI -- "JSON" --> PC
    UI -- "JSON" --> TC

    LC --> NU
    AC --> NU
    SC --> NU
    GC --> NU
    AC --> MOD
    GC --> MOD
    PC --> MOD
    TC --> MOD
    MOD -- "JSON" --> UI
```

| Camada | Responsabilidade | Arquivos |
|---|---|---|
| Apresentação | Formulários, abas, chamadas HTTP, renderização de tabelas, fitas, pilhas e chips | `src/main/resources/static/` |
| API (controllers) | Validação de entrada, conversão DTO → domínio, montagem da resposta | `*Controller.java`, `*Request.java`, `*Response.java` |
| Domínio | Algoritmos dos modelos, estruturas de dados, traces | `automato/`, `glic/`, `ap/`, `MaquinaTuring.java`, `Fita.java` |
| Núcleo | Σ, leitura de cadeia, tokenização, definição de L | `nucleo/` |
| Suporte | Scanner/lexer/parser da linguagem de atribuição | `scanner/` |

### 1.2 Diagrama de classes (UML)

```mermaid
classDiagram
    direction LR

    class LinguagemController { +analisar(LinguagemRequest) LinguagemResponse }
    class AutomatoController { +analisar(AutomatoRequest) AutomatoResponse }
    class GlicController { +analisar(GlicRequest) GlicResponse }
    class APController { +analisar(APRequest) APResponse }
    class SimuladorController { +simular(SimulacaoRequest) SimulacaoResponse }
    class ScannerController { +analisar(ScannerRequest) ScannerResponse }

    class Alfabeto {
        -Set~Character~ simbolos
        +de(String) Alfabeto
        +pertence(char) boolean
        +validarCadeia(String)
        +tamanho(String) int
        +concatenar(String, String) String
        +estrela(int) List~String~
        +mais(int) List~String~
    }
    class Linguagem {
        -Predicate~String~ pertinencia
        +de(Alfabeto, String, String) Linguagem
        +pertence(String) boolean
    }
    class Tokenizador {
        -List~RegraToken~ regras
        +tokenizar(String) List~SimboloLido~
    }
    class RegraToken { +deUmCaractere(String, IntPredicate) RegraToken }
    class Simbolo { <<interface>> +lexema() String +posicao() int +classe() String }
    class SimboloLido
    class Token

    class AutomatoFormal {
        -Alfabeto alfabeto
        -Set~String~ estados
        -Map~String,String~ transicaoAFD
        -Map~String,List~String~~ transicaoAFN
        +analisar(String) Result
    }
    class GlicFormal {
        -Map~String,List~String~~ producoes
        +de(String, String, String, String) GlicFormal
        +analisar(String) Result
    }
    class AutomatoPilha {
        -Map~String,TransicaoAP~ tabelaTransicoes
        +simular(String) APResponse
    }
    class Pilha { +empilhar(String) +desempilhar() String +topo() String }
    class MaquinaTuring {
        -Set~String~ estadosFinais
        -Fita fita
        -Map~String,Transicao~ transicoes
        +adicionarTransicao(Transicao)
        +executar() List~Passo~
    }
    class Fita { -List~Character~ celulas -int cabecote +ler() char +escrever(char) +mover(char) +conteudo() String }
    class Transicao
    class Passo
    class TransicaoAP
    class PassoAP

    LinguagemController --> Alfabeto : usa
    LinguagemController --> Linguagem : usa
    LinguagemController --> Tokenizador : usa
    AutomatoController --> AutomatoFormal : usa
    AutomatoFormal --> Alfabeto : usa
    AutomatoFormal --> Tokenizador : usa
    GlicController --> GlicFormal : usa
    GlicFormal --> Alfabeto : usa
    APController --> AutomatoPilha : usa
    AutomatoPilha *-- Pilha : compõe
    AutomatoPilha o-- TransicaoAP : usa
    SimuladorController --> MaquinaTuring : usa
    MaquinaTuring *-- Fita : compõe
    MaquinaTuring o-- Transicao : usa
    ScannerController --> Tokenizador : usa
```

### 1.3 Diagrama de casos de uso

```mermaid
flowchart LR
    U(("Usuário"))

    UC1(["Definir Σ e a linguagem L"])
    UC2(["Validar cadeia, tamanho,<br/>Σ*, Σ+ e concatenação"])
    UC3(["Configurar AFD ou AFN"])
    UC4(["Executar cadeia no autômato"])
    UC5(["Definir GLC e obter derivação"])
    UC6(["Configurar AP e ver a pilha"])
    UC7(["Configurar MT e ver fita/cabeçote"])
    UC8(["Tokenizar expressão no scanner"])

    U --- UC1
    U --- UC2
    U --- UC3
    U --- UC4
    U --- UC5
    U --- UC6
    U --- UC7
    U --- UC8

    UC2 -.->|inclui| UC1
    UC4 -.->|inclui| UC3
```

### 1.4 Fluxo de uma requisição

```mermaid
sequenceDiagram
    actor U as Usuário
    participant UI as Navegador (script.js)
    participant C as Controller
    participant D as Modelo de domínio
    participant N as Núcleo

    U->>UI: preenche formulário e clica em Analisar/Simular
    UI->>UI: monta o JSON e valida campos obrigatórios
    UI->>C: POST /api/...
    C->>C: valida o corpo e converte DTO em domínio
    C->>D: cria o modelo (AFD, GLC, AP, MT...)
    D->>N: usa Alfabeto/Tokenizador quando necessário
    D->>D: executa o algoritmo e registra o trace
    D-->>C: resultado + passos
    C-->>UI: JSON de resposta
    UI-->>U: badge, resumo, tabela e visualizações
```

### 1.5 Núcleo compartilhado

O laço de leitura de cadeia foi extraído do lexer para `nucleo/`. A regra de ouro: **cada modelo declara o seu alfabeto como uma lista de regras; nenhum reescreve o laço de leitura.**

| Classe | Papel | Consumidores |
|---|---|---|
| `Simbolo` | Contrato de um símbolo lido (lexema, posição, classe) | Todos os modelos |
| `SimboloLido` | Implementação genérica (`record`) | Módulo 1, 2 e scanner |
| `LeitorCaracteres` | Cursor sobre a cadeia (`atual`, `avancar`, `posicao`) | `Tokenizador` |
| `RegraToken` | Regra léxica (início + continuação) | `Tokenizador`, `Lexer` |
| `Tokenizador` | Motor genérico com leitura gulosa | Módulo 1, 2 e scanner |
| `Alfabeto` | Σ, pertinência, Σ*, Σ⁺, tamanho e concatenação | Módulo 1, 2, 3 |
| `Linguagem` | Definição de L (finita ou regex) e pertinência | Módulo 1 |
| `EntradaInvalidaException` | Erro de entrada com posição | Todos os modelos |

---

## 2. Implementação dos Módulos

### 2.1 Estrutura do repositório

```
simulador-maquina-turing/
├── build.gradle
├── gradle.properties
├── README.md
├── DOCUMENTO_TECNICO.md
├── RELATORIO_COMPLETO.md
└── src/main/
    ├── java/com/br/unifor/simulador_maquina_turing/
    │   ├── SimuladorMaquinaTuringApplication.java
    │   ├── SimuladorController.java    # POST /api/simular (MT)
    │   ├── LinguagemController.java    # POST /api/linguagem/analisar
    │   ├── ScannerController.java      # POST /api/scanner/analisar
    │   ├── MaquinaTuring.java          # motor MT
    │   ├── Fita.java                   # fita e cabeçote
    │   ├── Transicao.java, Passo.java
    │   ├── *Request.java, *Response.java # DTOs
    │   ├── nucleo/                     # núcleo compartilhado
    │   │   ├── Alfabeto.java, Linguagem.java, Tokenizador.java
    │   │   ├── Simbolo.java, SimboloLido.java, LeitorCaracteres.java
    │   │   ├── RegraToken.java, EntradaInvalidaException.java
    │   ├── linguagem/LinguagemFormal.java
    │   ├── automato/AutomatoController.java, AutomatoFormal.java
    │   ├── glic/GlicController.java, GlicFormal.java
    │   ├── ap/APController.java, AutomatoPilha.java, Pilha.java
    │   └── scanner/                    # lexer/parser
    └── resources/
        ├── application.properties
        └── static/index.html, script.js, style.css
```

### 2.2 Módulo 1 — Linguagens Formais

**Endpoint:** `POST /api/linguagem/analisar`  
**Controller:** `LinguagemController` → `LinguagemFormal` + núcleo (`Alfabeto`, `Tokenizador`, `Linguagem`)

**Entrada:** `sigma`, `cadeia`, `outraCadeia` (opcional), `comprimentoMaximo` (padrão 3), `tipoLinguagem` (opcional), `linguagem` (opcional).

**Fluxo:** cria `Alfabeto` a partir de `sigma` (aceita `a,b`, `a, b` ou `ab`; 1 caractere por símbolo; duplicatas removidas; rejeita Σ vazio) → valida a cadeia em Σ; se válida, tokeniza em símbolos → se `linguagem` informada, cria `Linguagem` (finita: lista de cadeias; ou regex: `* + ? | ( )` com `matcher().matches()`) → enumera Σ* e Σ⁺ até `comprimentoMaximo` (teto de 500 cadeias, `k ≤ 12`) → se `outraCadeia` informada, calcula concatenação.

**Saída:** `valida`, `alfabeto`, `quantidadeSimbolos`, `cadeia`, `tamanhoCadeia`, `simbolos[]` (classe, lexema, posicao), `sigmaEstrela[]`, `sigmaMais[]`, `concatenacao`, `pertenceALinguagem`, `mensagem`.

---

### 2.3 Módulo 2 — Autômato Finito (AFD/AFN)

**Endpoint:** `POST /api/automato/analisar`  
**Controller:** `AutomatoController` → `AutomatoFormal`

**Entrada:** `sigma`, `estados`, `estadoInicial`, `estadosFinais`, `transicoes` (texto), `afn` (booleano), `cadeia`.

**Formato de transições:** `estado:simbolo -> destino` (uma por linha ou separadas por `;`). AFN: destino pode ser lista por vírgula; símbolo pode ser `ε`, `λ` ou `eps`.

**Validações:** Σ válido; Q não vazio; q0 ∈ Q; F ⊆ Q; AFD: símbolo ∈ Σ, destino único; AFN: símbolo ∈ Σ ∪ {ε}, destinos ∈ Q.

**Algoritmos:**
- **AFD:** parte de q0, percorre a cadeia consultando `transicaoAFD["estado:símbolo"]`. Se indefinido, rejeita. Aceita se estado final ∈ F.
- **AFN:** parte do ε-fecho de {q0}. Para cada símbolo, une destinos dos estados correntes e aplica ε-fecho (BFS). Se conjunto vazio, rejeita. Aceita se algum estado do conjunto final ∈ F.

**Trace:** AFD: `Início: estado = q0` + `Passo i: δ(q, s) = q'`; AFN: `Início (ε-fecho): [q0, ...]` + `Passo i: [conjunto] --(s)--> [conjunto]`.

---

### 2.4 Módulo 3 — Gramática Livre de Contexto (GLC)

**Endpoint:** `POST /api/glic/analisar`  
**Controller:** `GlicController` → `GlicFormal`

**Entrada:** `sigma`, `variaveis`, `simboloInicial`, `transicoes` (produções), `cadeia`.

**Parsing:** `A -> α | β` (aceita `→`); `ε`/`λ` = produção vazia; alternativa vazia = erro; símbolos do lado direito ∈ V ∪ Σ; duplicatas removidas.

**Algoritmo:** BFS por **derivação mais à esquerda**. Fila guarda `(forma sentencial, passos)`. Para cada forma: (1) sem não-terminal → compara com cadeia objetivo; (2) poda prefixo/sufixo terminal; (3) terminais não excedem tamanho da cadeia; (4) expande não-terminal mais à esquerda; (5) descarta formas visitadas e maiores que `max(2|w|+4, 14)`; (6) limite de **25.000 formas**.

**Limitação:** entrega trace textual passo a passo (ex.: `S ⇒ aSb ⇒ aaSbb`), não árvore gráfica.

---

### 2.5 Módulo 4 — Autômato com Pilha (AP)

**Endpoint:** `POST /api/ap/analisar`  
**Controller:** `APController` → `AutomatoPilha` + `Pilha`

**Entrada:** `cadeia`, `estadoInicial`, `estadosFinais[]`, `simboloInicialPilha`, `transicoes[]` (objetos com `estadoAtual`, `simboloLido`, `simboloTopo`, `novoEstado`, `simbolosEmpilhar`).

**Validações:** estado inicial obrigatório; ≥ 1 estado final; símbolo inicial da pilha = 1 caractere; ≥ 1 transição; duplicata de `(estado, leitura, topo)` rejeitada.

**Pilha:** `ArrayList<String>` com topo no fim. `empilhar` adiciona; `desempilhar` remove último; `copiarElementos` devolve base→topo.

**Algoritmo (`simular`):** (1) Empilha `Z0`; registra passo 0; (2) Se entrada consumida **e** estado final → aceita; (3) Busca transição nesta ordem: `(estado, entrada, topo)`, `(estado, entrada, ε)`, `(estado, ε, topo)`, `(estado, ε, ε)`; (4) Se não encontra → rejeita; (5) Consome entrada se leitura ≠ ε; desempilha se topo ≠ ε; empilha da direita para a esquerda (esquerda fica no topo); (6) Registra passo; (7) Limite de **2.000 passos**.

**Aceitação:** por estado final, sem exigir pilha vazia. AP pré-carregado reconhece `L = { aⁿbⁿ | n ≥ 1 }`.

---

### 2.6 Módulo 5 — Máquina de Turing (Opção B: soma unária)

**Endpoint:** `POST /api/simular`  
**Controller:** `SimuladorController` → `MaquinaTuring` + `Fita`

#### 2.6.1 Definição da máquina

- `Q = {q0, q1, q2, q3}`, `Σ = {0, 1}`, `Γ = {0, 1, B}`, `q0 = q0`, `F = {q3}`, `B` = branco

| Estado | Lê | Escreve | Move | Novo estado | Papel |
|:---:|:---:|:---:|:---:|:---:|---|
| `q0` | `0` | `0` | `R` | `q0` | percorre o primeiro operando |
| `q0` | `1` | `0` | `R` | `q1` | converte o separador em zero |
| `q1` | `0` | `0` | `R` | `q1` | percorre o segundo operando |
| `q1` | `B` | `B` | `L` | `q2` | chegou ao fim; volta ao último zero |
| `q2` | `0` | `B` | `S` | `q3` | apaga o zero excedente e aceita |

Estratégia: separador `1` vira `0` → `a + b + 1` zeros; apaga um zero → `a + b`. `S` mantém o cabeçote.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> q0
    q0 --> q0: 0/0, R
    q0 --> q1: 1/0, R
    q1 --> q1: 0/0, R
    q1 --> q2: B/B, L
    q2 --> q3: 0/B, S
    q3 --> [*]
```

#### 2.6.2 `Fita` e `MaquinaTuring`

**Fita:** `ArrayList<Character>` com padding branco nas duas pontas; cabeçote começa no índice 1. Cresce sob demanda. `S` é no-op.

**Motor:** `HashMap` com chave `estado + "\0" + símbolo` (uma transição por par). Controller rejeita duplicatas. `estadoFinal` aceita vários estados (vírgula/espaço). `Passo` criado **antes** de escrever/mover. `MAX_PASSOS = 2000` protege contra laços infinitos.

#### 2.6.3 Trace da soma `3 + 2` (`000100`)

| Passo | Estado | Lê | Fita (início) | Cabeçote | Transição |
|:---:|:---:|:---:|:---:|:---:|---|
| 0 | `q0` | `0` | `B000100B` | 1 | `q0 --0/0,R--> q0` |
| 1 | `q0` | `0` | `B000100B` | 2 | `q0 --0/0,R--> q0` |
| 2 | `q0` | `0` | `B000100B` | 3 | `q0 --0/0,R--> q0` |
| 3 | `q0` | `1` | `B000100B` | 4 | `q0 --1/0,R--> q1` |
| 4 | `q1` | `0` | `B000000B` | 5 | `q1 --0/0,R--> q1` |
| 5 | `q1` | `0` | `B000000B` | 6 | `q1 --0/0,R--> q1` |
| 6 | `q1` | `B` | `B000000B` | 7 | `q1 --B/B,L--> q2` |
| 7 | `q2` | `0` | `B000000B` | 6 | `q2 --0/B,S--> q3` |

Resultado: `aceita=true`, `estadoFinal="q3"`, `fitaFinal="B00000BB"` (5 zeros), 8 passos. Fórmula: `n + 3` passos onde `n = a + b`.

---

### 2.7 API REST — visão geral

| Endpoint | Controller | Modelo |
|---|---|---|
| `POST /api/linguagem/analisar` | `LinguagemController` | Módulo 1 — Σ, L, validação |
| `POST /api/automato/analisar` | `AutomatoController` | Módulo 2 — AFD/AFN |
| `POST /api/glic/analisar` | `GlicController` | Módulo 3 — GLC |
| `POST /api/ap/analisar` | `APController` | Módulo 4 — AP |
| `POST /api/simular` | `SimuladorController` | Módulo 5 — MT |
| `POST /api/scanner/analisar` | `ScannerController` | Extra — Scanner/Lexer |

Todos os endpoints são `POST`, recebem `application/json` e devolvem JSON. Erros de validação retornam HTTP 200 com a mensagem preenchida e lista de passos vazia.

---

### 2.8 Interface web

A página tem **seis abas** (uma por módulo + scanner):

1. **Máquina de Turing** — cadeia, estado inicial, estado final, tabela editável de transições; resultado com badge, estado final, fita final e tabela de passos com cabeçote destacado
2. **Linguagens Formais** — Σ, cadeia, segunda cadeia, comprimento máximo, tipo de L e definição; resultado com símbolos, Σ*, Σ⁺ e concatenação
3. **Autômato Finito** — Σ, Q, q0, F, transições e tipo (AFD/AFN); resultado com trace
4. **Gramática Livre de Contexto** — Σ, V, S, produções e cadeia; resultado com derivação
5. **Autômato com Pilha** — cadeia, q0, F, Z0 e tabela de transições; resultado com pilha visual
6. **Scanner / Lexer** — expressão de atribuição; resultado com tokens

A interface é **stateless** no servidor: cada clique envia a configuração completa. JavaScript usa `fetch`, `async/await`, `document.createElement` e `textContent`.

---

## 3. Análise de Complexidade (Módulo 6)

### 3.1 Modelo de custo

Tempo = número de transições/aplicações de regra. Espaço = células/estados/formas sentenciais mantidas. Para MT, `n = a + b` (símbolos numéricos); entrada tem `n + 1` caracteres (separador). Demais módulos: `n` = comprimento da cadeia.

### 3.2 Módulo 1 — Linguagens Formais

| Operação | Tempo | Espaço | Casos |
|---|---|---|---|
| Pertinência e tamanho | `Θ(n)` | `O(1)` | válida `Θ(n)` · inválida `Ω(1)`/`O(n)` |
| Tokenização | `Θ(n)` | `Θ(n)` | — |
| Concatenação | `Θ(n+m)` | `Θ(n+m)` | — |
| Enumeração Σ*/Σ⁺ até `k` | `Θ(k·\|Σ\|^k)` | `Θ(k·\|Σ\|^k)` | teto 500 cadeias, `k ≤ 12` |

### 3.3 Módulo 2 — Autômato Finito

| Algoritmo | Tempo | Espaço | Melhor caso | Pior caso |
|---|---|---|---|---|
| AFD | `Θ(n)` | `O(\|Q\|+\|δ\|)` | `Ω(1)` (vazia aceita ou transição indefinida no 1º) | `Θ(n)` |
| AFN | `O(n·(\|Q\|+\|δ\|))` | `O(\|Q\|+\|δ\|)` | `Ω(1)` (vazia com `q0` no ε-fecho de final) | `O(n·\|Q\|)` |
| ε-fecho | `O(\|Q\|+\|δ\|)` | `O(\|Q\|)` | — | — |

### 3.4 Módulo 3 — Gramática Livre de Contexto

BFS sobre formas sentenciais. Fator de ramificação `b`, profundidade `d`. **Pior caso: exponencial `O(b^d)`**. Podas (prefixo, sufixo, contagem, comprimento, visitados) reduzem o espaço prático, mas não o pior caso.

| Aspecto | Valor |
|---|---|
| Tempo | `O(b^d)` pior; `O(1)` se `w=ε` e `S → ε` |
| Espaço | `O(formas visitadas)` |
| Limites práticos | 25.000 formas; comprimento máx. `max(2\|w\|+4, 14)` |
| Caso didático (`S → aSb \| ε`, `aⁿbⁿ`) | `Θ(n)` |

### 3.5 Módulo 4 — Autômato com Pilha

| Aspecto | Valor |
|---|---|
| Tempo típico | `O(n + h)` (`h` = altura da pilha) |
| Tempo pior caso | `O(MAX_PASSOS)` = `O(2000)` |
| Espaço | `O(h)` pilha + `O(n)` trace |
| Busca de transição | `O(1)` (4 consultas de mapa/passo) |

Para `L = { aⁿbⁿ | n ≥ 1 }`: empilha `n`, desempilha `n`, passo ε final → `Θ(n)` tempo e espaço. Melhor caso: `Ω(1)` (cadeia vazia, `q0 ∈ F`).

### 3.6 Módulo 5 — Máquina de Turing (soma unária)

A execução percorre cada símbolo não branco uma única vez. Passos por trecho: `q0` sobre `a` zeros (`a`), converte separador `1` (`1`), `q1` sobre `b` zeros (`b`), lê `B` e volta (`1`), `q2` apaga zero (`1`). **Total = `a + b + 3 = n + 3`**.

`T(n) = n + 3 ⇒ T(n) = Θ(n)` para **toda** entrada válida: `O(n)`, `Ω(n)`, `Θ(n)`.

**Espaço:** fita inicia com `n + 3` células; não cresce além do necessário; recua no máximo 1 célula → `S(n) = Θ(n)`.

- **Entradas válidas:** melhor = médio = pior = `Θ(n)` (depende só de `n`)
- **Entradas arbitrárias (`m`):** rejeita cedo se símbolo inválido (0 passos) ou segundo `1`; pior caso (só zeros) → `m` passos → `T(m) ≤ m + 2 = O(m)`, melhor caso `O(1)`

### 3.7 Módulo extra — Scanner/Lexer

Lexer: `Θ(n)` tempo, `Θ(t)` espaço (`t` tokens). Parser: descendente recursivo com 1 token de lookahead; `Θ(t)` tempo, `O(profundidade de parênteses)` espaço.

### 3.8 Quadro comparativo

| Módulo | Tempo (pior caso) | Espaço | Limite prático |
|---|---|---|---|
| 1 — Linguagens | `O(k·|Σ|^k)` enum.; `O(n)` val. | `O(k·|Σ|^k)` | 500 cadeias; `k ≤ 12` |
| 2 — AFD | `O(n)` | `O(|Q| + |δ|)` | — |
| 2 — AFN | `O(n·(|Q|+|δ|))` | `O(|Q| + |δ|)` | — |
| 3 — GLC | `O(b^d)` | `O(formas visitadas)` | 25.000 formas |
| 4 — AP | `O(n)` típico; `O(2000)` pior | `O(h + n)` | 2.000 passos |
| 5 — MT | `O(n)` soma; `O(m)` arbitrárias | `O(n)` | 2.000 passos |
| Extra — Scanner | `O(n)` | `O(t)` | — |


---

## 4. Validação e Resultados

Todas as linhas abaixo foram obtidas por requisições reais ao servidor (`.\gradlew.bat bootRun`, porta 8080).

### 4.1 Máquina de Turing — soma unária

| Cadeia | Interpretação | `aceita` | `fitaFinal` | Zeros | Passos |
|---|---|---|:---:|---:|---:|
| `000100` | 3 + 2 | ✅ | `B00000BB` | 5 | 8 |
| `0001000` | 3 + 3 | ✅ | `B000000BB` | 6 | 9 |
| `00100` | 2 + 2 | ✅ | `B0000BB` | 4 | 7 |
| `0001` | 3 + 0 | ✅ | `B000BB` | 3 | 6 |
| `100` | 0 + 2 | ✅ | `B00BB` | 2 | 5 |
| `1` | 0 + 0 | ✅ | `BBB` | 0 | 3 |
| `000000` | sem separador | ❌ | `B000000B` | — | 6 |
| `01010` | dois separadores | ❌ | `B00010B` | — | 3 |
| _(vazia)_ | — | ❌ | `BB` | — | 0 |

**Leitura:** contar os `0` da `fitaFinal` (ignorar `B`). `passos = n + 3` confirmado. Rejeição por ausência de transição.

---

### 4.2 Módulo 1 — Linguagens Formais

Requisição: Σ = `{a, b}`, cadeia `abba`, outra `ba`, comprimento 2, L = `a*b*`.

**Resultado:** `valida=true`, `tamanhoCadeia=4`, `sigmaEstrela` com 7 cadeias (inclui λ), `sigmaMais` com 6, `concatenacao="abbaba"`, `pertenceALinguagem=false`. Com L finita = `{ab, ba, abba}` → `pertenceALinguagem=true`. Cadeia inválida `abca` → `valida=false` com mensagem de erro precisa.

---

### 4.3 Módulo 2 — Autômato Finito

**AFD** `q0:a->q1`, `q1:b->q2`, F = `{q2}`, cadeia `ab` → `aceita=true`, trace com 2 passos.

**AFN** `q0:a->q0,q1`, `q1:b->q2`, `q0:ε->q2`, cadeia `aab` → `aceita=true`, trace com ε-fecho e 3 passos.

Rejeição AFD `aa` → `aceita=false`, mensagem `Transição indefinida: δ(q1, a).`

---

### 4.4 Módulo 3 — GLC

Gramática `S -> aSb | ε`, cadeia `aaabbb` → `pertence=true`, trace com 4 passos (`S ⇒ aSb ⇒ aaSbb ⇒ aaaSbbb ⇒ aaabbb`). Para `aab` → `pertence=false`, `Formas sentenciais exploradas: 5`.

---

### 4.5 Módulo 4 — AP

AP `L = { aⁿbⁿ | n ≥ 1 }`, cadeia `aabb` → `aceita=true`, `estadoFinal="q2"`, `pilhaFinal=["Z"]`, 5 passos (trace mostra empilhamento de `A`, desempilhamento, passo ε final).

---

### 4.6 Scanner/Lexer

Expressão `total = ((a + b) * c) - 10` → `valida=true`, 14 tokens (inclui `ID`, `ASSIGN`, `LPAREN`, `PLUS`, `MULTIPLY`, `MINUS`, `NUM`, `EOF`). Expressão incompleta → erro sintático com posição.

---

## 5. Conclusão

Os seis módulos do roteiro foram atendidos. O sistema permite definir Σ e L, validar cadeias, calcular Σ*, Σ⁺, tamanho e concatenação; carregar AFD/AFN e ver o trace; definir GLC e obter a derivação mais à esquerda; simular um AP com pilha explícita; e executar a MT da Opção B com fita e cabeçote. A análise de complexidade cobre todos os algoritmos, com melhor, médio e pior caso, usando O, Ω e Θ.


---

## Anexo B — Como executar

**Requisitos:** **JDK 21** e o wrapper do Gradle já incluído (`gradlew.bat`, Gradle 8.7). **Não usar Gradle 9.x.**

```powershell
# 1. subir a aplicação (API + interface em http://localhost:8080)
.\gradlew.bat bootRun

# 2. em outro terminal, simular via API
curl.exe -s -X POST "http://localhost:8080/api/simular" `
  -H "Content-Type: application/json" `
  --data-binary "@payload-soma-unaria.json"

# 3. testes e build
.\gradlew.bat test
.\gradlew.bat build
```

A interface fica em **http://localhost:8080/**. Para mudar a porta, acrescente `server.port=9090` em `src/main/resources/application.properties`.

> **Codificação:** ao testar via PowerShell 5.1, caracteres como `ε`, `λ` e `Σ` podem chegar corrompidos ao servidor porque o `Invoke-RestMethod` envia o corpo como ASCII/Latin-1. Use `curl.exe` com um arquivo UTF-8 (`--data-binary "@payload.json"`) ou o próprio formulário da página.