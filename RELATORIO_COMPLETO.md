# Relatório Completo — Simulador de Linguagens Formais e Modelos Computacionais

> **Documento de referência do código.** Este relatório explica, em profundidade, o que o sistema faz, como está organizado, quais são os endpoints, como cada controller e cada algoritmo funcionam, quais diagramas descrevem o comportamento e como o HTML, o CSS e o JavaScript da interface foram construídos. Ele complementa o **[DOCUMENTO_TECNICO.md](DOCUMENTO_TECNICO.md)**, que segue a estrutura formal pedida no PDF (Introdução, Fundamentação, Arquitetura, Implementação, Complexidade, Conclusão).
>
> **Projeto:** simulador acadêmico de Linguagens Formais e Modelos Computacionais.
> **Disciplina:** Aspectos Teóricos da Computação.
> **Stack:** Java 21, Spring Boot 3.2.5, HTML5, CSS3 e JavaScript puro.
> **Estado do código:** todos os módulos 1 a 6 do roteiro estão implementados; há também um scanner/lexer extra.

---

## Sumário

1. [Visão geral](#1-visão-geral)
2. [Fundamentação teórica](#2-fundamentação-teórica)
3. [Arquitetura](#3-arquitetura)
4. [Catálogo de endpoints](#4-catálogo-de-endpoints)
5. [Controllers em detalhe](#5-controllers-em-detalhe)
6. [Lógica dos algoritmos](#6-lógica-dos-algoritmos)
7. [A Máquina de Turing em profundidade](#7-a-máquina-de-turing-em-profundidade)
8. [Linguagens formais em profundidade](#8-linguagens-formais-em-profundidade)
9. [Frontend — HTML](#9-frontend--html)
10. [Frontend — CSS](#10-frontend--css)
11. [Frontend — JavaScript](#11-frontend--javascript)
12. [Diagramas de funcionamento](#12-diagramas-de-funcionamento)
13. [Complexidade computacional](#13-complexidade-computacional)
14. [Validação com resultados reais](#14-validação-com-resultados-reais)
15. [Build, testes e execução](#15-build-testes-e-execução)
16. [Limitações, riscos e melhorias](#16-limitações-riscos-e-melhorias)
17. [Glossário](#17-glossário)
18. [Referências](#18-referências)

---

## 1. Visão geral

### 1.1 O que é o sistema

O sistema é uma aplicação web acadêmica que simula modelos computacionais clássicos. O usuário escolhe uma aba, informa a configuração do modelo e uma cadeia de entrada, e recebe:

- um **veredito** (aceita/rejeita, válida/inválida, pertence/não pertence);
- um **resumo** da execução;
- um **trace** passo a passo (tabela, texto ou visualização de fita/pilha).

Tudo roda em **um único processo**: o Spring Boot serve a API REST e os arquivos estáticos. Não há banco de dados, não há build de frontend, não há servidor separado.

```
┌──────────────────────────────────────────────────────────────┐
│ Navegador — http://localhost:8080/                           │
│ index.html + style.css + script.js                           │
└───────────────────────────┬──────────────────────────────────┘
                            │ fetch (JSON, mesma origem)
┌───────────────────────────▼──────────────────────────────────┐
│ Spring Boot 3.2.5 — Java 21                                  │
│                                                              │
│  /api/linguagem/analisar   → LinguagemController             │
│  /api/automato/analisar    → AutomatoController              │
│  /api/glic/analisar        → GlicController                  │
│  /api/ap/analisar          → APController                    │
│  /api/simular              → SimuladorController             │
│  /api/scanner/analisar     → ScannerController               │
│                                                              │
│  Domínio: Alfabeto, Linguagem, AutomatoFormal, GlicFormal,   │
│           AutomatoPilha, MaquinaTuring, Fita, Pilha...       │
└──────────────────────────────────────────────────────────────┘
```

### 1.2 Conformidade com o PDF do projeto

O PDF “PROJETO PRÁTICO EM DUPLA” pede:

| Módulo | Exigência do PDF | O que o código entrega | Situação |
|---|---|---|---|
| 1 | Definir Σ e L; validar pertinência; calcular Σ*, Σ+, tamanho e concatenação | Tudo isso, mais símbolos com posição, L finita e L por regex | ✅ |
| 2 | Estados, inicial, finais, δ; carregar por JSON; executar; passo a passo | AFD e AFN, ε-fecho, trace textual, validação formal | ✅ |
| 3 | Variáveis, terminais, produções, símbolo inicial; derivação passo a passo; árvore simplificada | Derivação mais à esquerda com trace textual; **sem árvore gráfica** | ⚠️ parcial |
| 4 | Pilha, empilhar, desempilhar; L = {aⁿbⁿ \| n ≥ 1}; leitura, estado, pilha | AP com pilha explícita, trace e pilha visual | ✅ |
| 5 | MT para `w#w` (Opção A) **ou** soma unária (Opção B) | Opção B implementada e pré-carregada; motor genérico aceita a Opção A por configuração | ✅ (B) |
| 6 | Identificar algoritmos; melhor, médio e pior caso; O, Ω, Θ | Análise na Seção 13 e no DOCUMENTO_TECNICO | ✅ |
| Entregáveis | Documento técnico, código no GitHub/GitLab, README, apresentação | Documento técnico, README, este relatório, código | ✅/⚠️ |
| Bônus | Interface com React/Angular/JavaFX/Streamlit e visualização | Interface HTML/CSS/JS puro com fita e pilha visuais; não usa framework de bônus | ➖ |

**Observação sobre a árvore de derivação:** o código mostra a sequência `S ⇒ aSb ⇒ aaSbb ⇒ ...`, o que permite reconstruir a árvore, mas não desenha a árvore. Essa é a principal lacuna em relação ao texto do PDF.

### 1.3 Tecnologias e versões

| Item | Versão/configuração |
|---|---|
| Java | 21 (toolchain do Gradle) |
| Spring Boot | 3.2.5 |
| Gradle | 8.7 (wrapper) |
| Dependências | `spring-boot-starter-web`, Lombok (opcional), `spring-boot-starter-test` |
| Frontend | HTML5, CSS3, JavaScript ES6+ (sem npm, sem framework) |
| Porta padrão | 8080 |
| Persistência | Nenhuma (stateless) |
| Banco | Nenhum |

### 1.4 Mapa de arquivos

```
src/main/java/com/br/unifor/simulador_maquina_turing/
├── SimuladorMaquinaTuringApplication.java   # @SpringBootApplication
├── SimuladorController.java                 # POST /api/simular (MT)
├── LinguagemController.java                 # POST /api/linguagem/analisar
├── ScannerController.java                   # POST /api/scanner/analisar
├── MaquinaTuring.java                       # motor da MT
├── Fita.java                                # fita + cabeçote
├── Transicao.java                           # transição da MT
├── Passo.java                               # passo da MT
├── SimulacaoRequest.java / Response.java    # DTOs da MT
├── TransicaoRequest.java                    # DTO de transição da MT
├── LinguagemRequest.java / Response.java    # DTOs do Módulo 1
├── nucleo/
│   ├── Alfabeto.java                        # Σ e operações
│   ├── Linguagem.java                       # L finita ou regex
│   ├── Tokenizador.java                     # motor de leitura
│   ├── LeitorCaracteres.java                # cursor
│   ├── RegraToken.java                      # regra léxica
│   ├── Simbolo.java / SimboloLido.java      # contrato/implementação
│   └── EntradaInvalidaException.java
├── linguagem/LinguagemFormal.java           # Módulo 1 sobre o núcleo
├── automato/
│   ├── AutomatoController.java              # POST /api/automato/analisar
│   ├── AutomatoFormal.java                  # AFD/AFN
│   ├── AutomatoRequest.java / Response.java
├── glic/
│   ├── GlicController.java                  # POST /api/glic/analisar
│   ├── GlicFormal.java                      # GLC + BFS
│   ├── GlicRequest.java / Response.java
├── ap/
│   ├── APController.java                    # POST /api/ap/analisar
│   ├── AutomatoPilha.java                   # motor do AP
│   ├── Pilha.java                           # pilha
│   ├── TransicaoAP.java / PassoAP.java
│   ├── APRequest.java / Response.java
└── scanner/
    ├── lexer/Lexer.java                     # regras léxicas
    ├── alfabetos/Token.java                 # token
    ├── alfabetos/Parser.java                # parser descendente
    ├── enums/TokenType.java
    └── exceptions/ParseException.java

src/main/resources/static/
├── index.html                               # 6 abas
├── style.css                                # 409 linhas
└── script.js                                # 1063 linhas
```

---

## 2. Fundamentação teórica

### 2.1 Linguagens formais

Um **alfabeto** Σ é um conjunto finito e não vazio de símbolos. Uma **cadeia** é uma sequência finita de símbolos; a cadeia vazia é λ (ou ε). O **tamanho** `|w|` é o número de símbolos. O **fecho de Kleene** e o **fecho positivo** são:

$$
\Sigma^* = \bigcup_{k \ge 0} \Sigma^k
\qquad
\Sigma^+ = \bigcup_{k \ge 1} \Sigma^k
$$

Uma **linguagem** L sobre Σ é qualquer subconjunto de Σ*. A **concatenação** `uv` justapõe as cadeias, com `|uv| = |u| + |v|`.

No projeto, Σ é digitado como `a,b`, `a, b` ou `ab`; cada símbolo tem um caractere; duplicatas são removidas; espaço não é símbolo. L pode ser um conjunto finito (`ab, ba, abba`) ou uma expressão regular (`a*b*`, `(a|b)*abb`).

### 2.2 Autômatos finitos

**AFD** — 5-tupla `M = (Q, Σ, δ, q0, F)`, com `δ: Q × Σ → Q`. A cadeia é aceita se o estado final pertence a F depois de consumir toda a entrada.

**AFN** — a transição vira uma relação `Δ ⊆ Q × (Σ ∪ {ε}) × Q`. Pode haver vários destinos e transições ε. A cadeia é aceita se **algum** caminho leva a um estado final.

**ε-fecho** — conjunto de estados alcançáveis a partir de um conjunto usando apenas transições ε. No código, é calculado por BFS e usado antes de cada símbolo.

### 2.3 Gramáticas livres de contexto

**GLC** — 4-tupla `G = (V, Σ, P, S)`, com `V ∩ Σ = ∅`, produções `A → α`, `A ∈ V`, `α ∈ (V ∪ Σ)*`, e `S ∈ V`. Uma **derivação mais à esquerda** sempre expande o primeiro não-terminal da forma sentencial. A cadeia pertence a `L(G)` se existe derivação de `S` para ela.

### 2.4 Autômatos com pilha

**AP** — 7-tupla `M = (Q, Σ, Γ, δ, q0, Z0, F)`, com `δ: Q × (Σ ∪ {ε}) × (Γ ∪ {ε}) → P(Q × Γ*)`. O AP lê a entrada, consulta o topo, desempilha, empilha e muda de estado. A aceitação neste projeto é **por estado final** (não exige pilha vazia).

### 2.5 Máquinas de Turing

**MT** — 7-tupla `M = (Q, Σ, Γ, δ, q0, B, F)`, com `δ: Q × Γ → Q × Γ × {L, R, S}`. A fita é infinita à direita na teoria; no código, é um `ArrayList` que cresce sob demanda. O cabeçote lê, escreve e se move. A ausência de transição rejeita.

A **Opção B** do projeto soma dois naturais em unária: `0ᵃ1 0ᵇ → 0ᵃ⁺ᵇ`. A estratégia é converter o separador `1` em `0` (ficam `a + b + 1` zeros) e apagar um zero.

### 2.6 Complexidade

- `T(n) = O(g(n))`: existe `c > 0` e `n₀` com `T(n) ≤ c·g(n)` para `n ≥ n₀`.
- `T(n) = Ω(g(n))`: existe `c > 0` e `n₀` com `T(n) ≥ c·g(n)` para `n ≥ n₀`.
- `T(n) = Θ(g(n))`: `O` e `Ω` ao mesmo tempo.

O Módulo 6 pede melhor, médio e pior caso; a análise completa está na Seção 13.

---

## 3. Arquitetura

### 3.1 Estilo arquitetural

O projeto segue uma arquitetura **em camadas** dentro de um monólito Spring Boot:

1. **Apresentação** — arquivos estáticos (`index.html`, `style.css`, `script.js`).
2. **API** — controllers REST que recebem DTOs e devolvem DTOs.
3. **Domínio** — classes que implementam os modelos (AFD/AFN, GLC, AP, MT).
4. **Núcleo** — `Alfabeto`, `Linguagem`, `Tokenizador`, `LeitorCaracteres`, `RegraToken`, `Simbolo`.
5. **Infraestrutura** — Spring Boot, Tomcat embutido, Gradle.

Não há injeção de dependência explícita nos modelos: os controllers criam os objetos de domínio com `new`. Isso é adequado ao tamanho didático do projeto.

### 3.2 Diagrama de componentes

```mermaid
flowchart TB
    subgraph Browser["Navegador"]
        HTML["index.html"]
        CSS["style.css"]
        JS["script.js"]
    end

    subgraph API["Camada API — Spring MVC"]
        LC["LinguagemController"]
        AC["AutomatoController"]
        GC["GlicController"]
        PC["APController"]
        TC["SimuladorController"]
        SC["ScannerController"]
    end

    subgraph Domain["Camada de domínio"]
        LF["LinguagemFormal"]
        AF["AutomatoFormal"]
        GF["GlicFormal"]
        AP["AutomatoPilha"]
        MT["MaquinaTuring"]
        FT["Fita"]
        PL["Pilha"]
    end

    subgraph Core["Núcleo compartilhado"]
        AL["Alfabeto"]
        LG["Linguagem"]
        TK["Tokenizador"]
        RC["RegraToken"]
        LCAR["LeitorCaracteres"]
    end

    subgraph Scan["Scanner extra"]
        LX["Lexer"]
        PS["Parser"]
        TOK["Token"]
    end

    HTML --> JS
    CSS --> HTML
    JS -->|fetch JSON| LC
    JS -->|fetch JSON| AC
    JS -->|fetch JSON| GC
    JS -->|fetch JSON| PC
    JS -->|fetch JSON| TC
    JS -->|fetch JSON| SC

    LC --> LF
    LF --> AL
    LF --> TK
    AC --> AF
    AF --> AL
    AF --> TK
    GC --> GF
    GF --> AL
    PC --> AP
    AP --> PL
    TC --> MT
    MT --> FT
    SC --> LX
    LX --> TK
    SC --> PS
    TK --> RC
    TK --> LCAR
    LG --> AL
```

### 3.3 Diagrama de pacotes

```mermaid
flowchart LR
    root["com.br.unifor.simulador_maquina_turing"]
    root --> nucleo["nucleo"]
    root --> linguagem["linguagem"]
    root --> automato["automato"]
    root --> glic["glic"]
    root --> ap["ap"]
    root --> scanner["scanner"]
    root --> dto["DTOs e controllers da MT"]
    root --> app["SimuladorMaquinaTuringApplication"]

    linguagem --> nucleo
    automato --> nucleo
    glic --> nucleo
    scanner --> nucleo
    dto --> nucleo
```

| Pacote | Depende de | É usado por |
|---|---|---|
| `nucleo` | Nada (só Java) | Todos os módulos |
| `linguagem` | `nucleo` | `LinguagemController` |
| `automato` | `nucleo` | `AutomatoController` |
| `glic` | `nucleo` | `GlicController` |
| `ap` | Nada (Java puro) | `APController` |
| `scanner` | `nucleo` | `ScannerController` |
| Raiz (MT) | Nada (Java puro) | `SimuladorController` |

### 3.4 UML de classes (visão completa)

```mermaid
classDiagram
    direction TB

    class LinguagemController {
        +analisar(LinguagemRequest) LinguagemResponse
    }
    class AutomatoController {
        +analisar(AutomatoRequest) AutomatoResponse
    }
    class GlicController {
        +analisar(GlicRequest) GlicResponse
    }
    class APController {
        +analisar(APRequest) APResponse
    }
    class SimuladorController {
        +simular(SimulacaoRequest) SimulacaoResponse
    }
    class ScannerController {
        +analisar(ScannerRequest) ScannerResponse
    }

    class LinguagemRequest {
        +String sigma
        +String cadeia
        +String outraCadeia
        +Integer comprimentoMaximo
        +String tipoLinguagem
        +String linguagem
    }
    class LinguagemResponse {
        +boolean valida
        +String mensagem
        +String alfabeto
        +int quantidadeSimbolos
        +String cadeia
        +int tamanhoCadeia
        +List~SimboloLido~ simbolos
        +List~String~ sigmaEstrela
        +List~String~ sigmaMais
        +int comprimentoMaximo
        +String concatenacao
        +String definicaoLinguagem
        +Boolean pertenceALinguagem
        +String mensagemLinguagem
    }

    class AutomatoRequest {
        +String sigma
        +String estados
        +String estadoInicial
        +String estadosFinais
        +String transicoes
        +boolean afn
        +String cadeia
    }
    class AutomatoResponse {
        +boolean aceita
        +String mensagem
        +String trace
        +String resumoAutomato
        +String alfabeto
    }

    class GlicRequest {
        +String sigma
        +String variaveis
        +String simboloInicial
        +String transicoes
        +String cadeia
    }
    class GlicResponse {
        +boolean pertence
        +String mensagem
        +String trace
        +String resumoGramatica
        +String alfabeto
    }

    class APRequest {
        +String cadeia
        +String estadoInicial
        +List~String~ estadosFinais
        +String simboloInicialPilha
        +List~TransicaoAP~ transicoes
    }
    class APResponse {
        +boolean aceita
        +String mensagem
        +String estadoFinal
        +List~String~ pilhaFinal
        +List~PassoAP~ passos
    }

    class SimulacaoRequest {
        +String estadoInicial
        +String estadoFinal
        +String cadeia
        +List~TransicaoRequest~ transicoes
    }
    class SimulacaoResponse {
        +boolean aceita
        +String estadoFinal
        +String fitaFinal
        +String mensagem
        +List~Passo~ passos
    }

    class ScannerRequest {
        +String entrada
    }
    class ScannerResponse {
        +boolean valida
        +String mensagem
        +List~Token~ tokens
    }

    class Alfabeto {
        -Set~Character~ simbolos
        +de(String) Alfabeto
        +pertence(char) boolean
        +pertence(String) boolean
        +validarCadeia(String)
        +tamanho(String) int
        +concatenar(String, String) String
        +estrela(int) List~String~
        +mais(int) List~String~
        +formatar() String
    }
    class Linguagem {
        -Predicate~String~ pertinencia
        +de(Alfabeto, String, String) Linguagem
        +pertence(String) boolean
        +descricao() String
    }
    class Tokenizador {
        -List~RegraToken~ regras
        -boolean ignorarEspacos
        -boolean marcadorDeFim
        +tokenizar(String) List~SimboloLido~
    }
    class LeitorCaracteres {
        -String entrada
        -int posicao
        +temMais() boolean
        +atual() char
        +avancar() char
        +posicao() int
    }
    class RegraToken {
        -String classe
        -IntPredicate inicio
        -IntPredicate continuacao
        +deUmCaractere(String, IntPredicate) RegraToken
    }
    class Simbolo {
        <<interface>>
        +lexema() String
        +posicao() int
        +classe() String
    }
    class SimboloLido {
        <<record>>
        +classe() String
        +lexema() String
        +posicao() int
    }
    class Token {
        -TokenType type
        -String lexeme
        -int position
        +getType() TokenType
        +getLexeme() String
        +getPosition() int
    }

    class AutomatoFormal {
        -Alfabeto alfabeto
        -Set~String~ estados
        -String estadoInicial
        -Set~String~ estadosFinais
        -Map~String,String~ transicaoAFD
        -Map~String,List~String~~ transicaoAFN
        -boolean afn
        +analisar(String) Result
    }
    class GlicFormal {
        -Alfabeto alfabeto
        -Set~String~ variaveis
        -Map~String,List~String~~ producoes
        -String simboloInicial
        +de(String, String, String, String) GlicFormal
        +analisar(String) Result
    }
    class AutomatoPilha {
        -String estadoInicial
        -Set~String~ estadosFinais
        -String simboloInicialPilha
        -Map~String,TransicaoAP~ tabelaTransicoes
        +simular(String) APResponse
    }
    class Pilha {
        -List~String~ elementos
        +empilhar(String)
        +desempilhar() String
        +topo() String
        +estaVazia() boolean
        +copiarElementos() List~String~
    }
    class TransicaoAP {
        -String estadoAtual
        -String simboloLido
        -String simboloTopo
        -String novoEstado
        -String simbolosEmpilhar
        +formatar() String
    }
    class PassoAP {
        -int passo
        -String estadoAtual
        -String simboloLido
        -String cadeiaRestante
        -String transicao
        -String operacaoPilha
        -List~String~ pilha
    }
    class MaquinaTuring {
        -String estadoAtual
        -Set~String~ estadosFinais
        -Fita fita
        -Map~String,Transicao~ transicoes
        -boolean aceita
        -String mensagem
        +adicionarTransicao(Transicao)
        +executar() List~Passo~
    }
    class Fita {
        -List~Character~ celulas
        -int cabecote
        +ler() char
        +escrever(char)
        +mover(char)
        +conteudo() String
        +getCabecote() int
    }
    class Transicao {
        -String estadoAtual
        -char simboloLido
        -String novoEstado
        -char simboloEscrito
        -char movimento
    }
    class Passo {
        -int passo
        -String estadoAtual
        -char simboloLido
        -String fita
        -int cabecote
        -Transicao transicao
    }

    LinguagemController --> LinguagemRequest
    LinguagemController --> LinguagemResponse
    LinguagemController --> Alfabeto
    LinguagemController --> Linguagem
    LinguagemController --> LinguagemFormal
    LinguagemFormal --> Tokenizador

    AutomatoController --> AutomatoRequest
    AutomatoController --> AutomatoResponse
    AutomatoController --> AutomatoFormal
    AutomatoFormal --> Alfabeto
    AutomatoFormal --> Tokenizador

    GlicController --> GlicRequest
    GlicController --> GlicResponse
    GlicController --> GlicFormal
    GlicFormal --> Alfabeto

    APController --> APRequest
    APController --> APResponse
    APController --> AutomatoPilha
    AutomatoPilha *-- Pilha
    AutomatoPilha o-- TransicaoAP
    AutomatoPilha ..> PassoAP

    SimuladorController --> SimulacaoRequest
    SimuladorController --> SimulacaoResponse
    SimuladorController --> MaquinaTuring
    MaquinaTuring *-- Fita
    MaquinaTuring o-- Transicao
    MaquinaTuring ..> Passo

    ScannerController --> ScannerRequest
    ScannerController --> ScannerResponse
    ScannerController --> Lexer
    ScannerController --> Parser
    Lexer --> Tokenizador
    Tokenizador o-- RegraToken
    Tokenizador ..> SimboloLido
    Simbolo <|.. SimboloLido
    Simbolo <|.. Token
```

### 3.5 Casos de uso

```mermaid
flowchart LR
    U(("Usuário"))

    UC1(["Definir Σ e L"])
    UC2(["Analisar cadeia<br/>pertinência, tamanho,<br/>Σ*, Σ+, concatenação"])
    UC3(["Configurar AFD/AFN"])
    UC4(["Executar cadeia<br/>e ver trace"])
    UC5(["Definir GLC"])
    UC6(["Derivar cadeia"])
    UC7(["Configurar AP"])
    UC8(["Simular AP<br/>e ver pilha"])
    UC9(["Configurar MT"])
    UC10(["Simular MT<br/>e ver fita/cabeçote"])
    UC11(["Tokenizar expressão"])

    U --- UC1
    U --- UC2
    U --- UC3
    U --- UC4
    U --- UC5
    U --- UC6
    U --- UC7
    U --- UC8
    U --- UC9
    U --- UC10
    U --- UC11

    UC2 -.->|inclui| UC1
    UC4 -.->|inclui| UC3
    UC6 -.->|inclui| UC5
    UC8 -.->|inclui| UC7
    UC10 -.->|inclui| UC9
```

### 3.6 Fluxo de uma requisição

```mermaid
sequenceDiagram
    actor U as Usuário
    participant UI as Navegador
    participant C as Controller
    participant V as Validação/DTO
    participant D as Domínio
    participant N as Núcleo

    U->>UI: preenche e clica
    UI->>UI: valida campos obrigatórios
    UI->>C: POST /api/... (JSON)
    C->>V: lê e valida o corpo
    alt entrada inválida
        V-->>C: mensagem de erro
        C-->>UI: JSON com erro (HTTP 200)
        UI-->>U: badge vermelho + mensagem
    else entrada válida
        C->>D: cria o modelo
        D->>N: usa Alfabeto/Tokenizador se preciso
        D->>D: executa e registra trace
        D-->>C: resultado
        C-->>UI: JSON de resposta
        UI-->>U: resumo + tabela/visualização
    end
```

### 3.7 Núcleo compartilhado

O núcleo nasceu do scanner/lexer. A ideia é separar **o que é comum a toda leitura de cadeia** (cursor, posição, regra, token) do **que é específico de cada modelo** (o que fazer com o símbolo lido).

```mermaid
classDiagram
    class Simbolo {
        <<interface>>
        +lexema() String
        +posicao() int
        +classe() String
    }
    class SimboloLido
    class Token
    class LeitorCaracteres {
        -String entrada
        -int posicao
        +temMais() boolean
        +atual() char
        +avancar() char
        +posicao() int
        +comprimento() int
    }
    class RegraToken {
        -String classe
        -IntPredicate inicio
        -IntPredicate continuacao
        +iniciaCom(char) boolean
        +continuaCom(char) boolean
    }
    class Tokenizador {
        -List~RegraToken~ regras
        -boolean ignorarEspacos
        -boolean marcadorDeFim
        +tokenizar(String) List~SimboloLido~
    }
    class Alfabeto
    class Linguagem

    Simbolo <|.. SimboloLido
    Simbolo <|.. Token
    Tokenizador o-- RegraToken
    Tokenizador --> LeitorCaracteres
    Tokenizador ..> SimboloLido
    Alfabeto ..> Tokenizador : regra SIMBOLO
    Linguagem --> Alfabeto
```

**Por que isso importa:** o Módulo 1 e o Módulo 2 não reimplementam o laço `for` sobre a cadeia. Eles declaram uma `RegraToken` que aceita exatamente os caracteres de Σ e reutilizam o `Tokenizador`. O scanner usa o mesmo motor com regras `ID`, `NUM`, `ASSIGN`, etc.

### 3.8 Decisões de design

| Decisão | Motivo | Consequência |
|---|---|---|
| Monólito Spring Boot | Simplicidade de entrega e execução | Um único `bootRun` sobe tudo |
| Frontend sem framework | Requisito do PDF e simplicidade | Mais código manual de DOM, mas zero build |
| DTOs separados do domínio | Evitar acoplamento do JSON ao modelo | Controllers convertem manualmente |
| Modelos imutáveis sempre que possível | Menos efeitos colaterais | `Transicao`, `Passo`, `SimboloLido` são imutáveis na prática |
| Limites de segurança (500, 2000, 25000) | Evitar travar a requisição | Pode cortar casos legítimos extremos |
| Erros no corpo com HTTP 200 | Simplicidade para o frontend | Não segue REST “puro”; um cliente precisa ler `mensagem` |
| Sem persistência | Cada requisição é independente | Não há histórico entre execuções |

---

## 4. Catálogo de endpoints

### 4.1 Convenções gerais

- Todos os endpoints são **POST** e recebem `Content-Type: application/json`.
- Todos devolvem JSON.
- Erros de validação **não** usam códigos HTTP 4xx: o controller devolve 200 com `aceita=false`/`valida=false`/`pertence=false` e uma `mensagem`.
- Campos desconhecidos no JSON são ignorados pelo Jackson (configuração padrão).
- Campos ausentes viram `null` (objetos) ou `false`/`0` (primitivos), conforme o DTO.
- A interface chama caminhos relativos (`/api/...`), então funciona em qualquer host/porta.

### 4.2 `POST /api/linguagem/analisar`

**Controller:** `LinguagemController`
**DTO de entrada:** `LinguagemRequest`
**DTO de saída:** `LinguagemResponse`

#### Campos de entrada

| Campo | Tipo | Obrigatório | Papel |
|---|---|---|---|
| `sigma` | string | sim | Alfabeto Σ (`a,b`, `a, b` ou `ab`) |
| `cadeia` | string | não | Cadeia a analisar; `null` vira `""` |
| `outraCadeia` | string | não | Segunda cadeia para concatenação |
| `comprimentoMaximo` | inteiro | não | Limite de Σ*/Σ+; padrão 3; máximo 12 |
| `tipoLinguagem` | string | não | `FINITA`, `REGEX` (ou variações); se vazio, infere |
| `linguagem` | string | não | Definição de L: lista ou expressão regular |

#### Campos de saída

| Campo | Tipo | Significado |
|---|---|---|
| `valida` | boolean | A cadeia pertence a Σ |
| `mensagem` | string | Mensagem principal (validação, erro de Σ etc.) |
| `alfabeto` | string | Σ formatado, ex.: `{a, b}` |
| `quantidadeSimbolos` | int | `|Σ|` |
| `cadeia` | string | Cadeia ecoada |
| `tamanhoCadeia` | int | `|cadeia|` (calculado mesmo se inválida) |
| `simbolos` | lista | Símbolos lidos (`classe`, `lexema`, `posicao`) |
| `sigmaEstrela` | lista | Σ* até `comprimentoMaximo` (inclui `""` = λ) |
| `sigmaMais` | lista | Σ+ até `comprimentoMaximo` (sem λ) |
| `comprimentoMaximo` | int | Limite usado |
| `concatenacao` | string/null | `cadeia + outraCadeia`, se `outraCadeia` não vazia |
| `definicaoLinguagem` | string/null | Descrição de L, se definida |
| `pertenceALinguagem` | boolean/null | Pertinência a L; `null` se L não definida ou cadeia inválida |
| `mensagemLinguagem` | string/null | Resultado/erro de L |

#### Exemplo de requisição

```json
{
  "sigma": "a,b",
  "cadeia": "abba",
  "outraCadeia": "ba",
  "comprimentoMaximo": 2,
  "tipoLinguagem": "REGEX",
  "linguagem": "a*b*"
}
```

#### Exemplo de resposta real

```json
{
  "valida": true,
  "mensagem": "Cadeia válida para Σ.",
  "alfabeto": "{a, b}",
  "quantidadeSimbolos": 2,
  "cadeia": "abba",
  "tamanhoCadeia": 4,
  "simbolos": [
    { "classe": "SIMBOLO", "lexema": "a", "posicao": 0 },
    { "classe": "SIMBOLO", "lexema": "b", "posicao": 1 },
    { "classe": "SIMBOLO", "lexema": "b", "posicao": 2 },
    { "classe": "SIMBOLO", "lexema": "a", "posicao": 3 }
  ],
  "sigmaEstrela": ["", "a", "b", "aa", "ab", "ba", "bb"],
  "sigmaMais": ["a", "b", "aa", "ab", "ba", "bb"],
  "comprimentoMaximo": 2,
  "concatenacao": "abbaba",
  "definicaoLinguagem": "L = { w ∈ Σ* | w casa com \"a*b*\" }",
  "pertenceALinguagem": false,
  "mensagemLinguagem": "A cadeia não pertence a L."
}
```

#### Comportamentos de erro

| Situação | `valida` | `mensagem` | Outros campos |
|---|---|---|---|
| Σ vazio/inválido | false | erro de `Alfabeto.de` | listas vazias, `concatenacao=null` |
| Cadeia com símbolo fora de Σ | false | `Símbolo 'c' na posição 2 não pertence a Σ = {a, b}.` | `simbolos=[]`, `tamanhoCadeia` ainda calculado |
| L malformada | true/false da cadeia | mensagem da cadeia | `mensagemLinguagem` com o erro de L |
| Σ*/Σ+ acima do limite | true/false da cadeia | mensagem original + erro de enumeração | listas vazias |
| `outraCadeia` inválida | true/false da cadeia | mensagem original + erro de concatenação | `concatenacao=null` |

#### `curl`

```bash
curl -X POST http://localhost:8080/api/linguagem/analisar \
  -H "Content-Type: application/json" \
  -d '{"sigma":"a,b","cadeia":"abba","comprimentoMaximo":2}'
```

### 4.3 `POST /api/automato/analisar`

**Controller:** `AutomatoController`
**DTO de entrada:** `AutomatoRequest`
**DTO de saída:** `AutomatoResponse`

#### Campos de entrada

| Campo | Tipo | Obrigatório | Papel |
|---|---|---|---|
| `sigma` | string | sim | Alfabeto Σ |
| `estados` | string | sim | Q, separado por vírgula/espaço |
| `estadoInicial` | string | sim | q0 |
| `estadosFinais` | string | não | F; vazio = nenhum estado final |
| `transicoes` | string | não | Linhas `estado:simbolo -> destino` |
| `afn` | boolean | não | `false` = AFD (padrão), `true` = AFN |
| `cadeia` | string | não | Cadeia a testar; `null` vira `""` |

#### Formato de `transicoes`

```
q0:a->q1
q1:b->q2
```

AFN:

```
q0:a->q0,q1
q1:b->q2
q0:ε->q2
```

- separadores de linha: `\n`, `\r\n` ou `;`;
- seta: `->` (não aceita `→` aqui);
- lado esquerdo: exatamente `estado:simbolo`;
- AFD: um destino; vírgula é erro;
- AFN: destinos separados por vírgula; ε/λ/eps aceitos.

#### Campos de saída

| Campo | Tipo | Significado |
|---|---|---|
| `aceita` | boolean | A cadeia foi aceita |
| `mensagem` | string | Explicação do resultado ou erro |
| `trace` | string | Passo a passo em texto |
| `resumoAutomato` | string | `Autômato AFD/AFN \| Σ=... \| Q=... \| q0=... \| F=...` |
| `alfabeto` | string | Σ formatado (vazio em erro) |

#### Exemplo AFD

Requisição:

```json
{
  "sigma": "a,b",
  "estados": "q0,q1,q2",
  "estadoInicial": "q0",
  "estadosFinais": "q2",
  "transicoes": "q0:a->q1\nq1:b->q2",
  "afn": false,
  "cadeia": "ab"
}
```

Resposta real:

```json
{
  "aceita": true,
  "mensagem": "Cadeia aceita (estado final 'q2' atingido).",
  "trace": "Início: estado = q0\nPasso 1: δ(q0, a) = q1\nPasso 2: δ(q1, b) = q2\n",
  "resumoAutomato": "Autômato AFD | Σ={a, b} | Q={q0, q1, q2} | q0=q0 | F={q2}",
  "alfabeto": "{a, b}"
}
```

#### Exemplo AFN

Requisição:

```json
{
  "sigma": "a,b",
  "estados": "q0,q1,q2",
  "estadoInicial": "q0",
  "estadosFinais": "q2",
  "transicoes": "q0:a->q0,q1\nq1:b->q2\nq0:ε->q2",
  "afn": true,
  "cadeia": "aab"
}
```

Resposta real:

```json
{
  "aceita": true,
  "mensagem": "Cadeia aceita (conjunto final [q2] contém estado de aceitação).",
  "trace": "Início (ε-fecho): [q0, q2]\nPasso 1: [q0, q2] --(a)--> [q0, q1, q2]\nPasso 2: [q0, q1, q2] --(a)--> [q0, q1, q2]\nPasso 3: [q0, q1, q2] --(b)--> [q2]\n",
  "resumoAutomato": "Autômato AFN | Σ={a, b} | Q={q0, q1, q2} | q0=q0 | F={q2}",
  "alfabeto": "{a, b}"
}
```

#### Comportamentos de erro

| Situação | `aceita` | `mensagem` |
|---|---|---|
| Σ inválido | false | `Alfabeto inválido: ...` |
| Q vazio | false | `É necessário informar pelo menos um estado.` |
| q0 vazio | false | `É necessário informar o estado inicial.` |
| Linha sem `->` ou sem `:` | false | erro com o número da entrada |
| AFD com vírgula no destino | false | `Transição não determinística...` |
| AFD com duplicata conflitante | false | `Transição duplicada/não determinística...` |
| Símbolo fora de Σ | false | `Símbolo 'x' na transição δ(...) não pertence a Σ...` |
| Transição indefinida na execução | false | `Transição indefinida: δ(q, s).` |
| AFN sem destino possível | false | `Nenhuma transição possível para o símbolo 's'...` |

#### `curl`

```bash
curl -X POST http://localhost:8080/api/automato/analisar \
  -H "Content-Type: application/json" \
  -d '{"sigma":"a,b","estados":"q0,q1","estadoInicial":"q0","estadosFinais":"q1","transicoes":"q0:a->q1","cadeia":"a"}'
```

### 4.4 `POST /api/glic/analisar`

**Controller:** `GlicController`
**DTO de entrada:** `GlicRequest`
**DTO de saída:** `GlicResponse`

#### Campos de entrada

| Campo | Tipo | Obrigatório | Papel |
|---|---|---|---|
| `sigma` | string | sim | Terminais Σ |
| `variaveis` | string | sim | Não-terminais V, separados por vírgula/espaço |
| `simboloInicial` | string | sim | S |
| `transicoes` | string | sim | Produções `A -> α \| β`, separadas por `;` ou linha |
| `cadeia` | string | não | Cadeia a derivar; `null` vira `""`; `ε`/`λ` viram vazio |

> **Nome herdado:** o campo se chama `transicoes` por compatibilidade com o formulário, mas o conteúdo são **produções**.

#### Campos de saída

| Campo | Tipo | Significado |
|---|---|---|
| `pertence` | boolean | Existe derivação para a cadeia |
| `mensagem` | string | Resultado ou erro |
| `trace` | string | Derivação passo a passo (ou motivo da rejeição) |
| `resumoGramatica` | string | `GLC Σ=... V=... S=... P={...}` |
| `alfabeto` | string | Σ formatado (vazio em erro) |

#### Exemplo

Requisição:

```json
{
  "sigma": "a,b",
  "variaveis": "S",
  "simboloInicial": "S",
  "transicoes": "S -> aSb | ε",
  "cadeia": "aaabbb"
}
```

Resposta real:

```json
{
  "pertence": true,
  "mensagem": "Cadeia \"aaabbb\" aceita pela GLC.",
  "trace": "Forma inicial: S\nPasso 1: S ⇒ aSb   [regra: S -> aSb]\nPasso 2: aSb ⇒ aaSbb   [regra: S -> aSb]\nPasso 3: aaSbb ⇒ aaaSbbb   [regra: S -> aSb]\nPasso 4: aaaSbbb ⇒ aaabbb   [regra: S -> ε]\nDerivação concluída em 4 passo(s) para \"aaabbb\".",
  "resumoGramatica": "GLC Σ={a, b} V=[S] S=S P={S -> aSb | ε}",
  "alfabeto": "{a, b}"
}
```

#### Comportamentos de erro

| Situação | `pertence` | `mensagem` |
|---|---|---|
| Variável com mais de 1 caractere | false | `Cada variável não-terminal deve ter exatamente 1 caractere...` |
| Variável em Σ | false | `O símbolo 'a' não pode pertencer simultaneamente a V e a Σ.` |
| S fora de V | false | `O símbolo inicial 'S' não está nas variáveis...` |
| Produção malformada | false | `Produção malformada: '...'. Use o formato 'A -> α | β'.` |
| Alternativa vazia | false | `Alternativa vazia em '...'. Use 'ε' ou 'λ'...` |
| Símbolo fora de V ∪ Σ | false | `Símbolo 'x' na produção '...' não pertence a V ∪ Σ.` |
| Cadeia com símbolo fora de Σ | false | `Símbolo fora de Σ: ...` |
| Sem derivação | false | `Cadeia "..." rejeitada.` + trace |

#### `curl`

```bash
curl -X POST http://localhost:8080/api/glic/analisar \
  -H "Content-Type: application/json" \
  -d '{"sigma":"a,b","variaveis":"S","simboloInicial":"S","transicoes":"S -> aSb | ε","cadeia":"aaabbb"}'
```

### 4.5 `POST /api/ap/analisar`

**Controller:** `APController`
**DTO de entrada:** `APRequest`
**DTO de saída:** `APResponse`

#### Campos de entrada

| Campo | Tipo | Obrigatório | Papel |
|---|---|---|---|
| `cadeia` | string | não | Entrada; `null` vira `""` |
| `estadoInicial` | string | sim | q0 |
| `estadosFinais` | lista de strings | sim | F; pelo menos um não vazio |
| `simboloInicialPilha` | string | sim | Z0; exatamente 1 caractere |
| `transicoes` | lista de objetos | sim | Tabela δ |

Cada transição:

| Campo | Tipo | Papel |
|---|---|---|
| `estadoAtual` | string | Origem |
| `simboloLido` | string | Símbolo da entrada ou ε |
| `simboloTopo` | string | Topo exigido ou ε |
| `novoEstado` | string | Destino |
| `simbolosEmpilhar` | string | Sequência a empilhar ou ε |

#### Campos de saída

| Campo | Tipo | Significado |
|---|---|---|
| `aceita` | boolean | Aceitação por estado final |
| `mensagem` | string | Resultado ou motivo da rejeição |
| `estadoFinal` | string/null | Estado em que parou |
| `pilhaFinal` | lista | Conteúdo da pilha (base → topo) |
| `passos` | lista | Trace completo |

Cada passo:

| Campo | Tipo | Significado |
|---|---|---|
| `passo` | int | Índice (0 = início) |
| `estadoAtual` | string | Estado após a transição (ou inicial no passo 0) |
| `simboloLido` | string | Símbolo consumido (`-` no passo 0) |
| `cadeiaRestante` | string | Entrada restante (`ε` se vazia) |
| `transicao` | string | `δ(...) → (...)` ou `Início` |
| `operacaoPilha` | string | `Empilhou`, `Desempilhou`, ambos ou `Sem alteração` |
| `pilha` | lista | Pilha após a operação (base → topo) |

#### Exemplo real — `L = {aⁿbⁿ | n ≥ 1}`, `aabb`

Requisição:

```json
{
  "cadeia": "aabb",
  "estadoInicial": "q0",
  "estadosFinais": ["q2"],
  "simboloInicialPilha": "Z",
  "transicoes": [
    { "estadoAtual": "q0", "simboloLido": "a", "simboloTopo": "Z", "novoEstado": "q0", "simbolosEmpilhar": "AZ" },
    { "estadoAtual": "q0", "simboloLido": "a", "simboloTopo": "A", "novoEstado": "q0", "simbolosEmpilhar": "AA" },
    { "estadoAtual": "q0", "simboloLido": "b", "simboloTopo": "A", "novoEstado": "q1", "simbolosEmpilhar": "ε" },
    { "estadoAtual": "q1", "simboloLido": "b", "simboloTopo": "A", "novoEstado": "q1", "simbolosEmpilhar": "ε" },
    { "estadoAtual": "q1", "simboloLido": "ε", "simboloTopo": "Z", "novoEstado": "q2", "simbolosEmpilhar": "Z" }
  ]
}
```

Resposta real (resumida):

```json
{
  "aceita": true,
  "mensagem": "Cadeia aceita em 5 passo(s).",
  "estadoFinal": "q2",
  "pilhaFinal": ["Z"],
  "passos": [
    { "passo": 0, "estadoAtual": "q0", "simboloLido": "-", "cadeiaRestante": "aabb", "transicao": "Início", "operacaoPilha": "Empilhou Z", "pilha": ["Z"] },
    { "passo": 1, "estadoAtual": "q0", "simboloLido": "a", "cadeiaRestante": "abb", "transicao": "δ(q0, a, Z) → (q0, AZ)", "operacaoPilha": "Desempilhou Z; Empilhou AZ", "pilha": ["Z", "A"] },
    { "passo": 2, "estadoAtual": "q0", "simboloLido": "a", "cadeiaRestante": "bb", "transicao": "δ(q0, a, A) → (q0, AA)", "operacaoPilha": "Desempilhou A; Empilhou AA", "pilha": ["Z", "A", "A"] },
    { "passo": 3, "estadoAtual": "q1", "simboloLido": "b", "cadeiaRestante": "b", "transicao": "δ(q0, b, A) → (q1, ε)", "operacaoPilha": "Desempilhou A", "pilha": ["Z", "A"] },
    { "passo": 4, "estadoAtual": "q1", "simboloLido": "b", "cadeiaRestante": "ε", "transicao": "δ(q1, b, A) → (q1, ε)", "operacaoPilha": "Desempilhou A", "pilha": ["Z"] },
    { "passo": 5, "estadoAtual": "q2", "simboloLido": "ε", "cadeiaRestante": "ε", "transicao": "δ(q1, ε, Z) → (q2, Z)", "operacaoPilha": "Desempilhou Z; Empilhou Z", "pilha": ["Z"] }
  ]
}
```

#### Comportamentos de erro

| Situação | `aceita` | `mensagem` |
|---|---|---|
| Sem estado inicial | false | `Informe o estado inicial do Autômato com Pilha.` |
| Sem estados finais | false | `Informe pelo menos um estado final.` |
| Z0 com mais de 1 caractere | false | `O símbolo inicial da pilha deve ter exatamente 1 caractere...` |
| Sem transições | false | `Informe pelo menos uma transição.` |
| Transição sem estado | false | `Transição incompleta na linha N...` |
| Leitura/topo > 1 caractere | false | `...deve ter 1 caractere ou ε.` |
| Duplicata `(estado, leitura, topo)` | false | `Transição duplicada na linha N...` |
| Sem transição aplicável | false | `Nenhuma transição definida para (...)` |
| Limite de 2000 passos | false | `Limite máximo de 2000 passos atingido...` |

#### `curl`

```bash
curl -X POST http://localhost:8080/api/ap/analisar \
  -H "Content-Type: application/json" \
  --data-binary "@ap.json"
```

### 4.6 `POST /api/simular`

**Controller:** `SimuladorController`
**DTO de entrada:** `SimulacaoRequest`
**DTO de saída:** `SimulacaoResponse`

#### Campos de entrada

| Campo | Tipo | Obrigatório | Papel |
|---|---|---|---|
| `estadoInicial` | string | sim | q0 |
| `estadoFinal` | string | sim | Um ou mais estados finais, separados por vírgula/espaço |
| `cadeia` | string | não | Conteúdo inicial da fita; `null` vira `""` |
| `transicoes` | lista | não | Tabela δ |

Cada transição:

| Campo | Tipo | Papel |
|---|---|---|
| `estadoAtual` | string | Origem |
| `simboloLido` | string | Símbolo lido; exatamente 1 caractere |
| `novoEstado` | string | Destino |
| `simboloEscrito` | string | Símbolo gravado; exatamente 1 caractere |
| `movimento` | string | `R`, `L` ou `S` (maiúscula/minúscula) |

#### Campos de saída

| Campo | Tipo | Significado |
|---|---|---|
| `aceita` | boolean | Chegou a um estado final |
| `estadoFinal` | string | Estado em que parou (vazio em erro de validação) |
| `fitaFinal` | string | Fita completa, incluindo padding |
| `mensagem` | string | Resultado ou motivo da rejeição/interrupção |
| `passos` | lista | Trace completo |

Cada passo:

| Campo | Tipo | Significado |
|---|---|---|
| `passo` | int | Índice a partir de 0 |
| `estadoAtual` | string | Estado no início do passo |
| `simboloLido` | string | Símbolo lido no início do passo |
| `fita` | string | Fita no início do passo (antes de escrever/mover) |
| `cabecote` | int | Índice do cabeçote no início do passo |
| `transicao` | objeto | Transição aplicada (`estadoAtual`, `simboloLido`, `novoEstado`, `simboloEscrito`, `movimento`) |

#### Exemplo real — soma `3 + 2`

Requisição:

```json
{
  "estadoInicial": "q0",
  "estadoFinal": "q3",
  "cadeia": "000100",
  "transicoes": [
    { "estadoAtual": "q0", "simboloLido": "0", "novoEstado": "q0", "simboloEscrito": "0", "movimento": "R" },
    { "estadoAtual": "q0", "simboloLido": "1", "novoEstado": "q1", "simboloEscrito": "0", "movimento": "R" },
    { "estadoAtual": "q1", "simboloLido": "0", "novoEstado": "q1", "simboloEscrito": "0", "movimento": "R" },
    { "estadoAtual": "q1", "simboloLido": "B", "novoEstado": "q2", "simboloEscrito": "B", "movimento": "L" },
    { "estadoAtual": "q2", "simboloLido": "0", "novoEstado": "q3", "simboloEscrito": "B", "movimento": "S" }
  ]
}
```

Resposta real (resumida):

```json
{
  "aceita": true,
  "estadoFinal": "q3",
  "fitaFinal": "B00000BB",
  "mensagem": "Cadeia aceita no estado final 'q3' em 8 passo(s).",
  "passos": [
    { "passo": 0, "estadoAtual": "q0", "simboloLido": "0", "fita": "B000100B", "cabecote": 1, "transicao": { "estadoAtual": "q0", "simboloLido": "0", "novoEstado": "q0", "simboloEscrito": "0", "movimento": "R" } },
    { "passo": 1, "estadoAtual": "q0", "simboloLido": "0", "fita": "B000100B", "cabecote": 2, "transicao": { "estadoAtual": "q0", "simboloLido": "0", "novoEstado": "q0", "simboloEscrito": "0", "movimento": "R" } },
    { "passo": 2, "estadoAtual": "q0", "simboloLido": "0", "fita": "B000100B", "cabecote": 3, "transicao": { "estadoAtual": "q0", "simboloLido": "0", "novoEstado": "q0", "simboloEscrito": "0", "movimento": "R" } },
    { "passo": 3, "estadoAtual": "q0", "simboloLido": "1", "fita": "B000100B", "cabecote": 4, "transicao": { "estadoAtual": "q0", "simboloLido": "1", "novoEstado": "q1", "simboloEscrito": "0", "movimento": "R" } },
    { "passo": 4, "estadoAtual": "q1", "simboloLido": "0", "fita": "B000000B", "cabecote": 5, "transicao": { "estadoAtual": "q1", "simboloLido": "0", "novoEstado": "q1", "simboloEscrito": "0", "movimento": "R" } },
    { "passo": 5, "estadoAtual": "q1", "simboloLido": "0", "fita": "B000000B", "cabecote": 6, "transicao": { "estadoAtual": "q1", "simboloLido": "0", "novoEstado": "q1", "simboloEscrito": "0", "movimento": "R" } },
    { "passo": 6, "estadoAtual": "q1", "simboloLido": "B", "fita": "B000000B", "cabecote": 7, "transicao": { "estadoAtual": "q1", "simboloLido": "B", "novoEstado": "q2", "simboloEscrito": "B", "movimento": "L" } },
    { "passo": 7, "estadoAtual": "q2", "simboloLido": "0", "fita": "B000000B", "cabecote": 6, "transicao": { "estadoAtual": "q2", "simboloLido": "0", "novoEstado": "q3", "simboloEscrito": "B", "movimento": "S" } }
  ]
}
```

#### Comportamentos de erro

| Situação | `aceita` | `estadoFinal` | `mensagem` |
|---|---|---|---|
| Sem estado inicial | false | `""` | `É necessário informar o estado inicial.` |
| Sem estado final | false | `""` | `É necessário informar pelo menos um estado final.` |
| Linha totalmente vazia | — | — | ignorada |
| Linha incompleta | false | `""` | `Transição N incompleta: preencha todos os campos.` |
| Símbolo lido/escrito com 2+ caracteres | false | `""` | `...deve ter exatamente 1 caractere...` |
| Movimento inválido | false | `""` | `...movimento inválido 'X'. Use R, L ou S.` |
| Duplicata `(estado, símbolo)` | false | `""` | `Transição duplicada para (...) na linha N...` |
| Sem transição na execução | false | estado atual | `Cadeia rejeitada: nenhuma transição definida para (...)` |
| Limite de 2000 passos | false | estado atual | `Execução interrompida: limite de 2000 passos...` |

#### `curl`

```bash
curl -X POST http://localhost:8080/api/simular \
  -H "Content-Type: application/json" \
  --data-binary "@payload-soma-unaria.json"
```

### 4.7 `POST /api/scanner/analisar`

**Controller:** `ScannerController`
**DTO de entrada:** `ScannerRequest`
**DTO de saída:** `ScannerResponse`

#### Campos

| Campo | Tipo | Papel |
|---|---|---|
| `entrada` | string | Expressão de atribuição |

Saída:

| Campo | Tipo | Significado |
|---|---|---|
| `valida` | boolean | Lexer + parser aceitaram |
| `mensagem` | string | Resultado ou erro |
| `tokens` | lista | Tokens com `type`, `lexeme`, `position` |

#### Exemplo real

Requisição:

```json
{ "entrada": "total = ((a + b) * c) - 10" }
```

Resposta (resumida):

```json
{
  "valida": true,
  "mensagem": "Expressão válida.",
  "tokens": [
    { "type": "ID", "lexeme": "total", "position": 0 },
    { "type": "ASSIGN", "lexeme": "=", "position": 6 },
    { "type": "LPAREN", "lexeme": "(", "position": 8 },
    { "type": "LPAREN", "lexeme": "(", "position": 9 },
    { "type": "ID", "lexeme": "a", "position": 10 },
    { "type": "PLUS", "lexeme": "+", "position": 12 },
    { "type": "ID", "lexeme": "b", "position": 14 },
    { "type": "RPAREN", "lexeme": ")", "position": 15 },
    { "type": "MULTIPLY", "lexeme": "*", "position": 17 },
    { "type": "ID", "lexeme": "c", "position": 19 },
    { "type": "RPAREN", "lexeme": ")", "position": 20 },
    { "type": "MINUS", "lexeme": "-", "position": 22 },
    { "type": "NUM", "lexeme": "10", "position": 24 },
    { "type": "EOF", "lexeme": "", "position": 26 }
  ]
}
```

#### Erros

| Situação | `valida` | `tokens` | `mensagem` |
|---|---|---|---|
| Entrada em branco | false | `[]` | `Informe uma expressão para analisar.` |
| Caractere fora do alfabeto | false | `[]` | `Caracter invalido: X na posição N` |
| Sintaxe inválida | false | tokens gerados | erro do parser, ex.: `Era esperado número, identificador ou '(' na posição 24` |

---

## 5. Controllers em detalhe

### 5.1 `LinguagemController`

**Arquivo:** `src/main/java/com/br/unifor/simulador_maquina_turing/LinguagemController.java`
**Rota base:** `/api/linguagem`
**Endpoint:** `POST /analisar`

Fluxo, linha a linha:

1. Cria `LinguagemResponse`.
2. Lê `cadeia`; se `null`, usa `""`.
3. Lê `comprimentoMaximo`; se `null`, usa `COMPRIMENTO_PADRAO = 3`; grava no response.
4. Tenta `Alfabeto.de(request.getSigma())`; em `EntradaInvalidaException`, devolve `comErro(...)`.
5. Preenche `alfabeto`, `quantidadeSimbolos`, `cadeia` e `tamanhoCadeia`.
6. Cria `LinguagemFormal`.
7. Tenta `alfabeto.validarCadeia(cadeia)`:
   - sucesso: `valida=true`, mensagem (“Cadeia válida para Σ.” ou “Cadeia vazia (λ) pertence a Σ e tem tamanho 0.”) e `simbolos=linguagem.simbolos(cadeia)`;
   - falha: `valida=false`, mensagem da exceção, `simbolos=[]`.
8. Se `linguagem` foi informada (não vazia):
   - tenta `Linguagem.de(alfabeto, tipoLinguagem, linguagem)`;
   - sucesso: grava `definicaoLinguagem`; se a cadeia é válida, calcula `pertenceALinguagem` e `mensagemLinguagem`;
   - falha: grava `mensagemLinguagem` com o erro.
9. Tenta `alfabeto.estrela(comprimentoMaximo)` e `alfabeto.mais(comprimentoMaximo)`; se falhar, acrescenta a mensagem de erro e devolve listas vazias.
10. Se `outraCadeia` foi informada, tenta `alfabeto.concatenar(cadeia, outraCadeia)`; se falhar, acrescenta “Concatenação: ...” à mensagem.
11. Devolve o response.

**Pontos de atenção:**

- `tamanhoCadeia` é calculado **antes** da validação; uma cadeia inválida ainda informa o tamanho.
- `simbolos` é preenchido apenas quando a cadeia é válida.
- `pertenceALinguagem` só é calculado quando `valida=true`.
- O erro de Σ usa `comErro`, que zera listas e campos de L.
- `comprimentoMaximo` pode ser negativo; `Alfabeto.enumerar` valida e devolve erro.

### 5.2 `AutomatoController`

**Arquivo:** `src/main/java/com/br/unifor/simulador_maquina_turing/automato/AutomatoController.java`
**Rota base:** `/api/automato`
**Endpoint:** `POST /analisar`

Fluxo:

1. Cria `AutomatoResponse`.
2. `Alfabeto.de(request.sigma)`; erro → `erro(response, "Alfabeto inválido: ...")`.
3. `parseConjunto(request.estados)` (split `[,\s]+`); vazio → erro.
4. `estadoInicial` obrigatório; `trim`.
5. `parseConjunto(request.estadosFinais)` (pode ser vazio).
6. Cria mapas `transicaoAFD` e `transicaoAFN`.
7. Se `transicoes` não vazio:
   - divide por `[\r\n;]+`;
   - para cada linha não vazia:
     - exige exatamente um `->`;
     - exige exatamente um `:` no lado esquerdo;
     - `estadoAtual` e `simbolo` não vazios; destino não vazio;
     - chave `estado:simbolo`;
     - AFN: destinos por vírgula, remove vazios, une sem duplicatas;
     - AFD: se houver vírgula → erro; se já existe destino diferente → erro; grava.
8. Cria `AutomatoFormal` com os mapas.
9. Chama `analisar(cadeia)`.
10. Preenche `aceita`, `mensagem`, `trace`.
11. Monta `resumoAutomato` com tipo, Σ, Q, q0 e F.
12. Devolve.

**Validações formais em `AutomatoFormal`:**

- `validarDefinicao()` é chamado antes de processar a cadeia;
- Q não vazio; q0 ∈ Q; todo F ∈ Q;
- AFD: origem ∈ Q; símbolo não ε; símbolo ∈ Σ; destino ∈ Q;
- AFN: origem ∈ Q; símbolo ε ou ∈ Σ; destino não vazio; todo destino ∈ Q.

**Detalhe:** `Alfabeto.pertence(String)` verifica **todos** os caracteres. Se uma transição usar um símbolo com dois caracteres (`q0:ab->q1`) e ambos pertencerem a Σ, a validação passa, mas a cadeia é tokenizada em símbolos de 1 caractere e a transição nunca casa. É uma limitação silenciosa; o formulário sugere símbolos de 1 caractere.

### 5.3 `GlicController`

**Arquivo:** `src/main/java/com/br/unifor/simulador_maquina_turing/glic/GlicController.java`
**Rota base:** `/api/glic`
**Endpoint:** `POST /analisar`

Fluxo:

1. Cria `GlicResponse`.
2. Tenta `GlicFormal.de(sigma, variaveis, transicoes, simboloInicial)`.
3. Em `EntradaInvalidaException`, devolve `erro(response, mensagem)`.
4. Chama `glic.analisar(cadeia)`.
5. Preenche `alfabeto`, `pertence`, `mensagem`, `trace`, `resumoGramatica`.
6. Devolve.

**Detalhe:** o controller não valida nada por conta própria; toda a validação está na fábrica `GlicFormal.de`. Isso mantém o controller fino.

### 5.4 `APController`

**Arquivo:** `src/main/java/com/br/unifor/simulador_maquina_turing/ap/APController.java`
**Rota base:** `/api/ap`
**Endpoint:** `POST /analisar`

Fluxo:

1. Se `request == null` ou estado inicial vazio → erro.
2. Se `estadosFinais` nulo/vazio → erro.
3. Se `simboloInicialPilha` vazio ou com tamanho ≠ 1 → erro.
4. Se `transicoes` nulo/vazio → erro.
5. Normaliza os estados finais (trim, remove vazios); se sobrar nenhum → erro.
6. Para cada transição:
   - exige `estadoAtual` e `novoEstado`;
   - normaliza leitura/topo/empilhar com `AutomatoPilha.normalizarEpsilon`;
   - leitura e topo com no máximo 1 caractere;
   - chave `estado|leitura|topo`; duplicata → erro;
   - cria `TransicaoAP` normalizada.
7. Cria `AutomatoPilha` e chama `simular(cadeia)`.
8. Devolve o `APResponse` produzido pelo domínio.

**Detalhe:** o AP não recebe Q nem Σ; os estados são inferidos das transições, do estado inicial e dos finais. O alfabeto de entrada também não é declarado — qualquer caractere da cadeia é comparado literalmente com `simboloLido`.

### 5.5 `SimuladorController`

**Arquivo:** `src/main/java/com/br/unifor/simulador_maquina_turing/SimuladorController.java`
**Rota base:** `/api`
**Endpoint:** `POST /simular`

Fluxo:

1. Exige `estadoInicial` e `estadoFinal` não vazios; erro → `erro(...)`.
2. `trim` nos estados; `cadeia` nula vira `""`.
3. Cria `MaquinaTuring(estadoInicial, estadoFinal, new Fita(cadeia))`.
4. Cria `Set<String> chavesVistas` para detectar duplicatas.
5. Para cada transição:
   - `null` ou todos os campos vazios → ignora a linha;
   - `trim` em todos os campos;
   - se algum campo ficar vazio → erro “Transição N incompleta”;
   - `simboloLido` e `simboloEscrito` devem ter exatamente 1 caractere;
   - `movimento` deve ter exatamente 1 caractere e ser `R`, `L` ou `S` (após `toUpperCase`);
   - chave `estado + "\0" + símbolo`; duplicata → erro;
   - adiciona `Transicao`.
6. `maquina.executar()`.
7. Monta `SimulacaoResponse` com `aceita`, `estadoFinal`, `fitaFinal`, `mensagem`, `passos`.
8. Devolve.

**Detalhe:** o erro de validação devolve `estadoFinal=""`, `fitaFinal=""`, `passos=[]`, `aceita=false`. O frontend mostra a mensagem no bloco de erro.

### 5.6 `ScannerController`

**Arquivo:** `src/main/java/com/br/unifor/simulador_maquina_turing/ScannerController.java`
**Rota base:** `/api/scanner`
**Endpoint:** `POST /analisar`

Fluxo:

1. `entrada` nula vira `""`.
2. Se `isBlank()` → `valida=false`, mensagem, tokens vazios.
3. `new Lexer().tokenSize(entrada)`; `IllegalArgumentException` → `valida=false`, mensagem, tokens vazios.
4. Guarda os tokens no response.
5. `new Parser(tokens).parser()`; sucesso → `valida=true`, “Expressão válida.”; `ParseException` → `valida=false`, mensagem.
6. Devolve (os tokens permanecem mesmo se o parser falhar).

---

## 6. Lógica dos algoritmos

### 6.1 Núcleo — `Alfabeto`

#### 6.1.1 Leitura de Σ

```
de(descricao):
  se descricao nula/vazia → erro
  limpa = trim(descricao)
  se contém ',' ou algum whitespace:
      partes = split(limpa, "[,\s]+")
      para cada parte:
          se vazia → ignora
          se length > 1 → erro
          adiciona o caractere
  senão:
      para cada caractere → adiciona
  se vazio → erro
  se contém whitespace → erro
  retorna Alfabeto(LinkedHashSet)
```

O `LinkedHashSet` preserva a ordem de digitação e remove duplicatas. `formatar()` devolve `{a, b}`.

#### 6.1.2 Pertinência, tamanho e concatenação

```
pertence(char c) → simbolos.contains(c)
pertence(String s) → todos os caracteres de s pertencem a Σ
validarCadeia(s) → no primeiro caractere fora de Σ, lança EntradaInvalidaException com posição
tamanho(s) → s == null ? 0 : s.length()
concatenar(a, b) → valida a e b; retorna a + b
```

#### 6.1.3 Enumeração de Σ* e Σ⁺

```
estrela(k) → enumerar(0, k)
mais(k)    → enumerar(1, k)

enumerar(min, max):
  se max < 0 ou max > 12 → erro
  se max < min → erro
  total = 0
  para i = min..max:
      total += |Σ|^i (limitado a 501)
      se total > 500 → erro
  resultado = []
  para i = min..max:
      gerar("", i, resultado)
  retorna resultado

gerar(prefixo, restante, saida):
  se restante == 0 → saida.add(prefixo)
  senão, para cada c em Σ → gerar(prefixo + c, restante - 1, saida)
```

A contagem antecipada evita gerar uma lista gigante para depois descobrir que passou do teto. A ordem final é: todas as cadeias de tamanho `min`, depois `min+1`, etc.; dentro de cada tamanho, na ordem dos símbolos de Σ.

### 6.2 Núcleo — `Linguagem`

```
de(alfabeto, tipo, definicao):
  se definicao vazia → erro
  modo = tipo?.toUpperCase() ?? ""
  se modo vazio:
      se definicao contém algum de "*+?|()" → "REGEX"
      senão → "FINITA"
  switch modo:
      FINITA/FINITO/CONJUNTO → finita
      REGEX/REGULAR/PADRAO/PADRÃO → regular
      default → erro
```

**Finita:**

```
para cada parte de split(lista, "[,\s]+"):
    se vazia → ignora
    palavra = parte == "λ" ? "" : parte
    alfabeto.validarCadeia(palavra)
    adiciona ao LinkedHashSet
se vazio → erro
descrição = "L = {..}"
pertinencia = palavras::contains
```

**Regular:**

```
para cada símbolo de Σ:
    se símbolo é operador (*+?|()) → erro
regex = ""
para cada caractere da expressão:
    se whitespace → ignora
    se operador → acrescenta
    senão se pertence a Σ → acrescenta Pattern.quote(caractere)
    senão → erro
se regex vazio → erro
compila Pattern
pertinencia = matcher(cadeia).matches()
```

`matches()` exige que a cadeia inteira case; `a*b*` aceita `""`, `a`, `aa`, `b`, `ab`, mas rejeita `abba` (depois de `b` não pode voltar `a`).

### 6.3 Módulo 1 — `LinguagemFormal`

```
simbolos(cadeia):
  tokenizador = new Tokenizador(
      [RegraToken.deUmCaractere("SIMBOLO", c -> alfabeto.pertence((char) c))],
      ignorarEspacos=false,
      marcadorDeFim=false)
  retorna tokenizador.tokenizar(cadeia)
```

Como `ignorarEspacos=false` e `marcadorDeFim=false`, a lista contém exatamente um `SimboloLido` por caractere da cadeia, sem token EOF. Cada símbolo tem `classe="SIMBOLO"`, `lexema` e `posicao`.

### 6.4 Módulo 2 — `AutomatoFormal`

#### 6.4.1 Estruturas

| Estrutura | Chave | Valor |
|---|---|---|
| `transicaoAFD` | `"estado:símbolo"` | `"novoEstado"` |
| `transicaoAFN` | `"estado:símbolo"` | `List<String>` de destinos |
| `estados` | — | `LinkedHashSet` |
| `estadosFinais` | — | `LinkedHashSet` |

#### 6.4.2 Análise AFD

```
estadoAtual = q0
trace = "Início: estado = q0\n"
para i = 0..simbolos.size-1:
    s = simbolos[i]
    prox = transicaoAFD["estadoAtual:s"]
    se prox == null:
        trace += "Passo i+1: δ(estadoAtual, s) = ∅ (indefinida)\n"
        retorna (false, "Transição indefinida: δ(...)", trace)
    trace += "Passo i+1: δ(estadoAtual, s) = prox\n"
    estadoAtual = prox
aceita = estadosFinais.contains(estadoAtual)
retorna (aceita, mensagem, trace)
```

#### 6.4.3 Análise AFN

```
corrente = fechoEpsilon({q0})
trace = "Início (ε-fecho): " + corrente + "\n"
para i = 0..simbolos.size-1:
    s = simbolos[i]
    alcancados = {}
    para cada estado em corrente:
        destinos = transicaoAFN["estado:s"]
        se destinos != null → alcancados.addAll(destinos)
    proximos = fechoEpsilon(alcancados)
    trace += "Passo i+1: corrente --(s)--> proximos\n"
    se proximos vazio → rejeita
    corrente = proximos
aceita = algum estado de corrente ∈ F
```

#### 6.4.4 ε-fecho

```
fechoEpsilon(origem):
  fecho = LinkedHashSet(origem)
  fila = ArrayDeque(origem)
  enquanto fila não vazia:
      atual = fila.poll()
      para eps em {"ε","λ","eps"}:
          destinos = transicaoAFN["atual:eps"]
          se destinos != null:
              para cada destino:
                  se fecho.add(destino) → fila.add(destino)
  retorna fecho
```

A busca é BFS e termina mesmo com ciclos ε, pois `fecho.add` só enfileira estados novos.

### 6.5 Módulo 3 — `GlicFormal`

#### 6.5.1 Parsing das produções

```
de(sigma, variaveisTexto, producoesTexto, simboloInicial):
  alfabeto = Alfabeto.de(sigma)
  V = {}
  para cada v em split(variaveisTexto, "[,\s]+"):
      se v.length != 1 → erro
      se alfabeto.pertence(v) → erro
      V.add(v)
  se V vazio → erro
  se simboloInicial vazio → erro
  se simboloInicial não está em V → erro
  se producoesTexto vazio → erro
  P = LinkedHashMap
  para cada bloco em split(producoesTexto, "[;\r\n]+"):
      se vazio → ignora
      partes = split(bloco, "->|→")
      se partes.length != 2 → erro
      variavel = trim(partes[0])
      se variavel não está em V → erro
      para cada alternativa em split(partes[1], "\|", -1):
          se vazia → erro
          se "ε" ou "λ" → normalizada = ""
          senão:
              para cada c: se c não em Σ e não em V → erro
              normalizada = alternativa
          adiciona se ainda não existe
  se P vazio → erro
  retorna GlicFormal(...)
```

#### 6.5.2 BFS por derivação mais à esquerda

```
analisar(cadeia):
  w = trim(cadeia); se "ε"/"λ" → ""
  valida w em Σ
  fila = [(S, [])]
  visitados = {S}
  maxComprimento = max(|w|*2 + 4, 14)
  explorados = 0
  enquanto fila não vazia e explorados < 25000:
      (forma, passos) = fila.poll()
      explorados++
      idx = primeiro não-terminal de forma
      se idx == -1:
          se forma == w → sucesso (trace)
          senão → continua
      prefixo = forma[0..idx)
      se w não começa com prefixo → poda
      sufixo = forma[últimoNT+1..]
      se w não termina com sufixo → poda
      se contarTerminais(forma) > |w| → poda
      nt = forma[idx]
      para cada rhs em P[nt]:
          nova = forma[0..idx) + rhs + forma[idx+1..]
          se |nova| > maxComprimento → ignora
          se nova já visitada → ignora
          visitados.add(nova)
          fila.add((nova, passos + ["Passo ...: forma ⇒ nova [regra: nt -> rhs]"]))
  rejeita (limite ou ausência de derivação)
```

**Por que as podas são corretas:**

- em GLC, os terminais já produzidos no prefixo/sufixo nunca mudam; se não casam com a cadeia, nenhuma expansão futura corrige;
- a quantidade de terminais nunca diminui; se já passou de `|w|`, não há como voltar;
- o conjunto `visitados` evita repetir a mesma forma sentencial, o que poderia gerar ciclos (ex.: `A → A`).

**Limitação:** o limite `max(|w|*2 + 4, 14)` pode cortar derivações que passam por formas intermediárias longas. Para gramáticas didáticas, é suficiente.

### 6.6 Módulo 4 — `AutomatoPilha`

#### 6.6.1 Estruturas

| Estrutura | Papel |
|---|---|
| `Pilha` | `ArrayList<String>`; topo no fim |
| `tabelaTransicoes` | `HashMap<String, TransicaoAP>` com chave `estado|leitura|topo` |
| `estadosFinais` | `HashSet<String>` |
| `simboloInicialPilha` | empilhado no início |

#### 6.6.2 Busca de transição

```
buscarTransicao(estado, entrada, topo):
  topoNorm = topo ?? ""
  se entrada != null:
      t = tabela[estado|entrada|topoNorm]; se existe → retorna
      t = tabela[estado|entrada|""];      se existe → retorna
  t = tabela[estado|""|topoNorm]; se existe → retorna
  t = tabela[estado|""|""];       se existe → retorna
  retorna null
```

A ordem define a política: primeiro tenta consumir a entrada com o topo exato; depois consumir a entrada com topo curinga; depois ε com topo exato; por fim ε com topo curinga. Isso é **determinístico**, não uma exploração de todos os caminhos de um AP não determinístico.

#### 6.6.3 Loop de simulação

```
simular(cadeia):
  pilha = [Z0]
  passos = [Passo 0 (Início)]
  estado = q0; pos = 0; passo = 0
  enquanto passo < 2000:
      se pos == |cadeia| e estado ∈ F → aceita
      entrada = pos < |cadeia| ? cadeia[pos] : null
      topo = pilha.topo()
      t = buscarTransicao(estado, entrada, topo)
      se t == null → rejeita
      se t.leitura != ε → pos++
      se t.topo != ε → pilha.desempilhar()
      se t.empilhar != ε:
          para i = |t.empilhar|-1..0:
              pilha.empilhar(t.empilhar[i])
      estado = t.novoEstado
      passo++
      passos.add(Passo ...)
  rejeita por limite
```

**Detalhe da ordem de empilhamento:** para empilhar `AZ` com `A` no topo, o código empilha `Z` e depois `A`; a pilha fica `[..., Z, A]`, com `A` no topo. É o comportamento correto para a convenção “o primeiro símbolo da sequência é o topo”.

**Aceitação:** no início do loop, antes de tentar qualquer transição. Isso significa que, se a entrada acabou e o estado é final, o AP aceita imediatamente, mesmo que houvesse uma transição ε possível. A pilha não precisa estar vazia.

### 6.7 Módulo 5 — `MaquinaTuring`

#### 6.7.1 Estruturas

| Estrutura | Papel |
|---|---|
| `Fita` | `ArrayList<Character>` + índice `cabecote` |
| `transicoes` | `HashMap<String, Transicao>` com chave `estado\0símbolo` |
| `estadosFinais` | `LinkedHashSet<String>` (pode ter vários) |
| `aceita` | flag de aceitação |
| `mensagem` | explicação do resultado |
| `MAX_PASSOS` | 2000 |

#### 6.7.2 Loop

```
executar():
  passo = 0; passos = []
  aceita = false
  enquanto estadoAtual não está em estadosFinais:
      se passo >= 2000:
          mensagem = "Execução interrompida..."
          retorna passos
      símbolo = fita.ler()
      t = transicoes[estadoAtual + "\0" + símbolo]
      se t == null:
          mensagem = "Cadeia rejeitada..."
          retorna passos
      passos.add(Passo(passo, estadoAtual, símbolo, fita.conteudo(), fita.getCabecote(), t))
      fita.escrever(t.simboloEscrito)
      fita.mover(t.movimento)
      estadoAtual = t.novoEstado
      passo++
  aceita = true
  mensagem = "Cadeia aceita..."
  retorna passos
```

**Ordem importante:** o `Passo` é registrado **antes** de escrever e mover. A fita e o cabeçote do passo representam o **início** daquele passo. A transição registrada é a que será aplicada. O passo seguinte já mostra o efeito.

#### 6.7.3 `Fita`

```
Fita(entrada):
  celulas = [B] + entrada + [B]
  cabecote = 1

ler() → celulas[cabecote]
escrever(s) → celulas[cabecote] = s
mover('R') → cabecote++; se passou do fim, adiciona B
mover('L') → cabecote--; se < 0, insere B no início e cabecote=0
mover('S') → nada
conteudo() → concatena todas as células
```

O padding inicial e final é **sempre** incluído no `fitaFinal`. Para ler o resultado da soma, conte apenas os `0`.

### 6.8 Scanner — `Lexer`, `Tokenizador` e `Parser`

#### 6.8.1 Regras léxicas

| Classe | Início | Continuação |
|---|---|---|
| `ID` | letra | letra, dígito ou `_` |
| `NUM` | dígito | dígito |
| `ASSIGN` | `=` | — |
| `PLUS` | `+` | — |
| `MINUS` | `-` | — |
| `MULTIPLY` | `*` | — |
| `DIVIDE` | `/` | — |
| `LPAREN` | `(` | — |
| `RPAREN` | `)` | — |

O `Tokenizador` ignora espaços, aplica a primeira regra que inicia o caractere e faz leitura gulosa (enquanto `continuaCom`). Ao final, adiciona `EOF` com posição `|entrada|`.

#### 6.8.2 Gramática do parser

```
S → ID = E
E → T ((+ | -) T)*
T → F ((* | /) F)*
F → NUM | ID | ( E )
```

O parser é descendente recursivo com um token de lookahead (`current`). `parser()` chama `statement()` e, se sobrar token antes do EOF, lança `ParseException`. `consume` verifica o tipo esperado e avança; `match` tenta uma lista de tipos.

**Precedência:** `E` trata `+`/`-`, `T` trata `*`/`/` e `F` trata átomos/parênteses. Assim, `a + b * c` é parseado como `a + (b * c)`. Não há análise semântica nem avaliação; o objetivo é validar a sintaxe.

---

## 7. A Máquina de Turing em profundidade

### 7.1 Por que a Opção B

A Opção A (`L = {w#w}`) exige comparar duas metades da fita; em uma MT de uma fita, isso custa `Θ(n²)`. A Opção B é linear, usa quatro estados e cabe em uma demonstração curta. O motor é genérico: a Opção A poderia ser configurada apenas trocando a tabela.

### 7.2 A fita e o cabeçote

A fita começa com um `B` à esquerda, a entrada e um `B` à direita. O cabeçote começa em 1. Exemplo:

```
entrada:  0 0 0 1 0 0
fita:     B 0 0 0 1 0 0 B
índice:   0 1 2 3 4 5 6 7
cabeçote:   ^
```

Quando o cabeçote se move para a direita além do último índice, um `B` é acrescentado. Quando se move para a esquerda antes do índice 0, um `B` é inserido no início e o cabeçote fica em 0. `S` não altera nada.

### 7.3 A tabela da soma

| Estado | Lê | Escreve | Move | Novo | Papel |
|:---:|:---:|:---:|:---:|:---:|---|
| q0 | 0 | 0 | R | q0 | percorre o primeiro operando |
| q0 | 1 | 0 | R | q1 | converte o separador em zero |
| q1 | 0 | 0 | R | q1 | percorre o segundo operando |
| q1 | B | B | L | q2 | chegou ao fim; volta ao último zero |
| q2 | 0 | B | S | q3 | apaga o zero excedente e aceita |

### 7.4 Trace completo de `3 + 2`

```
passo  estado  lê  fita       cabeçote  transição
0      q0      0   B000100B   1         q0 --0/0,R--> q0
1      q0      0   B000100B   2         q0 --0/0,R--> q0
2      q0      0   B000100B   3         q0 --0/0,R--> q0
3      q0      1   B000100B   4         q0 --1/0,R--> q1
4      q1      0   B000000B   5         q1 --0/0,R--> q1
5      q1      0   B000000B   6         q1 --0/0,R--> q1
6      q1      B   B000000B   7         q1 --B/B,L--> q2
7      q2      0   B000000B   6         q2 --0/B,S--> q3
```

Resultado: `aceita=true`, `estadoFinal=q3`, `fitaFinal=B00000BB`, 8 passos, 5 zeros.

### 7.5 Invariantes e terminação

1. Em `q0` e `q1`, o cabeçote só se move para a direita; cada passo consome uma célula nova.
2. As únicas transições para a esquerda são `q1 → q2` (uma célula) e `q2 → q3` (nenhuma, pois é `S`).
3. A fita tem tamanho finito `n + 3`; o cabeçote não volta para células já visitadas em `q0`/`q1`.
4. O número de transições é no máximo `n + 3` para entradas válidas e `m + 2` para entradas arbitrárias de comprimento `m`.

Logo, a máquina sempre termina. O limite de 2000 passos é uma proteção para **outras** máquinas configuradas no motor, não para esta.

### 7.6 Como configurar a Opção A

A Opção A reconhece `w#w`. Uma tabela possível (didática) usa marcação de símbolos e retorno. O motor aceita qualquer tabela desde que:

- os símbolos tenham 1 caractere;
- não haja duas transições para o mesmo `(estado, símbolo)`;
- o estado final seja alcançado após consumir a fita.

Não há preset para a Opção A na interface; ela pode ser inserida manualmente na tabela ou enviada por JSON.

### 7.7 Mensagens e estados de erro

| Situação | `aceita` | `mensagem` |
|---|---|---|
| Chegou ao final | true | `Cadeia aceita no estado final 'qX' em N passo(s).` |
| Sem transição | false | `Cadeia rejeitada: nenhuma transição definida para (q, 's').` |
| Limite | false | `Execução interrompida: limite de 2000 passos atingido (possível loop infinito).` |
| Erro de validação | false | mensagem específica do controller |

### 7.8 Configuração da interface

O preset da aba MT é exatamente a máquina da soma:

```js
const TRANSICOES_PADRAO = [
  { estadoAtual: "q0", simboloLido: "0", novoEstado: "q0", simboloEscrito: "0", movimento: "R" },
  { estadoAtual: "q0", simboloLido: "1", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
  { estadoAtual: "q1", simboloLido: "0", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
  { estadoAtual: "q1", simboloLido: "B", novoEstado: "q2", simboloEscrito: "B", movimento: "L" },
  { estadoAtual: "q2", simboloLido: "0", novoEstado: "q3", simboloEscrito: "B", movimento: "S" },
];
```

A cadeia inicial é `000100`, o estado inicial é `q0` e o final é `q3`. Clicar em **Simular** reproduz o trace da Seção 7.4.

---

## 8. Linguagens formais em profundidade

### 8.1 O que o Módulo 1 cobre

O PDF pede:

- definir Σ;
- definir L;
- validar se uma cadeia pertence ao alfabeto;
- calcular Σ*, Σ+, tamanho e concatenação.

O código cobre todos esses itens e acrescenta:

- símbolos da cadeia com posição (via tokenizador);
- pertinência a L (conjunto finito ou regex);
- contagem de símbolos de Σ;
- mensagens de erro posicionadas.

### 8.2 Exemplos de Σ

| Entrada | Interpretação | Resultado |
|---|---|---|
| `a,b` | dois símbolos | `{a, b}` |
| `a, b` | dois símbolos | `{a, b}` |
| `ab` | dois símbolos | `{a, b}` |
| `a,a,b` | duplicata | `{a, b}` |
| `a, bb` | parte com 2 caracteres | erro |
| `a b` | dois símbolos | `{a, b}` |
| `a, ` | parte vazia ignorada | `{a}` |
| ` ` | vazio | erro |
| `a,1` | símbolo `1` | `{a, 1}` |

### 8.3 Exemplos de L

**Finita:** `ab, ba, abba` → `L = {ab, ba, abba}`. A cadeia `abba` pertence; `aa` não.

**Regex:** `a*b*` → aceita `""`, `a`, `aa`, `b`, `ab`, `aab`, `abb`; rejeita `ba`, `abba`, `aba`.

**Regex com alternância:** `(a|b)*abb` → cadeias sobre `{a,b}` que terminam em `abb`.

**Regex com `+` e `?`:** `a+b?` → uma ou mais `a`, opcionalmente seguidas de um `b`.

### 8.4 Enumeração de Σ*

Para Σ = `{a, b}` e `k = 2`:

```
Σ* = ["", "a", "b", "aa", "ab", "ba", "bb"]   (7 cadeias)
Σ+ = ["a", "b", "aa", "ab", "ba", "bb"]        (6 cadeias)
```

Para Σ = `{a, b, c}` e `k = 2`: `1 + 3 + 9 = 13` cadeias em Σ*. O teto de 500 é atingido, por exemplo, com `|Σ| = 2` e `k = 8` (`1+2+...+256 = 511`), que retorna erro em vez de gerar a lista.

### 8.5 Casos de borda

| Caso | Comportamento |
|---|---|
| Cadeia vazia | Válida; tamanho 0; `simbolos=[]`; mensagem “Cadeia vazia (λ) pertence a Σ e tem tamanho 0.” |
| `outraCadeia` vazia | Concatenação não é calculada (o controller só entra se não for blank) |
| `outraCadeia` com símbolo fora de Σ | Erro acrescentado à mensagem; `concatenacao=null` |
| `comprimentoMaximo` negativo | Erro de enumeração; listas vazias |
| `comprimentoMaximo` > 12 | Erro de enumeração |
| L com operador mas Σ contém operador | Erro: “Σ não pode conter os operadores...” |
| Regex inválida | Erro com a descrição do `PatternSyntaxException` |
| Cadeia inválida e L definida | `pertenceALinguagem` fica `null`; `mensagemLinguagem` não é calculada |

### 8.6 Relação com o núcleo

O Módulo 1 é a demonstração mais direta do núcleo:

- `Alfabeto` resolve Σ, pertinência, tamanho, concatenação e enumeração;
- `Tokenizador` + `RegraToken` resolvem a separação da cadeia em símbolos;
- `Linguagem` resolve a definição de L;
- `LinguagemFormal` apenas amarra os três.

Isso evita que cada módulo tenha o seu próprio `for` sobre a cadeia e mantém a posição dos símbolos consistente.

## 9. Frontend — HTML

### 9.1 Papel do HTML

O `index.html` (333 linhas) é a **única página** da aplicação. Ele não contém lógica de negócio: apenas a estrutura dos formulários, das tabelas editáveis e das áreas de resultado. Toda a interação é delegada ao `script.js`, e a aparência ao `style.css`.

O arquivo é servido pelo Spring Boot como *welcome page* (`class path resource [static/index.html]`), então abrir `http://localhost:8080/` já carrega a interface.

### 9.2 Estrutura geral

```html
<body>
  <header>
    <h1 id="tituloPagina">…</h1>
    <p class="subtitulo" id="subtituloPagina">…</p>
    <nav class="abas" role="tablist">
      <button class="aba ativa" role="tab" aria-selected="true" data-alvo="view-turing">…</button>
      … mais 5 botões …
    </nav>
  </header>

  <main>
    <div id="view-turing" class="view"> … </div>
    <div id="view-linguagem" class="view" hidden> … </div>
    <div id="view-automato" class="view" hidden> … </div>
    <div id="view-glic" class="view" hidden> … </div>
    <div id="view-ap" class="view" hidden> … </div>
    <div id="view-scanner" class="view" hidden> … </div>
  </main>

  <footer>Simulador de Modelos Computacionais</footer>
  <script src="script.js"></script>
</body>
```

Características:

- **uma aba por módulo**, com a aba da Máquina de Turing ativa por padrão;
- cada aba é um `div.view`; apenas um fica visível por vez (os demais têm `hidden`);
- cada aba tem **dois cards**: um de entrada (formulário) e um de resultado (`hidden` até a primeira análise);
- todos os campos têm `<label for="...">` associado;
- os textos de ajuda usam `<small>` e `<code>`;
- o rodapé é fixo no fluxo (não é `position: fixed`), mas o `body` usa `flex-direction: column` com `main { flex: 1 }`, o que empurra o rodapé para baixo em páginas curtas.

### 9.3 Mapa de abas e elementos

| Aba | `data-alvo` / `id` | Botão de ação | Área de resultado |
|---|---|---|---|
| Máquina de Turing | `view-turing` | `#btnSimular` | `#resultado` → `#resumo`, `#areaPassos` |
| Linguagens Formais | `view-linguagem` | `#btnAnalisarLinguagem` | `#resultadoLinguagem` → `#resumoLinguagem`, `#simbolosLinguagem`, `#fechosLinguagem` |
| Autômato Finito | `view-automato` | `#btnAnalisarAutomato` | `#resultadoAutomato` → `#resumoAutomato`, `#traceAutomato` |
| Gramática Livre de Contexto | `view-glic` | `#btnAnalisarGlic` | `#resultadoGlic` → `#resumoGlic`, `#traceGlic` |
| Autômato com Pilha | `view-ap` | `#btnAnalisarAP` | `#resultadoAP` → `#resumoAP`, `#areaPassosAP` |
| Scanner / Lexer | `view-scanner` | `#btnAnalisar` | `#resultadoScanner` → `#resumoScanner`, `#areaTokens` |

### 9.4 Formulário da Máquina de Turing

| Elemento | `id` | Tipo | Valor inicial |
|---|---|---|---|
| Cadeia de entrada | `cadeia` | `text` | `000100` |
| Estado inicial | `estadoInicial` | `text` | `q0` |
| Estado final | `estadoFinal` | `text` | `q3` |
| Tabela de transições | `tabelaTransicoes` | `table` | 5 linhas pré-carregadas via JS |
| Adicionar transição | `btnAdicionar` | `button.secundario` | — |
| Simular | `btnSimular` | `button.principal` | — |

A tabela tem as colunas **Estado atual**, **Símbolo lido**, **Novo estado**, **Símbolo escrito**, **Direção** e uma coluna vazia para o botão **Remover**. As linhas são criadas dinamicamente por `criarLinhaTransicao`, não estão no HTML.

> **Detalhe:** o `<h3>` acima da tabela diz “Transições (Autômatos)”, um resquício do escopo original só de MT. Não afeta o funcionamento, mas é um ajuste de texto recomendável.

### 9.5 Formulário de Linguagens Formais

| Elemento | `id` | Tipo | Valor inicial | Observação |
|---|---|---|---|---|
| Alfabeto Σ | `sigma` | `text` | `a,b` | aceita `ab` também |
| Cadeia | `cadeiaLinguagem` | `text` | `abba` | — |
| Concatenar com | `outraCadeia` | `text` | `ba` | opcional |
| Σ*/Σ+ até comprimento | `comprimentoMaximo` | `number` | `2` | `min=0`, `max=6` no HTML |
| Definir L | `tipoLinguagem` | `select` | vazio | opções: não definir, conjunto finito, expressão regular |
| Definição de L | `definicaoLinguagem` | `text` | vazio | lista ou regex |

O limite do HTML (`max=6`) é mais restritivo que o backend (`12`). Se o usuário enviar `12` por API, funciona; pela interface, o campo limita a 6.

### 9.6 Formulário de Autômato Finito

| Elemento | `id` | Valor inicial |
|---|---|---|
| Σ | `sigmaAutomato` | `a,b` |
| Estados Q | `estadosAutomato` | `q0,q1` |
| Estado inicial | `estadoInicialAutomato` | `q0` |
| Estados finais F | `estadosFinaisAutomato` | `q1` |
| Transições | `transicoesAutomato` (`textarea`) | `q0:a->q1` |
| Tipo | `tipoAutomato` (`select`) | `afd` (opções `afd`, `afn`) |
| Cadeia | `cadeiaAutomato` | `a` |

O texto de ajuda do `textarea` mostra o formato AFD (`q0:a->q1`) e AFN (`q0:a->q1,q2`), além de mencionar `ε`/`λ`.

### 9.7 Formulário de GLC

| Elemento | `id` | Valor inicial |
|---|---|---|
| Σ (terminais) | `sigmaGlic` | `a,b` |
| Variáveis V | `variaveisGlic` | `S` |
| Símbolo inicial S | `simboloInicialGlic` | `S` |
| Produções P | `transicoesGlic` (`textarea`) | `S -> aSb | ε` |
| Cadeia | `cadeiaGlic` | `aabb` |

### 9.8 Formulário do AP

| Elemento | `id` | Valor inicial |
|---|---|---|
| Cadeia | `cadeiaAP` | `aabb` |
| Estado inicial | `estadoInicialAP` | `q0` |
| Estados finais | `estadosFinaisAP` | `q2` |
| Símbolo inicial da pilha | `simboloInicialPilhaAP` | `Z` (`maxlength="1"`) |
| Tabela de transições | `tabelaTransicoesAP` | 5 linhas via JS |
| Adicionar transição | `btnAdicionarAP` | — |
| Simular AP | `btnAnalisarAP` | — |

A tabela do AP tem as colunas **Estado atual**, **Lê (ou ε)**, **Topo (ou ε)**, **Novo estado**, **Empilha (ou ε)** e o botão de remover.

### 9.9 Formulário do Scanner

| Elemento | `id` | Valor inicial |
|---|---|---|
| Expressão | `expressao` (`textarea`) | `total = ((a + b) * c) - 10` |
| Analisar | `btnAnalisar` | — |

O texto de ajuda documenta a gramática `S → ID = E`, `E → T ((+|-) T)*`, `T → F ((*|/) F)*` e os operadores aceitos.

### 9.10 Acessibilidade e semântica

**Pontos positivos:**

- `lang="pt-BR"`;
- `role="tablist"` no `nav` e `role="tab"` em cada botão;
- `aria-selected` atualizado por `ativarAba`;
- `<label for>` em todos os campos;
- `<table>`, `<thead>`, `<tbody>`, `<th>` usados corretamente;
- botões com `type="button"` (evitam submit acidental, já que não há `<form>`).

**Pontos a melhorar:**

- os painéis não têm `role="tabpanel"` nem `aria-controls`/`aria-labelledby`;
- não há navegação por setas entre abas (padrão WAI-ARIA de tablist);
- mensagens de erro não usam `role="alert"` nem `aria-live`, então leitores de tela não anunciam o resultado;
- o contraste do texto `#cbd5e1` sobre `#1e3a5f` é adequado, mas o rodapé cinza claro pode ficar abaixo do mínimo em telas de baixo contraste.

---

## 10. Frontend — CSS

### 10.1 Papel do CSS

O `style.css` (409 linhas) define uma identidade visual sóbria, com azul-marinho no cabeçalho, cartões brancos e cores semânticas para aceitação (verde) e rejeição (vermelho). Não há framework, pré-processador nem variáveis CSS: as cores são literais repetidos.

### 10.2 Tokens visuais

| Token | Valor | Uso |
|---|---|---|
| Fundo da página | `#f0f2f5` | `body`, aba ativa |
| Texto principal | `#1f2933` | `body` |
| Azul-marinho | `#1e3a5f` | `header`, títulos, botão principal, estado |
| Azul de foco | `#3b82f6` | `outline` de campos focados |
| Cinza-azulado | `#64748b` | legendas, rodapé, texto auxiliar |
| Borda clara | `#cbd5e1` / `#e2e8f0` | inputs, tabelas |
| Verde (aceita) | `#dcfce7` / `#15803d` | badge de aceitação |
| Vermelho (rejeita) | `#fee2e2` / `#b91c1c` | badge de rejeição, botão remover |
| Amarelo (cabeçote) | `#fef08a` / `#eab308` | célula da fita sob o cabeçote |
| Azul (topo da pilha) | `#2563eb` / `#1d4ed8` | última célula da pilha |
| Laranja (erro) | `#fff7ed` / `#fdba74` / `#9a3412` | bloco `.erro` |
| Fonte | `"Segoe UI", Tahoma, Arial, sans-serif` | texto geral |
| Fonte mono | `"Consolas", "Courier New", monospace` | inputs, tabelas técnicas, fitas, pilhas |

### 10.3 Layout

```css
body {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
}

main {
    flex: 1;
    width: 100%;
    max-width: 960px;
    margin: 0 auto;
    padding: 24px 16px;
}

.card {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.12);
    padding: 24px;
    margin-bottom: 24px;
}
```

- **largura máxima de 960 px**, centralizada;
- **cards** com sombra suave e cantos arredondados;
- **`.linha`** usa `display: flex; gap: 16px` para colocar campos lado a lado; `.campo.largo` ocupa o dobro;
- **`.acoes`** alinha os botões com `gap: 12px`.

### 10.4 Componentes

| Classe | Efeito |
|---|---|
| `.campo` | coluna `label` + input + `small` |
| `.btn` | base dos botões; `.principal` azul, `.secundario` cinza |
| `.btn-remover` | fundo vermelho-claro, texto vermelho |
| `.badge` | pílula com `border-radius: 999px`; `.aceita` verde, `.rejeitada` vermelha |
| `.fita-celulas` | `inline-flex`, `gap: 2px`, fonte mono |
| `.celula` | célula da fita com borda e fundo claro |
| `.celula.cabecote` | fundo amarelo, borda amarela, negrito |
| `.tabela-passos` | tabela de trace; `.transicao-aplicada` em mono/indigo; `.estado-atual-passo` em negrito/azul |
| `.chips` / `.chip` | cadeias de Σ*/Σ⁺ como pílulas; `.chip.lambda` em itálico |
| `.pilha-visual` | `inline-flex` com quebra; `.celula-pilha.topo` azul e branca |
| `.erro` | caixa laranja para falhas de rede/validação |
| `.abas` / `.aba` | navegação no cabeçalho; `.ativa` com fundo claro e texto azul |

### 10.5 Responsividade

```css
@media (max-width: 640px) {
    .linha { flex-direction: column; gap: 0; }
    .acoes { flex-direction: column; }
    .abas  { flex-direction: column; }
}
```

Em telas estreitas, os campos e botões empilham e as abas viram uma coluna. As tabelas **não** têm rolagem horizontal explícita: em telas muito pequenas, a tabela de passos da MT (com a fita) pode ultrapassar a largura e gerar rolagem da página. Um `overflow-x: auto` em um contêiner seria a correção típica.

### 10.6 Observações de manutenção

- não há **variáveis CSS** (`--cor-primaria` etc.), então mudar a paleta exige editar vários blocos;
- `.tabela-tokens` é reutilizada para a tabela de símbolos do Módulo 1, o que é econômico, mas acopla a semântica;
- as regras do AP foram anexadas **depois** do `@media`, então `.pilha-visual` não é afetada pela responsividade (não precisa, pois quebra linha);
- o CSS não usa `prefers-reduced-motion` porque não há animações;
- não há tema escuro.

---

## 11. Frontend — JavaScript

### 11.1 Organização

O `script.js` tem **1.063 linhas** e é organizado em blocos sequenciais, separados por comentários:

| Bloco | Linhas | Responsabilidade |
|---|---:|---|
| Constantes da MT | 1–10 | `TRANSICOES_PADRAO` |
| Tabela editável da MT | 12–98 | criar, adicionar e coletar linhas |
| Renderização da MT | 100–215 | fita, passos, resultado |
| Chamada da MT | 216–263 | `simular()` |
| Abas | 265–316 | `CONTEUDO_ABAS`, `ativarAba` |
| Scanner | 318–457 | tokens e chamada |
| Linguagens Formais | 459–678 | símbolos, Σ*, Σ⁺, L |
| Autômato Finito | 680–795 | resumo e trace |
| GLC | 796–887 | derivação |
| AP | 888–1063 | tabela, pilha e chamada |

Não há `import`/`export`, bundler, npm ou transpilação. Todas as funções vivem no escopo global e são registradas em `addEventListener`.

### 11.2 Constantes e estado

A única configuração pré-carregada é a tabela da MT:

```js
const TRANSICOES_PADRAO = [
  { estadoAtual: "q0", simboloLido: "0", novoEstado: "q0", simboloEscrito: "0", movimento: "R" },
  { estadoAtual: "q0", simboloLido: "1", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
  { estadoAtual: "q1", simboloLido: "0", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
  { estadoAtual: "q1", simboloLido: "B", novoEstado: "q2", simboloEscrito: "B", movimento: "L" },
  { estadoAtual: "q2", simboloLido: "0", novoEstado: "q3", simboloEscrito: "B", movimento: "S" },
];
```

Não há estado global mutável além das referências de DOM. Cada análise monta um payload novo a partir dos campos, envia e renderiza a resposta; não há cache nem histórico.

### 11.3 Tabela editável da MT

`criarLinhaTransicao(transicao = {})`:

1. cria um `<tr>`;
2. para cada um dos quatro campos textuais (`estadoAtual`, `simboloLido`, `novoEstado`, `simboloEscrito`), cria um `<td>` com `<input type="text">` e `placeholder`;
3. cria um `<select class="movimento">` com `R`, `L`, `S`;
4. cria um botão **Remover** que chama `tr.remove()`;
5. devolve a linha.

`adicionarLinha` insere a linha no `tbody`. As cinco linhas padrão são carregadas no *load* da página, e `#btnAdicionar` acrescenta uma linha vazia.

`coletarTransicoes` percorre todas as linhas e faz `trim` nos quatro campos. Uma linha só é enviada se **pelo menos um** dos quatro campos textuais estiver preenchido. O `select` sempre tem valor (`R` por padrão), então uma linha totalmente vazia não é enviada, mas o backend ainda valida linhas parcialmente preenchidas.

### 11.4 Renderização da fita

```js
function renderizarFita(conteudo, cabecote) {
    const container = document.createElement("span");
    container.className = "fita-celulas";
    [...conteudo].forEach((ch, i) => {
        const celula = document.createElement("span");
        celula.className = "celula" + (i === cabecote ? " cabecote" : "");
        celula.textContent = ch;
        container.appendChild(celula);
    });
    return container;
}
```

- `[...conteudo]` itera por **code points**, não por unidades UTF-16; símbolos simples (1 caractere) não têm problema;
- a célula cujo índice é igual a `cabecote` recebe a classe `cabecote`, que a pinta de amarelo;
- o conteúdo inclui os `B` de padding, pois é exatamente o `fita` devolvido pelo backend.

### 11.5 Renderização dos passos da MT

`renderizarPassos(passos, aceita)`:

- se a lista está vazia e `aceita=true`, mostra “Nenhum passo executado (a máquina já iniciou em um estado final).”;
- se está vazia e `aceita=false`, devolve um contêiner vazio (o resumo já mostra a mensagem de erro);
- caso contrário, monta uma tabela com **Passo**, **Estado atual**, **Símbolo lido**, **Transição aplicada** e **Fita (cabeçote em destaque)**;
- a transição é formatada como `q0 --0/0,R--> q0`;
- a fita é inserida por `renderizarFita(p.fita, p.cabecote)`.

O `<thead>` é montado com `innerHTML` de uma string **constante** — não há dado de usuário ali.

### 11.6 Resultado da MT

`renderizarResultado(dados)`:

1. exibe a seção `#resultado`;
2. limpa `#resumo`;
3. cria o badge `✓ Cadeia ACEITA` ou `✗ Cadeia REJEITADA`;
4. adiciona a mensagem (`Retorno`), o estado final e a fita final;
5. limpa `#areaPassos` e anexa a tabela.

O botão **Simular**:

- valida no cliente se `estadoInicial` e `estadoFinal` estão preenchidos;
- valida se há pelo menos uma transição;
- desabilita o botão e troca o texto para “Simulando...”;
- faz `fetch("/api/simular", { method: "POST", ... })`;
- se `!resposta.ok`, lança erro com o status e o corpo;
- em caso de exceção, mostra `<div class="erro">Falha ao simular: ...</div>`;
- no `finally`, reabilita o botão e restaura o texto.

### 11.7 Abas

```js
const CONTEUDO_ABAS = {
  "view-turing":    { titulo: "Simulador de Máquina de Turing", subtitulo: "…" },
  "view-linguagem": { titulo: "Linguagens Formais", subtitulo: "…" },
  "view-automato":  { titulo: "Autômato Finito", subtitulo: "…" },
  "view-glic":      { titulo: "Gramática Livre de Contexto (GLC)", subtitulo: "…" },
  "view-ap":        { titulo: "Autômato com Pilha (AP)", subtitulo: "…" },
  "view-scanner":   { titulo: "Scanner / Lexer", subtitulo: "…" },
};

function ativarAba(idAlvo) {
  document.querySelectorAll(".aba").forEach((aba) => {
    const ativa = aba.dataset.alvo === idAlvo;
    aba.classList.toggle("ativa", ativa);
    aba.setAttribute("aria-selected", String(ativa));
  });
  document.querySelectorAll(".view").forEach((view) => {
    view.hidden = view.id !== idAlvo;
  });
  const conteudo = CONTEUDO_ABAS[idAlvo];
  if (conteudo) {
    document.getElementById("tituloPagina").textContent = conteudo.titulo;
    document.getElementById("subtituloPagina").textContent = conteudo.subtitulo;
  }
}
```

O título e o subtítulo do cabeçalho mudam conforme a aba. O conteúdo dos resultados **não é apagado** ao trocar de aba: voltar para uma aba mostra o último resultado renderizado.

### 11.8 Scanner

`ROTULOS_TOKEN` traduz os tipos (`ID`, `NUM`, `ASSIGN`, …) para rótulos legíveis. `renderizarTokens` monta uma tabela com **#**, **Lexema**, **Tipo** e **Posição**; o lexema vazio (EOF) aparece como `(vazio)`.

O fluxo de `analisar()`:

- exige expressão não vazia;
- desabilita o botão;
- `POST /api/scanner/analisar` com `{ entrada }`;
- verifica `resposta.ok`;
- renderiza badge, mensagem e tokens;
- em erro, mostra o bloco `.erro`;
- restaura o botão.

### 11.9 Linguagens Formais

Funções:

| Função | Papel |
|---|---|
| `criarBloco(titulo, legenda)` | cria um bloco com `<h3>` e legenda opcional |
| `renderizarChips(cadeias)` | pílulas; cadeia vazia vira `λ` com classe `lambda` |
| `renderizarSimbolosLinguagem(simbolos)` | tabela **#**, **Símbolo**, **Posição** |
| `renderizarResultadoLinguagem(dados)` | badge de Σ, mensagem, Σ/|Σ|/tamanho, L, pertinência, símbolos, Σ*, Σ⁺ e concatenação |
| `analisarLinguagem()` | monta o payload e chama a API |

Detalhes:

- `comprimentoMaximo` vazio vira `null`; o backend aplica o padrão 3;
- `tipoLinguagem` vazio vira `null`;
- `linguagem` é enviada mesmo vazia; o backend só a processa se não for blank;
- a concatenação é exibida com o valor atual de `outraCadeia.value`, não com o valor que o backend usou — se o usuário alterar o campo depois da resposta, a legenda pode ficar inconsistente com o resultado até a próxima análise;
- `pertenceALinguagem` usa `!== null && !== undefined`, então `false` é renderizado corretamente.

### 11.10 Autômato Finito

`renderizarResultadoAutomato(dados, cadeiaTestada)`:

- badge de aceitação;
- **Cadeia testada** (mostra `λ (vazia)` se vazia);
- **Resultado** (mensagem);
- **Definição** (`resumoAutomato`);
- tabela de trace: divide `dados.trace` por `\n`, remove linhas vazias e remove o prefixo `Passo N:` com `replace(/^Passo \d+:\s*/, "")`, deixando só a descrição da transição.

O payload envia `afn: document.getElementById("tipoAutomato").value === "afn"`. A validação no cliente exige Σ, Q, q0 e transições.

### 11.11 GLC

`renderizarResultadoGlic(dados)`:

- badge `✓ Cadeia ACEITA` / `✗ Cadeia REJEITADA`;
- mensagem;
- resumo da gramática;
- `<pre>` com `white-space: pre-wrap` contendo o trace completo (a derivação ou o motivo da rejeição).

O `<pre>` preserva as setas `⇒` e o alinhamento do trace, e `pre-wrap` evita corte horizontal.

### 11.12 Autômato com Pilha

O bloco do AP é o mais artesanal:

- `TRANSICOES_AP_PADRAO` contém as cinco transições de `aⁿbⁿ`;
- `adicionarLinhaTransicaoAP` cria a linha com `innerHTML` de um template e conecta o botão de remover;
- `coletarTransicoesAP` faz `trim` e inclui a linha se qualquer um dos cinco campos estiver preenchido;
- `renderizarPilhaVisual` cria um `span` por símbolo; o **último** índice recebe a classe `topo` e o título “Topo da pilha”;
- `renderizarResultadoAP` monta o badge, a mensagem, o estado final e uma tabela com **Passo**, **Estado**, **Leitura**, **Restante**, **Transição**, **Operação na pilha** e **Pilha (base → topo)**;
- o handler do botão **Simular AP** monta `estadosFinais` dividindo por vírgula, envia o payload e renderiza;
- **não há verificação de `resp.ok`** nesse handler: um erro HTTP com corpo JSON inesperado pode cair no `catch` e mostrar “Erro ao comunicar com o servidor”.

O passo 0 do AP tem `simboloLido = "-"`, `transicao = "Início"` e `operacaoPilha = "Empilhou Z"`. A tabela exibe esses valores como vieram do backend.

### 11.13 Padrão de chamada e tratamento de erro

Todos os módulos seguem o mesmo esqueleto:

```js
async function analisarX() {
  const payload = { /* campos */ };
  if (/* validação mínima */) { alert("…"); return; }

  botao.disabled = true;
  botao.textContent = "Analisando...";

  try {
    const resposta = await fetch("/api/x/analisar", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    if (!resposta.ok) throw new Error("Erro HTTP " + resposta.status + " — " + (await resposta.text()));
    renderizarResultadoX(await resposta.json());
  } catch (erro) {
    /* mostra .erro */
  } finally {
    botao.disabled = false;
    botao.textContent = "Analisar";
  }
}
```

Vantagens: feedback imediato, prevenção de duplo clique e restauração do botão. Limitações: o texto do botão é restaurado para um valor fixo (“Analisar”), o que funciona porque cada botão só tem esse rótulo; não há timeout nem cancelamento de requisição.

### 11.14 Validação no cliente × no servidor

| Módulo | Validação no cliente | Validação no servidor |
|---|---|---|
| MT | estados inicial/final e ≥ 1 transição | tudo o mais (campos, 1 caractere, R/L/S, duplicata) |
| Linguagem | nenhuma | Σ, cadeia, L, limites |
| Autômato | Σ, Q, q0, transições | formato, símbolos, destinos, definição |
| GLC | Σ, V, S, produções | formato, V ∩ Σ, produções, cadeia |
| AP | nenhuma | estado inicial, finais, Z0, transições, duplicatas |
| Scanner | expressão não vazia | lexer + parser |

A regra é: **o cliente evita idas inúteis; o servidor é a fonte da verdade**. Nenhuma validação crítica depende só do JavaScript.

### 11.15 Segurança e qualidade

**Uso de `innerHTML`:**

| Local | Conteúdo | Risco |
|---|---|---|
| `renderizarPassos` (thead) | string constante | nenhum |
| `renderizarTokens` (thead) | string constante | nenhum |
| `renderizarResultadoLinguagem` | `dados.alfabeto`, `quantidadeSimbolos`, `tamanhoCadeia` | baixo: derivados de Σ digitado |
| `renderizarResultadoAP` | `p.passo`, `p.estadoAtual`, `p.cadeiaRestante`, `p.transicao`, `p.operacaoPilha` | **médio**: `transicao` contém campos digitados pelo usuário |
| `adicionarLinhaTransicaoAP` | valores padrão estáticos | nenhum |

Como a aplicação é local e acadêmica, o risco é aceitável, mas a correção é trocar as interpolações por `textContent`/`createElement`. O restante do código já usa essa abordagem na maioria dos pontos.

**Outros pontos:**

- funções e variáveis globais podem colidir se o arquivo crescer; módulos ES ou um IIFE resolveriam;
- a tabela do AP usa template string com `innerHTML`, diferente do padrão `createElement` usado na MT — inconsistência de estilo;
- não há testes de frontend (nem manuais automatizados);
- não há `loading` visual além do texto do botão;
- não há tratamento de resposta JSON inválida (um `resposta.json()` que falha cai no `catch` e mostra a mensagem genérica).

---

## 12. Diagramas de funcionamento

### 12.1 Máquina de Turing da soma unária

```mermaid
stateDiagram-v2
    [*] --> q0
    q0 --> q0: 0 / 0, R
    q0 --> q1: 1 / 0, R
    q1 --> q1: 0 / 0, R
    q1 --> q2: B / B, L
    q2 --> q3: 0 / B, S
    q3 --> [*]
```

Estados:

- `q0`: percorre o primeiro operando; ao encontrar `1`, converte para `0` e vai para `q1`;
- `q1`: percorre o segundo operando; ao encontrar `B`, vai para `q2` e recua;
- `q2`: apaga o último `0` e vai para `q3` (final);
- `q3`: estado final; a execução para.

### 12.2 Fluxo de execução da MT

```mermaid
flowchart TD
    A["Início: fita = B + entrada + B<br/>cabeçote = 1<br/>passo = 0"] --> B{"estadoAtual ∈ F?"}
    B -- "sim" --> C["aceita = true<br/>mensagem de aceitação"]
    C --> Z["Fim"]
    B -- "não" --> D{"passo ≥ 2000?"}
    D -- "sim" --> E["aceita = false<br/>mensagem de limite"]
    E --> Z
    D -- "não" --> F["lê símbolo sob o cabeçote"]
    F --> G{"existe transição<br/>(estado, símbolo)?"}
    G -- "não" --> H["aceita = false<br/>mensagem de rejeição"]
    H --> Z
    G -- "sim" --> I["registra Passo<br/>(estado, símbolo, fita, cabeçote)"]
    I --> J["escreve símbolo<br/>move cabeçote<br/>atualiza estado"]
    J --> K["passo++"]
    K --> B
```

O ponto sutil é a ordem: o passo é registrado **antes** da escrita e do movimento, então cada linha da tabela mostra o estado da fita no **início** daquele passo.

### 12.3 Autômato com Pilha para `L = {aⁿbⁿ | n ≥ 1}`

```mermaid
stateDiagram-v2
    [*] --> q0
    q0 --> q0: a, Z / AZ
    q0 --> q0: a, A / AA
    q0 --> q1: b, A / ε
    q1 --> q1: b, A / ε
    q1 --> q2: ε, Z / Z
    q2 --> [*]
```

- `q0` empilha um `A` para cada `a`;
- a primeira leitura de `b` muda para `q1` e desempilha um `A`;
- `q1` desempilha um `A` por `b`;
- ao terminar a entrada, a transição ε consome o `Z` restante e vai para `q2` (final);
- a aceitação é por estado final, sem exigir pilha vazia.

### 12.4 Fluxo de simulação do AP

```mermaid
flowchart TD
    A["Início: pilha = [Z0]<br/>estado = q0<br/>pos = 0<br/>passo = 0"] --> B{"pos = |cadeia| e<br/>estado ∈ F?"}
    B -- "sim" --> C["aceita = true<br/>Fim"]
    B -- "não" --> D{"passo ≥ 2000?"}
    D -- "sim" --> E["aceita = false<br/>limite de passos"]
    E --> Z["Fim"]
    D -- "não" --> F["entrada = cadeia[pos] ou ε<br/>topo = pilha.topo()"]
    F --> G["busca transição:<br/>(estado, entrada, topo)<br/>(estado, entrada, ε)<br/>(estado, ε, topo)<br/>(estado, ε, ε)"]
    G --> H{"encontrou?"}
    H -- "não" --> I["aceita = false<br/>sem transição"]
    I --> Z
    H -- "sim" --> J["consome entrada se leitura ≠ ε<br/>desempilha se topo ≠ ε<br/>empilha símbolos (esquerda no topo)"]
    J --> K["atualiza estado<br/>passo++<br/>registra Passo"]
    K --> B
```

### 12.5 Simulação de AFN por conjuntos

```mermaid
flowchart TD
    A["corrente = ε-fecho({q0})"] --> B{"restam símbolos?"}
    B -- "não" --> C{"corrente ∩ F ≠ ∅?"}
    C -- "sim" --> D["aceita"]
    C -- "não" --> E["rejeita"]
    B -- "sim" --> F["s = próximo símbolo"]
    F --> G["alcancados = ∅"]
    G --> H["para cada estado de corrente:<br/>alcancados ∪= δ(estado, s)"]
    H --> I["corrente = ε-fecho(alcancados)"]
    I --> J{"corrente = ∅?"}
    J -- "sim" --> E
    J -- "não" --> B
```

O AFD é o caso particular em que `corrente` tem sempre um estado e não há ε.

### 12.6 Busca da GLC

```mermaid
flowchart TD
    A["fila = [(S, [])]<br/>visitados = {S}"] --> B{"fila vazia ou<br/>explorados ≥ 25000?"}
    B -- "sim" --> C["rejeita<br/>(sem derivação ou limite)"]
    B -- "não" --> D["remove (forma, passos)"]
    D --> E{"forma tem não-terminal?"}
    E -- "não" --> F{"forma = w?"}
    F -- "sim" --> G["aceita<br/>trace"]
    F -- "não" --> B
    E -- "sim" --> H["prefixo terminal é prefixo de w?<br/>sufixo terminal é sufixo de w?<br/>terminais ≤ |w|?"]
    H -- "não" --> B
    H -- "sim" --> I["expande o não-terminal<br/>mais à esquerda"]
    I --> J["para cada produção:<br/>nova = prefixo + rhs + sufixo"]
    J --> K{"|nova| ≤ max(2|w|+4, 14)<br/>e nova ∉ visitados?"}
    K -- "não" --> B
    K -- "sim" --> L["visitados.add(nova)<br/>fila.add((nova, passos+1))"]
    L --> B
```

### 12.7 Sequência de uma análise (visão geral)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant JS as script.js
    participant C as Controller
    participant D as Modelo
    participant N as Núcleo

    U->>JS: clica em Analisar/Simular
    JS->>JS: monta payload e valida o mínimo
    JS->>C: POST /api/... (JSON)
    C->>C: valida DTO e converte
    C->>D: cria o modelo
    D->>N: usa Alfabeto/Tokenizador (se aplicável)
    D->>D: executa e registra trace
    D-->>C: resultado
    C-->>JS: JSON (HTTP 200)
    JS->>JS: renderiza badge, resumo e tabela
    JS-->>U: feedback visual
```

### 12.8 Mapa de operações por módulo

```mermaid
flowchart LR
    subgraph M1["Módulo 1 — Linguagens"]
        A1["Σ"] --> A2["validar cadeia"]
        A2 --> A3["símbolos"]
        A2 --> A4["Σ* / Σ+"]
        A2 --> A5["concatenação"]
        A2 --> A6["L (finita/regex)"]
    end

    subgraph M2["Módulo 2 — Autômato Finito"]
        B1["Q, Σ, q0, F, δ"] --> B2{"AFD ou AFN?"}
        B2 --> B3["AFD: um estado por passo"]
        B2 --> B4["AFN: conjunto + ε-fecho"]
        B3 --> B5["aceita/rejeita + trace"]
        B4 --> B5
    end

    subgraph M3["Módulo 3 — GLC"]
        C1["V, Σ, P, S"] --> C2["BFS mais à esquerda"]
        C2 --> C3["derivação ou rejeição"]
    end

    subgraph M4["Módulo 4 — AP"]
        D1["δ, Z0, F"] --> D2["pilha + entrada"]
        D2 --> D3["passos + pilha final"]
    end

    subgraph M5["Módulo 5 — MT"]
        E1["δ, fita, q0, F"] --> E2["passos + fita final"]
    end
```

---

## 13. Complexidade computacional

### 13.1 Modelo de custo

Adota-se o modelo clássico:

- **tempo** = número de transições aplicadas, símbolos lidos ou regras aplicadas;
- **espaço** = número de células da fita, estados do conjunto, símbolos da pilha ou formas sentenciais mantidas.

Notação:

- `n` = comprimento da cadeia de entrada;
- `|Σ|` = quantidade de símbolos do alfabeto;
- `|Q|` = quantidade de estados;
- `|δ|` = quantidade de transições;
- `h` = altura máxima da pilha;
- `b` = fator de ramificação da gramática;
- `d` = profundidade da derivação.

### 13.2 Módulo 1 — Linguagens formais

| Operação | Tempo | Espaço extra |
|---|---|---|
| `Alfabeto.de` | `O(m)` no texto de Σ | `O(|Σ|)` |
| `pertence(char)` | `O(1)` esperado | `O(1)` |
| `validarCadeia` | `O(n)` | `O(1)` |
| `tamanho` | `O(1)` | `O(1)` |
| `concatenar` | `O(n + m)` | `O(n + m)` |
| `estrela(k)` / `mais(k)` | `O(k · |Σ|^k)` | `O(k · |Σ|^k)` |
| `Linguagem` finita | `O(n)` por consulta | `O(total de caracteres)` |
| `Linguagem` regex | `O(n)` por consulta (motor do `java.util.regex`) | `O(n)` no pior caso |

**Melhor, médio e pior caso da validação:**

| Caso | Entrada | Custo |
|---|---|---|
| Melhor | primeiro caractere fora de Σ | `Ω(1)` |
| Médio | erro em posição aleatória | `Θ(n)` esperado |
| Pior | todos os caracteres válidos | `Θ(n)` |

**Enumeração:** o custo é dominado pelo tamanho da saída. Para `|Σ| = 2` e `k = 8`, o total é `1 + 2 + 4 + … + 256 = 511`, acima do teto de 500 — o código falha antes de gerar. Para `|Σ| = 3` e `k = 2`, são 13 cadeias. O teto de 500 e o limite `k ≤ 12` mantêm a resposta previsível.

### 13.3 Módulo 2 — Autômato finito

| Algoritmo | Tempo | Espaço |
|---|---|---|
| Validação da definição | `O(|δ|)` | `O(1)` |
| AFD | `Θ(n)` | `O(|Q| + |δ|)` |
| AFN | `O(n · (|Q| + |δ|))` | `O(|Q| + |δ|)` |
| ε-fecho | `O(|Q| + |δ|)` | `O(|Q|)` |

**AFD:**

- melhor caso: `Ω(1)` — cadeia vazia com `q0 ∈ F`, ou transição indefinida no primeiro símbolo;
- caso médio: `Θ(n)`;
- pior caso: `Θ(n)` — todos os símbolos consumidos.

**AFN:**

- melhor caso: `Ω(1)` — cadeia vazia cujo ε-fecho de `q0` contém um estado final;
- pior caso: `O(n · (|Q| + |δ|))` — em cada símbolo, percorre o conjunto corrente e calcula o ε-fecho;
- espaço: `O(|Q|)` para o conjunto corrente e o fecho.

O ε-fecho é BFS com conjunto de visitados; termina mesmo com ciclos ε.

### 13.4 Módulo 3 — GLC

A busca é BFS sobre formas sentenciais. No pior caso:

$$
T(n) = O(b^d)
$$

porque cada forma pode gerar até `b` novas formas e a profundidade é `d`. As podas reduzem o caso médio, mas não alteram o pior caso.

| Aspecto | Valor |
|---|---|
| Tempo (pior) | `O(b^d)` |
| Tempo (caso típico `S → aSb \| ε`) | `Θ(n)` — `n` expansões e uma ε |
| Espaço | `O(F)` onde `F` é o número de formas visitadas |
| Limite de formas | 25.000 |
| Limite de comprimento | `max(2n + 4, 14)` |

**Melhor caso:** `S → ε` e cadeia vazia → `Ω(1)`.
**Pior caso:** gramática ambígua/com muitas produções e cadeia longa → exponencial, cortado pelo teto.
**Caso médio:** depende da gramática; para gramáticas didáticas, as podas de prefixo/sufixo eliminam a maior parte da ramificação.

### 13.5 Módulo 4 — AP

| Aspecto | Valor |
|---|---|
| Tempo (AP determinístico) | `O(n + h)` |
| Tempo (pior caso com ε) | `O(MAX_PASSOS) = O(2000)` |
| Espaço | `O(h + n)` (pilha + trace) |
| Busca de transição | `O(1)` esperado (até 4 consultas de mapa) |

Para `L = {aⁿbⁿ | n ≥ 1}`:

- `n` leituras de `a` empilham `n` símbolos;
- `n` leituras de `b` desempilham;
- uma transição ε final;
- total `2n + 1` transições e `n + 1` símbolos na pilha no pico.

Logo `T(n) = Θ(n)` e `S(n) = Θ(n)`.

**Melhor caso:** cadeia vazia e `q0 ∈ F` → `Ω(1)`.
**Pior caso:** laço ε → limitado a 2.000 passos.
**Caso médio:** linear para a linguagem didática.

### 13.6 Módulo 5 — MT da soma unária

Para uma entrada válida `0ᵃ1 0ᵇ`, com `n = a + b`:

| Trecho | Passos |
|---|---:|
| `q0` percorre `a` zeros | `a` |
| `q0` converte o separador `1` | `1` |
| `q1` percorre `b` zeros | `b` |
| `q1` lê `B` e vai para `q2` | `1` |
| `q2` apaga o último zero e vai para `q3` | `1` |
| **Total** | **a + b + 3 = n + 3** |

Portanto:

$$
T(n) = n + 3 = \Theta(n)
$$

Como o custo é exatamente `n + 3` para toda entrada válida, melhor = médio = pior caso.

**Espaço:** a fita começa com `n + 3` células (`n + 1` da entrada + 2 paddings). A máquina não cresce a fita nessa configuração; o zero apagado vira `B`, não é removido. Logo `S(n) = Θ(n)`.

**Entradas arbitrárias de comprimento `m`:**

| Situação | Passos |
|---|---:|
| primeiro símbolo inválido | 0 |
| só zeros (sem `1`) | `m` (para em `q0` diante de `B`) |
| dois separadores | até o segundo `1` |
| válida | `≤ m + 2` |

Assim `T(m) ≤ m + 2 = O(m)`, com melhor caso `Ω(1)`.

### 13.7 Scanner/Lexer

| Fase | Tempo | Espaço |
|---|---|---|
| Lexer | `Θ(n)` | `Θ(t)` tokens |
| Parser | `Θ(t)` | `O(profundidade de parênteses)` |

O lexer lê cada caractere uma vez; o parser consome cada token uma vez. A gramática é LL(1) simples, sem retrocesso.

### 13.8 Quadro comparativo

| Módulo | Melhor caso | Caso médio | Pior caso | Espaço |
|---|---|---|---|---|
| 1 — Linguagens | `Ω(1)` (erro no 1º símbolo) | `Θ(n)` | `O(k·|Σ|^k)` na enumeração | `O(k·|Σ|^k)` |
| 2 — AFD | `Ω(1)` | `Θ(n)` | `Θ(n)` | `O(|Q|+|δ|)` |
| 2 — AFN | `Ω(1)` | `O(n·|Q|)` | `O(n·(|Q|+|δ|))` | `O(|Q|+|δ|)` |
| 3 — GLC | `Ω(1)` (`S → ε`) | depende da gramática | `O(b^d)` | `O(F)` |
| 4 — AP | `Ω(1)` | `Θ(n)` | `O(2000)` | `O(h+n)` |
| 5 — MT | `Θ(n)` (válida) | `Θ(n)` | `O(m)` | `O(n)` |
| Extra — Scanner | `Θ(n)` | `Θ(n)` | `Θ(n)` | `Θ(t)` |

### 13.9 Terminação

| Modelo | Argumento |
|---|---|
| MT da soma | o cabeçote só avança em `q0`/`q1`; as únicas idas à esquerda são `q1→q2` e `q2→q3`; a fita é finita |
| MT genérica | limite de 2.000 passos |
| AP | limite de 2.000 passos; para `aⁿbⁿ`, linear |
| GLC | conjunto de visitados + teto de 25.000 formas |
| AFD | a cadeia é finita; uma consulta por símbolo |
| AFN | a cadeia é finita; o ε-fecho usa visitados e termina |
| Scanner | o cursor só avança; o parser consome tokens |

## 14. Validação com resultados reais

### 14.1 Metodologia

Os resultados abaixo foram obtidos com a aplicação em execução (`.\gradlew.bat bootRun`, porta 8080) e requisições `curl.exe` com corpos JSON gravados em **UTF-8**:

```powershell
curl.exe -s -X POST http://localhost:8080/api/simular `
  -H "Content-Type: application/json" `
  --data-binary "@mt-base.json"
```

> **Cuidado com PowerShell 5.1:** `Invoke-RestMethod` e `Get-Content` sem `-Encoding UTF8` podem interpretar `ε`, `λ` e `Σ` como ANSI, corrompendo o corpo ou a leitura. Foi exatamente o que aconteceu em um teste inicial: o `ε` virou dois caracteres e o AP respondeu “símbolo lido deve ter 1 caractere ou ε”. Use `curl.exe` com arquivo UTF-8 ou `-Encoding UTF8` na leitura.

### 14.2 Máquina de Turing — matriz de casos

Tabela da soma unária (5 transições), estado inicial `q0`, final `q3`:

| Cadeia | Interpretação | `aceita` | `estadoFinal` | `fitaFinal` | `passos` |
|---|---|:---:|:---:|---|:---:|
| `000100` | 3 + 2 | ✅ | `q3` | `B00000BB` | 8 |
| `0001000` | 3 + 3 | ✅ | `q3` | `B000000BB` | 9 |
| `00100` | 2 + 2 | ✅ | `q3` | `B0000BB` | 7 |
| `0001` | 3 + 0 | ✅ | `q3` | `B000BB` | 6 |
| `100` | 0 + 2 | ✅ | `q3` | `B00BB` | 5 |
| `1` | 0 + 0 | ✅ | `q3` | `BBB` | 3 |
| `000000` | sem separador | ❌ | `q0` | `B000000B` | 6 |
| `01010` | dois separadores | ❌ | `q1` | `B00010B` | 3 |
| `0` | um operando só | ❌ | `q0` | `B0B` | 1 |
| `x` | símbolo fora de `{0,1}` | ❌ | `q0` | `BxB` | 0 |
| _(vazia)_ | — | ❌ | `q0` | `BB` | 0 |

Casos especiais:

| Configuração | Resultado |
|---|---|
| `estadoInicial = q3` (já final) | `aceita=true`, 0 passos, fita `B000100B`, mensagem “Cadeia aceita no estado final 'q3' em 0 passo(s).” |
| `estadoFinal = "q2, q3"` | aceita em `q2` com 7 passos e fita `B000000B` (para assim que entra em um final) |
| laço `q0:0→0,R` + `q0:B→B,R`, final `q9` | rejeita após **2.000 passos**, fita com 2.002 células, mensagem “Execução interrompida: limite de 2000 passos atingido (possível loop infinito).” |

**Conferência da fórmula `n + 3`:** para `000100`, `n = 3 + 2 = 5` → 8 passos; para `00100`, `n = 4` → 7; para `1`, `n = 0` → 3. Todos os casos válidos batem.

**Leitura do resultado:** contar apenas os `0` da `fitaFinal`, ignorando o `B` de padding. `B00000BB` → 5 zeros = 3 + 2.

### 14.3 Módulo 1 — Linguagens formais

| Cenário | Resultado |
|---|---|
| Σ = `{a,b}`, cadeia `abba`, L = `a*b*` | `valida=true`; `pertenceALinguagem=false`; `concatenacao=abbaba`; Σ* com 7 cadeias; Σ⁺ com 6 |
| L finita = `{ab, ba, abba}`, cadeia `abba` | `pertenceALinguagem=true`; mensagem “A cadeia pertence a L.” |
| cadeia `abca` | `valida=false`; “Símbolo 'c' na posição 2 não pertence a Σ = {a, b}.”; `simbolos=[]`; `pertenceALinguagem=null` |
| cadeia vazia, `outraCadeia` vazia | `valida=true`; “Cadeia vazia (λ) pertence a Σ e tem tamanho 0.”; `simbolos=[]`; `concatenacao=null` |
| `comprimentoMaximo=8` com Σ = `{a,b}` | `sigmaEstrela=[]`, `sigmaMais=[]`; “Σ* até o comprimento 8 teria mais de 500 cadeias. Reduza o comprimento máximo.” |
| `comprimentoMaximo=13` | listas vazias; “O comprimento máximo deve estar entre 0 e 12.” |

Resposta real (trecho) para o primeiro cenário:

```json
{
  "valida": true,
  "mensagem": "Cadeia válida para Σ.",
  "alfabeto": "{a, b}",
  "quantidadeSimbolos": 2,
  "cadeia": "abba",
  "tamanhoCadeia": 4,
  "simbolos": [
    { "classe": "SIMBOLO", "lexema": "a", "posicao": 0 },
    { "classe": "SIMBOLO", "lexema": "b", "posicao": 1 },
    { "classe": "SIMBOLO", "lexema": "b", "posicao": 2 },
    { "classe": "SIMBOLO", "lexema": "a", "posicao": 3 }
  ],
  "sigmaEstrela": ["", "a", "b", "aa", "ab", "ba", "bb"],
  "sigmaMais": ["a", "b", "aa", "ab", "ba", "bb"],
  "comprimentoMaximo": 2,
  "concatenacao": "abbaba",
  "definicaoLinguagem": "L = { w ∈ Σ* | w casa com \"a*b*\" }",
  "pertenceALinguagem": false,
  "mensagemLinguagem": "A cadeia não pertence a L."
}
```

### 14.4 Módulo 2 — Autômato finito

| Cenário | `aceita` | Destaque |
|---|:---:|---|
| AFD `q0:a→q1`, `q1:b→q2`, F=`{q2}`, cadeia `ab` | ✅ | trace: `Início: estado = q0`, `Passo 1: δ(q0, a) = q1`, `Passo 2: δ(q1, b) = q2` |
| AFD idem, cadeia `aa` | ❌ | “Transição indefinida: δ(q1, a).”; trace termina com `δ(q1, a) = ∅ (indefinida)` |
| AFD com F=`{q0}` e cadeia vazia | ✅ | 0 passos; trace só com “Início: estado = q0” |
| AFN `q0:a→q0,q1`, `q1:b→q2`, `q0:ε→q2`, cadeia `aab` | ✅ | trace com ε-fecho `[q0, q2]` e três passos |
| AFN `q0:a→q0`, F=`{q1}`, cadeia `b` | ❌ | “Nenhuma transição possível para o símbolo 'b' a partir de [q0].”; trace `[q0] --(b)--> ∅` |

Resposta real do AFN:

```json
{
  "aceita": true,
  "mensagem": "Cadeia aceita (conjunto final [q2] contém estado de aceitação).",
  "trace": "Início (ε-fecho): [q0, q2]\nPasso 1: [q0, q2] --(a)--> [q0, q1, q2]\nPasso 2: [q0, q1, q2] --(a)--> [q0, q1, q2]\nPasso 3: [q0, q1, q2] --(b)--> [q2]\n",
  "resumoAutomato": "Autômato AFN | Σ={a, b} | Q={q0, q1, q2} | q0=q0 | F={q2}",
  "alfabeto": "{a, b}"
}
```

### 14.5 Módulo 3 — GLC

| Gramática | Cadeia | `pertence` | Trace |
|---|---|:---:|---|
| `S -> aSb \| ε` | `aaabbb` | ✅ | 4 passos: 3 × `S → aSb` + 1 × `S → ε` |
| `S -> aSb \| ε` | vazia | ✅ | 1 passo: `S ⇒ ε` |
| `S -> AB; A -> a; B -> b` | `ab` | ✅ | 3 passos: `S ⇒ AB ⇒ aB ⇒ ab` |
| `S -> aSb \| ε` | `aab` | ❌ | “Não existe derivação mais à esquerda a partir de S para \"aab\".” + “Formas sentenciais exploradas: 5” |

Resposta real de `aaabbb`:

```json
{
  "pertence": true,
  "mensagem": "Cadeia \"aaabbb\" aceita pela GLC.",
  "trace": "Forma inicial: S\nPasso 1: S ⇒ aSb   [regra: S -> aSb]\nPasso 2: aSb ⇒ aaSbb   [regra: S -> aSb]\nPasso 3: aaSbb ⇒ aaaSbbb   [regra: S -> aSb]\nPasso 4: aaaSbbb ⇒ aaabbb   [regra: S -> ε]\nDerivação concluída em 4 passo(s) para \"aaabbb\".",
  "resumoGramatica": "GLC Σ={a, b} V=[S] S=S P={S -> aSb | ε}",
  "alfabeto": "{a, b}"
}
```

### 14.6 Módulo 4 — AP

AP pré-carregado para `L = {aⁿbⁿ | n ≥ 1}`:

| Cadeia | `aceita` | `estadoFinal` | `pilhaFinal` | Transições | Linhas do trace |
|---|:---:|:---:|---|:---:|:---:|
| `aabb` | ✅ | `q2` | `["Z"]` | 5 | 6 |
| `aaabbb` | ✅ | `q2` | `["Z"]` | 7 | 8 |
| `ab` | ✅ | `q2` | `["Z"]` | 3 | 4 |
| `aab` | ❌ | `q1` | `["Z","A"]` | 3 | 4 |
| _(vazia)_ | ❌ | `q0` | `["Z"]` | 0 | 1 |

Mensagens reais:

- aceitação: `Cadeia aceita em 5 passo(s).` — o número é de **transições**, não de linhas do trace;
- rejeição de `aab`: `Cadeia consumida no estado 'q1' (não é final) com topo 'A', sem transição ε aplicável.`;
- cadeia vazia: `Cadeia consumida no estado 'q0' (não é final) com topo 'Z', sem transição ε aplicável.`.

Trace real de `aabb`:

| Passo | Estado | Leitura | Restante | Transição | Operação | Pilha |
|:---:|:---:|:---:|---|---|---|---|
| 0 | `q0` | `-` | `aabb` | Início | Empilhou `Z` | `[Z]` |
| 1 | `q0` | `a` | `abb` | `δ(q0, a, Z) → (q0, AZ)` | Desempilhou `Z`; Empilhou `AZ` | `[Z, A]` |
| 2 | `q0` | `a` | `bb` | `δ(q0, a, A) → (q0, AA)` | Desempilhou `A`; Empilhou `AA` | `[Z, A, A]` |
| 3 | `q1` | `b` | `b` | `δ(q0, b, A) → (q1, ε)` | Desempilhou `A` | `[Z, A]` |
| 4 | `q1` | `b` | `ε` | `δ(q1, b, A) → (q1, ε)` | Desempilhou `A` | `[Z]` |
| 5 | `q2` | `ε` | `ε` | `δ(q1, ε, Z) → (q2, Z)` | Desempilhou `Z`; Empilhou `Z` | `[Z]` |

**Conferência da fórmula `2n + 1`:** `aabb` (`n=2`) → 5 transições; `aaabbb` (`n=3`) → 7. O trace tem sempre uma linha inicial a mais.

### 14.7 Scanner/Lexer

| Entrada | `valida` | Resultado |
|---|:---:|---|
| `total = ((a + b) * c) - 10` | ✅ | 14 tokens, de `ID(total)` a `EOF` |
| `total = ((a + b) * c) - ` | ❌ | “Era esperado número, identificador ou '(' na posição 24”; 13 tokens (incluindo `EOF`) |
| `total = a $ b` | ❌ | “Caracter invalido: $ na posição 10”; `tokens=[]` |
| vazia | ❌ | “Informe uma expressão para analisar.”; `tokens=[]` |

Tokens reais da expressão válida:

```json
[
  { "type": "ID", "lexeme": "total", "position": 0 },
  { "type": "ASSIGN", "lexeme": "=", "position": 6 },
  { "type": "LPAREN", "lexeme": "(", "position": 8 },
  { "type": "LPAREN", "lexeme": "(", "position": 9 },
  { "type": "ID", "lexeme": "a", "position": 10 },
  { "type": "PLUS", "lexeme": "+", "position": 12 },
  { "type": "ID", "lexeme": "b", "position": 14 },
  { "type": "RPAREN", "lexeme": ")", "position": 15 },
  { "type": "MULTIPLY", "lexeme": "*", "position": 17 },
  { "type": "ID", "lexeme": "c", "position": 19 },
  { "type": "RPAREN", "lexeme": ")", "position": 20 },
  { "type": "MINUS", "lexeme": "-", "position": 22 },
  { "type": "NUM", "lexeme": "10", "position": 24 },
  { "type": "EOF", "lexeme": "", "position": 26 }
]
```

### 14.8 Conferência entre teoria e medição

| Modelo | Previsão | Medição |
|---|---|---|
| MT da soma | `n + 3` passos | 8, 9, 7, 6, 5, 3 para `n = 5, 6, 4, 3, 2, 0` |
| AP `aⁿbⁿ` | `2n + 1` transições | 5 para `n=2`, 7 para `n=3` |
| AFN | uma linha de trace por símbolo + inicial | `aab` → 4 linhas |
| GLC `S → aSb \| ε` | `n + 1` regras | `aaabbb` → 4 regras |
| Σ* com `k=2` e `|Σ|=2` | `1+2+4 = 7` | 7 cadeias |
| Σ⁺ com `k=2` e `|Σ|=2` | `2+4 = 6` | 6 cadeias |
| Limite de Σ* | > 500 → erro | `k=8` com `|Σ|=2` → erro |

### 14.9 Resumo da validação

| Módulo | Casos testados | Situação |
|---|---|---|
| 1 — Linguagens | válida, inválida, vazia, finita, regex, limites | ✅ |
| 2 — AFD/AFN | aceitação, rejeição, cadeia vazia, ε-fecho | ✅ |
| 3 — GLC | aceitação, rejeição, vazia, múltiplas variáveis | ✅ |
| 4 — AP | `aabb`, `aaabbb`, `ab`, `aab`, vazia | ✅ |
| 5 — MT | 6 somas válidas, 5 rejeições, já-final, multifinal, loop | ✅ |
| Extra — Scanner | válida, erro sintático, caractere inválido, vazia | ✅ |

---

## 15. Build, testes e execução

### 15.1 Requisitos

| Item | Versão | Observação |
|---|---|---|
| JDK | 21 | `gradle.properties` fixa `C:\Users\atila\.jdks\ms-21.0.12.1` |
| Gradle | 8.7 (wrapper) | **não usar 9.x** com Spring Boot 3.2.5 |
| Spring Boot | 3.2.5 | `build.gradle` |
| Navegador | qualquer moderno | precisa de `fetch` e ES6+ |

O caminho do JDK está hardcoded em `gradle.properties`. Em outra máquina, é preciso ajustar `org.gradle.java.home` ou remover a linha e rodar com um JDK 21 no `PATH`.

### 15.2 Comandos

```powershell
# subir a aplicação (API + interface)
.\gradlew.bat bootRun

# rodar os testes
.\gradlew.bat test

# compilar, testar e gerar o JAR
.\gradlew.bat build

# executar o JAR gerado
java -jar build\libs\simulador-maquina-turing-0.0.1-SNAPSHOT.jar
```

A interface fica em **http://localhost:8080/**. Para mudar a porta, acrescente `server.port=9090` em `src/main/resources/application.properties`.

### 15.3 Testes automatizados

O único teste é:

```java
@SpringBootTest
class SimuladorMaquinaTuringApplicationTests {
    @Test
    void contextLoads() {
    }
}
```

Ele verifica apenas que o contexto Spring sobe. **Não há testes dos motores** (MT, AFD/AFN, GLC, AP, linguagens, scanner). A validação dos motores foi feita manualmente com as requisições da Seção 14.

O comando `.\gradlew.bat test` foi executado com sucesso (`BUILD SUCCESSFUL`). O `bootRun` também foi executado e serviu a interface e os seis endpoints.

### 15.4 Estrutura de build

| Caminho | Papel |
|---|---|
| `build/classes/java/main` | classes compiladas |
| `build/resources/main` | cópia dos estáticos e do `application.properties` |
| `build/libs/*.jar` | JAR executável gerado por `build` |
| `build/test-results` | relatórios dos testes |

`build/` é gerado e ignorado pelo Git; não deve ser editado.

### 15.5 Codificação e testes via linha de comando

Como o projeto usa `ε`, `λ` e `Σ`, o terminal precisa enviar **UTF-8**:

```powershell
# correto: arquivo UTF-8 + curl.exe
curl.exe -s -X POST http://localhost:8080/api/ap/analisar `
  -H "Content-Type: application/json" `
  --data-binary "@ap.json"

# arriscado no PowerShell 5.1: pode converter ε em dois caracteres
Invoke-RestMethod -Uri "http://localhost:8080/api/ap/analisar" `
  -Method Post -ContentType "application/json" -Body $payload
```

No navegador não há esse problema: o `fetch` envia o corpo como UTF-8.

### 15.6 Publicação

O PDF pede o código em GitHub/GitLab com README. O repositório já tem `README.md`, mas ele **descreve apenas a MT** e contém um exemplo desatualizado (ver Seção 16). Para a entrega, recomenda-se:

1. atualizar o README com os seis módulos e os endpoints;
2. manter `DOCUMENTO_TECNICO.md` e `RELATORIO_COMPLETO.md` na raiz;
3. não commitar `build/`;
4. conferir se `gradle.properties` não expõe caminho pessoal em um repositório público (ou documentar o ajuste).

---

## 16. Limitações, riscos e melhorias

### 16.1 Limitações funcionais

| # | Limitação | Impacto | Melhoria sugerida |
|---|---|---|---|
| 1 | GLC não desenha árvore de derivação | O PDF pede “árvore simplificada”; só há trace textual | Gerar uma árvore a partir do trace (nó por expansão) e renderizar em SVG/canvas |
| 2 | AP é determinístico com fallback ε | Não explora todos os caminhos de um AP não determinístico | Implementar busca em largura sobre configurações `(estado, posição, pilha)` |
| 3 | MT aceita ao entrar em estado final, mesmo com entrada restante | A semântica é “estado final”, não “fim da fita” | Documentar ou exigir que o estado final só seja alcançado após consumir a fita |
| 4 | Símbolos de 1 caractere | Não modela alfabetos com símbolos compostos | Tokenizador com símbolos de múltiplos caracteres |
| 5 | Limites fixos (500 cadeias, 2.000 passos, 25.000 formas) | Casos legítimos extremos são cortados | Limites configuráveis por requisição |
| 6 | Sem persistência | Não há histórico entre execuções | Banco leve (H2/SQLite) ou `localStorage` |
| 7 | Sem autenticação/multiusuário | Uso local apenas | Fora do escopo acadêmico |

### 16.2 Riscos técnicos

| # | Risco | Onde | Correção |
|---|---|---|---|
| 1 | `innerHTML` com dados do servidor | `renderizarResultadoAP`, `renderizarResultadoLinguagem` | usar `textContent`/`createElement` |
| 2 | AP não verifica `resp.ok` | handler do `btnAnalisarAP` | adicionar checagem como nos demais módulos |
| 3 | Erros de validação com HTTP 200 | todos os controllers | usar `ResponseEntity` com 400 quando fizer sentido |
| 4 | Sem testes de motor | `src/test` | testes JUnit para MT, AFD/AFN, GLC, AP e linguagens |
| 5 | `gradle.properties` com caminho absoluto | build | variável de ambiente ou remover a linha |
| 6 | README desatualizado | documentação | reescrever (ver 16.3) |
| 7 | Tabelas grandes sem paginação | MT/AP com 2.000 passos | virtualizar ou limitar a exibição |
| 8 | Sem `aria-live` nos resultados | acessibilidade | adicionar `role="status"` |

### 16.3 Inconsistências documentais encontradas

O `README.md` atual:

- cobre **somente** a Máquina de Turing, embora o projeto tenha seis módulos;
- usa uma tabela de exemplo diferente da interface:
  - README: `q1 B→q2 B, R` e `q2 B→q3 B, R`;
  - interface: `q1 B→q2 B, L` e `q2 0→q3 B, S`;
- afirma que a resposta esperada é `fitaFinal = "B000000BBB"` com 8 passos, mas a execução real da interface produz `B00000BB` com 8 passos para `000100`;
- diz que a página “converte todos os 1 em 0”, o que não descreve a soma unária.

Essas divergências não afetam o código, mas precisam ser corrigidas antes da entrega. Os documentos `DOCUMENTO_TECNICO.md` e `RELATORIO_COMPLETO.md` refletem o comportamento real.

### 16.4 Roadmap sugerido

1. **Curto prazo:** corrigir o README, adicionar testes dos motores e trocar `innerHTML` por `textContent`.
2. **Médio prazo:** desenhar a árvore de derivação da GLC e tornar o AP não determinístico.
3. **Longo prazo:** persistir execuções, permitir salvar máquinas/gramáticas e exportar o trace em JSON/CSV.

---

## 17. Glossário

| Termo | Definição |
|---|---|
| **Alfabeto (Σ)** | Conjunto finito e não vazio de símbolos |
| **Cadeia** | Sequência finita de símbolos de Σ |
| **Cadeia vazia (λ/ε)** | Cadeia de comprimento 0 |
| **Comprimento (`|w|`)** | Número de símbolos de uma cadeia |
| **Σ*** | Conjunto de todas as cadeias sobre Σ, incluindo λ |
| **Σ⁺** | Σ* sem a cadeia vazia |
| **Linguagem (L)** | Subconjunto de Σ* |
| **Concatenação** | Justaposição de duas cadeias |
| **AFD** | Autômato Finito Determinístico: um único destino por (estado, símbolo) |
| **AFN** | Autômato Finito Não Determinístico: vários destinos e transições ε |
| **ε-fecho** | Estados alcançáveis usando apenas transições ε |
| **GLC** | Gramática Livre de Contexto: produções `A → α` |
| **Derivação mais à esquerda** | Expansão sempre do não-terminal mais à esquerda |
| **Forma sentencial** | Cadeia intermediária com terminais e não-terminais |
| **AP** | Autômato com Pilha: memória auxiliar LIFO |
| **Pilha** | Estrutura LIFO; topo no fim da lista |
| **MT** | Máquina de Turing: fita, cabeçote e transições |
| **Branco (B)** | Símbolo que representa célula vazia da fita |
| **Configuração** | Estado + conteúdo da fita/pilha + posição |
| **Trace** | Registro passo a passo da execução |
| **O, Ω, Θ** | Limites assintóticos superior, inferior e justo |
| **Melhor/médio/pior caso** | Custo mínimo, esperado e máximo para entradas de tamanho `n` |

---

## 18. Referências

- SIPSER, Michael. **Introdução à Teoria da Computação**. 2. ed. São Paulo: Cengage Learning, 2012.
- HOPCROFT, John E.; MOTWANI, Rajeev; ULLMAN, Jeffrey D. **Introdução à Teoria de Autômatos, Linguagens e Computação**. 2. ed. Rio de Janeiro: Campus, 2003.
- MENEZES, Paulo Blauth. **Linguagens Formais e Autômatos**. 6. ed. Porto Alegre: Bookman, 2011.
- SPRING. **Spring Boot Reference Documentation — 3.2.5**. Disponível em: <https://docs.spring.io/spring-boot/docs/3.2.5/reference/html/>.
- ORACLE. **Java 21 Documentation**. Disponível em: <https://docs.oracle.com/en/java/javase/21/>.
- GRADLE. **Gradle User Manual — 8.7**. Disponível em: <https://docs.gradle.org/8.7/userguide/userguide.html>.
- MDN WEB DOCS. **Fetch API, DOM, HTML, CSS**. Disponível em: <https://developer.mozilla.org/>.
- MERMAID. **Mermaid Documentation — Flowchart, Class, Sequence and State Diagrams**. Disponível em: <https://mermaid.js.org/>.
- JUNIT. **JUnit 5 User Guide**. Disponível em: <https://junit.org/junit5/docs/current/user-guide/>.
