# Documento Técnico — Simulador de Modelos Computacionais

## Projeto Prático em Dupla — Módulos 1 e 5 (Opção B: soma unária)

| | |
|---|---|
| **Curso** | Ciência da Computação |
| **Disciplina** | Linguagens Formais e Autômatos |
| **Integrantes** | _(preencher)_ |
| **Data** | Novembro de 2026 |
| **Repositório** | _(preencher com a URL do GitHub/GitLab)_ |
| **Tecnologias** | Java 21, Spring Boot 3.2.5, HTML/CSS/JavaScript |

> **Escopo deste documento.** O repositório está organizado em torno de um **núcleo compartilhado de leitura de cadeias** (`nucleo/`), extraído do scanner/lexer, sobre o qual os modelos computacionais são construídos. Já estão implementados o **Módulo 1 — Linguagens Formais** (Σ, pertinência, tamanho, Σ\*, Σ⁺ e concatenação), o **Módulo 2 — Autômato Finito (AFD/AFN)** e o **Módulo 5, Opção B** — soma de dois números naturais em notação unária (`0ᵃ1 0ᵇ → 0ᵃ⁺ᵇ`). A Seção 5 analisa a complexidade dos algoritmos da MT e do Módulo 2, atendendo ao item 6 do roteiro. Os Módulos 3 e 4 (GLC e AP) ainda não fazem parte do código entregue e não são descritos como implementados. O scanner/lexer permanece na interface como demonstração do núcleo e como base declarada para os próximos modelos.

---

## Sumário

1. [Introdução](#1-introdução)
2. [Fundamentação Teórica](#2-fundamentação-teórica)
3. [Arquitetura](#3-arquitetura)
4. [Implementação](#4-implementação)
5. [Análise de Complexidade (Módulo 6)](#5-análise-de-complexidade-módulo-6)
6. [Validação e Resultados](#6-validação-e-resultados)
7. [Conclusão](#7-conclusão)
8. [Referências](#8-referências)
9. [Anexo A — Payload da máquina](#anexo-a--payload-da-máquina)
10. [Anexo B — Como executar](#anexo-b--como-executar)

---

## 1. Introdução

### 1.1 Contexto

A Máquina de Turing (MT) é o modelo computacional abstrato que formaliza a noção de algoritmo. Diferentemente de um autômato finito, ela dispõe de uma fita ilimitada e de um cabeçote que pode ler, escrever e se deslocar, o que lhe permite reconhecer linguagens que exigem memória auxiliar — por exemplo, comparar ou somar quantidades.

Neste projeto, a MT é usada para resolver um problema aritmético simples: **somar dois números naturais representados em notação unária**. A entrada tem o formato `0ᵃ 1 0ᵇ`, em que `a` zeros representam o primeiro operando, `1` é o separador e `b` zeros representam o segundo. A saída esperada é `0ᵃ⁺ᵇ`.

### 1.2 Objetivo

Implementar, sobre um simulador genérico de MT, a máquina da **Opção B** do roteiro:

- ler uma cadeia `0ᵃ1 0ᵇ`;
- produzir na fita exatamente `a + b` zeros;
- aceitar a cadeia ao atingir o estado final;
- exibir, passo a passo, o estado, o símbolo lido, a transição aplicada, a fita e a posição do cabeçote.

### 1.3 Escopo entregue

| Item do roteiro | Situação neste repositório |
|---|---|
| Módulo 1 — Linguagens Formais (Σ, L, pertinência, Σ\*, Σ⁺, tamanho, concatenação) | ✅ Implementado sobre o núcleo compartilhado |
| Módulo 5 — MT (Opção B: soma unária) | ✅ Implementado como configuração do motor genérico |
| Item 6 — Complexidade (O, Ω, Θ; melhor/médio/pior caso) | ✅ Analisado na Seção 5 para o algoritmo da MT |
| Módulos 2 a 4 (AFD/AFN, GLC, AP) | ⏳ Ainda não implementados; o núcleo já oferece a base de leitura |
| Bônus (React/Angular/JavaFX/Streamlit + visualização) | ❌ Não se aplica: a interface é HTML/CSS/JS puro |

O motor é **genérico**: estados e transições chegam como dados (JSON). A máquina de soma unária é, portanto, uma *configuração* — não há código específico para ela. Isso significa que outras MTs (inclusive a Opção A, `w#w`) poderiam ser executadas pelo mesmo simulador apenas trocando a tabela de transições.

### 1.4 Organização

A Seção 2 apresenta a definição formal e as convenções adotadas. A Seção 3 descreve a arquitetura (componentes, UML e casos de uso). A Seção 4 detalha a implementação e a máquina de soma. A Seção 5 analisa tempo e espaço. A Seção 6 reúne os resultados das simulações reais. A Seção 7 conclui.

---

## 2. Fundamentação Teórica

### 2.1 Definição formal

Uma Máquina de Turing determinística de uma fita é uma 7-tupla

$$
M = (Q,\ \Sigma,\ \Gamma,\ \delta,\ q_0,\ B,\ F)
$$

em que:

| Componente | Significado | Neste projeto |
|---|---|---|
| `Q` | conjunto finito de estados | `{q0, q1, q2, q3}` |
| `Σ` | alfabeto de entrada | `{0, 1}` |
| `Γ` | alfabeto da fita, com `Σ ⊆ Γ` | `{0, 1, B}` |
| `δ` | função de transição parcial `Q × Γ → Q × Γ × {L, R}` | tabela da Seção 4.7 |
| `q0` | estado inicial | `q0` |
| `B` | símbolo branco | `B` (não pertence a `Σ`) |
| `F` | conjunto de estados finais | `{q3}` |

Cada transição `δ(q, s) = (q', s', d)` significa: estando no estado `q` e lendo `s`, escreva `s'`, mova o cabeçote para `d` (`L` ou `R`) e vá para `q'`.

### 2.2 Fita e cabeçote: convenções do projeto

A classe `Fita` representa a fita como uma lista de caracteres e adota três convenções que aparecem em toda a saída da API:

1. **Padding branco nas duas pontas.** Ao construir a fita, o projeto insere um `B` no início e outro no fim. A entrada `000100` vira internamente `B000100B`.
2. **Cabeçote inicia na posição 1** (o primeiro símbolo real da entrada).
3. **Crescimento sob demanda.** Ao mover para a direita além da última célula, um `B` é acrescentado; ao mover para a esquerda antes da célula 0, um `B` é inserido no início e o cabeçote permanece em 0.

Por causa do padding, a fita final de uma soma aparece como `B` + zeros + `BB` (o último zero apagado e o branco de padding). Para ler o resultado, contam-se apenas os caracteres `0`.

### 2.3 Aceitação e parada

O motor executa enquanto `estadoAtual ≠ estadoFinal`. Há dois desfechos:

- **Aceitação:** o estado atual se torna o estado final.
- **Rejeição:** não existe transição para o par `(estadoAtual, símboloLido)`; a máquina para e a cadeia é rejeitada.

A função de transição é **parcial** — a ausência de uma transição é o mecanismo natural de rejeição. Não há estado de rejeição explícito.

> **Observação:** o motor não impõe limite de passos. Nesta máquina específica isso não representa risco, pois ela sempre termina (prova na Seção 5.6). Um limite de passos seria necessário apenas para máquinas genéricas que pudessem entrar em laço.

### 2.4 Notação unária e a Opção B

Na notação unária, o número `n` é representado por `n` ocorrências de um único símbolo. Aqui usa-se `0` como símbolo numérico e `1` como separador:

```
000100   →   3 + 2
```

O separador não pertence ao resultado: ele precisa ser eliminado durante a computação. A estratégia adotada é **convertê-lo em `0` e depois apagar o último `0`**:

1. trocar `1` por `0` produz `a + b + 1` zeros;
2. apagar um zero devolve exatamente `a + b`.

### 2.5 Por que a Opção B

A Opção A (`L = {w#w}`) exige comparar duas metades da fita, o que, em uma MT de uma fita, custa tempo quadrático. A Opção B é linear e usa apenas quatro estados, o que a torna mais adequada para uma demonstração de 10 minutos e para a análise de complexidade. A comparação quantitativa está na Seção 5.5.

---

## 3. Arquitetura

### 3.1 Visão geral

O sistema é um único processo Spring Boot. O frontend estático é servido pelo próprio backend, e a comunicação ocorre por `fetch` para um endpoint JSON.

```mermaid
flowchart LR
    subgraph Navegador
        UI["index.html<br/>script.js + style.css"]
    end

    subgraph "Spring Boot — localhost:8080"
        C["SimuladorController<br/>POST /api/simular"]
        M["MaquinaTuring<br/>(motor)"]
        F["Fita<br/>(fita + cabeçote)"]
    end

    UI -- "JSON de entrada" --> C
    C -- "cria e configura" --> M
    M -- "lê / escreve / move" --> F
    C -- "JSON de saída" --> UI
```

| Camada | Responsabilidade | Arquivos |
|---|---|---|
| Apresentação | Formulário de estados/transições, chamada HTTP, renderização da fita e dos passos | `src/main/resources/static/` |
| API | Validação superficial, conversão DTO → domínio, montagem da resposta | `SimuladorController.java`, `SimulacaoRequest.java`, `SimulacaoResponse.java`, `TransicaoRequest.java` |
| Domínio | Execução da MT, fita, transições, registro dos passos | `MaquinaTuring.java`, `Fita.java`, `Transicao.java`, `Passo.java` |

### 3.2 Diagrama de classes (UML)

```mermaid
classDiagram
    direction LR

    class SimuladorController {
        +simular(SimulacaoRequest) SimulacaoResponse
    }

    class SimulacaoRequest {
        -String estadoInicial
        -String estadoFinal
        -String cadeia
        -List~TransicaoRequest~ transicoes
    }

    class TransicaoRequest {
        -String estadoAtual
        -String simboloLido
        -String novoEstado
        -String simboloEscrito
        -String movimento
    }

    class SimulacaoResponse {
        -boolean aceita
        -String estadoFinal
        -String fitaFinal
        -List~Passo~ passos
    }

    class MaquinaTuring {
        -String estadoAtual
        -String estadoFinal
        -Fita fita
        -List~Transicao~ transicoes
        -boolean aceita
        +adicionarTransicao(Transicao)
        +executar() List~Passo~
    }

    class Fita {
        -List~Character~ celulas
        -int cabecote
        -char BRANCO
        +ler() char
        +escrever(char)
        +mover(char)
        +conteudo() String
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

    SimuladorController --> MaquinaTuring : cria e executa
    SimuladorController ..> SimulacaoRequest : recebe
    SimuladorController ..> SimulacaoResponse : devolve
    SimulacaoRequest o-- TransicaoRequest
    MaquinaTuring *-- Fita
    MaquinaTuring o-- Transicao
    MaquinaTuring ..> Passo : produz
    SimulacaoResponse o-- Passo
```

### 3.3 Diagrama de casos de uso

```mermaid
flowchart LR
    U(("Usuário"))

    UC1(["Configurar a máquina<br/>(estado inicial, final e transições)"])
    UC2(["Informar a cadeia de entrada"])
    UC3(["Simular a execução"])
    UC4(["Visualizar aceitação,<br/>estado final e fita final"])
    UC5(["Acompanhar o passo a passo<br/>(fita + cabeçote)"])
    UC6(["Analisar cadeia em<br/>Linguagens Formais (Módulo 1)"])
    UC7(["Tokenizar expressão no<br/>Scanner / Lexer"])

    U --- UC1
    U --- UC2
    U --- UC3
    U --- UC4
    U --- UC5
    U --- UC6
    U --- UC7

    UC3 -.->|inclui| UC1
    UC3 -.->|inclui| UC2
    UC4 -.->|estende| UC3
    UC5 -.->|estende| UC3
```

**Atores e casos de uso**

| Ator | Caso de uso | Descrição |
|---|---|---|
| Usuário | Configurar a máquina | Preenche estado inicial, estado final e a tabela de transições (ou usa o preset carregado) |
| Usuário | Informar a cadeia | Digita a entrada, por exemplo `000100` |
| Usuário | Simular | Dispara `POST /api/simular` |
| Usuário | Visualizar resultado | Vê o selo ACEITA/REJEITADA, o estado final e a fita final |
| Usuário | Acompanhar o passo a passo | Vê cada transição aplicada, com a fita e o cabeçote destacado |
| Usuário | Analisar cadeia | Aba Linguagens Formais: valida em Σ, calcula tamanho, Σ\*, Σ⁺ e concatenação |
| Usuário | Tokenizar expressão | Aba Scanner / Lexer, que também demonstra o núcleo de leitura |

### 3.4 Fluxo de uma simulação

```mermaid
sequenceDiagram
    actor U as Usuário
    participant UI as index.html + script.js
    participant C as SimuladorController
    participant M as MaquinaTuring
    participant F as Fita

    U->>UI: preenche cadeia, estados e transições
    UI->>C: POST /api/simular (JSON)
    C->>C: converte TransicaoRequest em Transicao
    C->>M: new MaquinaTuring(estadoInicial, estadoFinal, Fita)
    C->>M: adicionarTransicao(...) para cada linha
    C->>M: executar()

    loop enquanto estadoAtual ≠ estadoFinal e existir transição
        M->>F: ler()
        M->>M: busca δ(estadoAtual, símbolo)
        M->>M: registra Passo (estado, símbolo, fita, cabeçote)
        M->>F: escrever(simboloEscrito)
        M->>F: mover(movimento)
        M->>M: estadoAtual = novoEstado
    end

    M-->>C: List<Passo> + aceita
    C-->>UI: { aceita, estadoFinal, fitaFinal, passos }
    UI-->>U: resumo + tabela de passos
```

### 3.5 Núcleo reutilizável (origem: scanner/lexer)

O scanner/lexer não ficou restrito à linguagem de atribuição. O laço de leitura, o controle de posição e a noção de símbolo foram extraídos para o pacote `nucleo`, e os modelos passam a ser construídos sobre esse contrato. A regra de ouro: **cada modelo declara o seu alfabeto como uma lista de regras; nenhum reescreve o laço de leitura.**

| Classe | Papel | Consumidores |
|---|---|---|
| `Simbolo` | contrato de um símbolo lido (lexema, posição, classe) | todos os modelos |
| `SimboloLido` | implementação genérica (`record`) | Módulo 1 e próximos módulos |
| `LeitorCaracteres` | cursor sobre a cadeia (`atual`, `avancar`, `posicao`) | `Tokenizador` |
| `RegraToken` | regra léxica (início + continuação) | `Tokenizador` e `Lexer` |
| `Tokenizador` | motor genérico com leitura gulosa | Módulo 1 e scanner |
| `Alfabeto` | Σ, pertinência, Σ\*, Σ⁺, tamanho e concatenação | Módulo 1 |
| `EntradaInvalidaException` | erro de entrada com posição | todos os modelos |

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
    class Tokenizador
    class RegraToken
    class LeitorCaracteres
    class Alfabeto

    Simbolo <|.. SimboloLido
    Simbolo <|.. Token
    Tokenizador --> RegraToken
    Tokenizador --> LeitorCaracteres
    Tokenizador ..> SimboloLido : produz
    Alfabeto ..> Tokenizador : regras de Σ
```

Consequências práticas:

- `Token` passou a implementar `Simbolo` sem alterar o JSON do scanner (`type`, `lexeme`, `position`);
- `Lexer` virou uma **lista de regras** (ID, NUM, ASSIGN, ...) sobre o `Tokenizador`;
- o Módulo 1 usa o mesmo `Tokenizador` com uma regra `SIMBOLO` que aceita exatamente os caracteres de Σ;
- para um AFD, AP ou GLC, basta declarar novas regras e o alfabeto — o cursor e a leitura gulosa já estão prontos.

---

## 4. Implementação

### 4.1 Estrutura do repositório

```
simulador-maquina-turing/
├── build.gradle                     # Java 21 + Spring Boot 3.2.5
├── gradle.properties                # JDK 21 fixado para o build
├── README.md                        # como executar e contrato da API
├── DOCUMENTO_TECNICO.md             # este documento
└── src/main/
    ├── java/com/br/unifor/simulador_maquina_turing/
    │   ├── SimuladorMaquinaTuringApplication.java
    │   ├── SimuladorController.java    # POST /api/simular
    │   ├── LinguagemController.java    # POST /api/linguagem/analisar (Módulo 1)
    │   ├── MaquinaTuring.java          # motor
    │   ├── Fita.java                   # fita e cabeçote
    │   ├── Transicao.java              # transição de domínio
    │   ├── Passo.java                  # registro de um passo
    │   ├── SimulacaoRequest.java       # DTO de entrada
    │   ├── SimulacaoResponse.java      # DTO de saída
    │   ├── TransicaoRequest.java       # DTO de transição
    │   ├── LinguagemRequest.java       # DTO do Módulo 1
    │   ├── LinguagemResponse.java      # DTO do Módulo 1
    │   ├── nucleo/                     # leitura de cadeia compartilhada
    │   │   ├── Simbolo.java            # contrato de símbolo lido
    │   │   ├── SimboloLido.java        # implementação genérica
    │   │   ├── LeitorCaracteres.java   # cursor sobre a entrada
    │   │   ├── RegraToken.java         # regra léxica
    │   │   ├── Tokenizador.java        # motor de tokenização
    │   │   ├── Alfabeto.java           # Σ, Σ*, Σ+, tamanho, concatenação
    │   │   └── EntradaInvalidaException.java
    │   ├── linguagem/
    │   │   └── LinguagemFormal.java    # Módulo 1 sobre o núcleo
    │   └── scanner/                    # lexer/parser da linguagem de atribuição
    └── resources/
        ├── application.properties
        └── static/                     # index.html, script.js, style.css
```

### 4.2 `Fita` — a memória

A fita é um `ArrayList<Character>` com o cabeçote como índice inteiro. As operações são mínimas:

```java
public Fita(String entrada) {
    celulas.add(BRANCO);                 // padding à esquerda
    for (char c : entrada.toCharArray()) celulas.add(c);
    celulas.add(BRANCO);                 // padding à direita
    cabecote = 1;                        // primeiro símbolo real
}

public void mover(char direcao) {
    if (direcao == 'R') {
        cabecote++;
        if (cabecote >= celulas.size()) celulas.add(BRANCO);
    } else if (direcao == 'L') {
        cabecote--;
        if (cabecote < 0) {
            celulas.add(0, BRANCO);
            cabecote = 0;
        }
    }
}
```

Consequências práticas:

- a fita cresce sob demanda, mas o branco de padding inicial permanece — daí o `B` no começo de toda fita exibida;
- `S` (parado) não é tratado em `mover`, portanto é um no-op;
- o conteúdo exposto pela API inclui o padding.

### 4.3 `Transicao` e `Passo`

`Transicao` é imutável na prática (construtor com os cinco campos) e usa `char` para símbolo lido, símbolo escrito e movimento — decisão que força um símbolo por célula. `Passo` é o registro histórico:

```java
public class Passo {
    private int passo;
    private String estadoAtual;
    private char simboloLido;
    private String fita;
    private int cabecote;
    private Transicao transicao;
}
```

**Ponto importante para ler o trace:** o `Passo` é criado **antes** de escrever e mover. Logo, a linha do passo mostra o estado, o símbolo, a fita e o cabeçote **no início daquele passo**, junto com a transição que será aplicada. A fita do passo seguinte já reflete a escrita anterior.

### 4.4 `MaquinaTuring` — o motor

O núcleo tem menos de 40 linhas:

```java
while (!estadoAtual.equals(estadoFinal)) {
    char simbolo = fita.ler();

    Optional<Transicao> entrada = transicoes.stream()
        .filter(t -> t.getEstadoAtual().equals(estadoAtual)
                  && t.getSimboloLido() == simbolo)
        .findFirst();

    if (entrada.isEmpty()) {
        aceita = false;
        break;                       // parada sem transição = rejeição
    }

    Transicao t = entrada.get();
    passos.add(new Passo(passo, estadoAtual, simbolo,
                         fita.conteudo(), fita.getCabecote(), t));

    fita.escrever(t.getSimboloEscrito());
    fita.mover(t.getMovimento());
    estadoAtual = t.getNovoEstado();
    passo++;
}
aceita = estadoAtual.equals(estadoFinal);
```

Características:

- **primeira transição que casa vence** (`findFirst`) — linhas duplicadas sombreiam as seguintes;
- a busca é linear na lista de transições, o que é irrelevante para 5 transições;
- a aceitação é apenas `estadoAtual.equals(estadoFinal)`;
- não há limite de passos (ver Seção 5.6 para a prova de terminação desta máquina).

### 4.5 API REST

**Endpoint:** `POST /api/simular`

**Entrada (`SimulacaoRequest` + `TransicaoRequest`):**

| Campo | Tipo | Papel |
|---|---|---|
| `estadoInicial` | string | Estado de partida |
| `estadoFinal` | string | Estado de aceitação |
| `cadeia` | string | Conteúdo inicial da fita |
| `transicoes[]` | lista | Tabela de transições |
| `transicoes[].estadoAtual` | string | Origem |
| `transicoes[].simboloLido` | string | Símbolo lido (só o primeiro caractere é usado) |
| `transicoes[].novoEstado` | string | Destino |
| `transicoes[].simboloEscrito` | string | Símbolo gravado (só o primeiro caractere) |
| `transicoes[].movimento` | string | `R`, `L` ou `S` (convertido para maiúscula) |

**Saída (`SimulacaoResponse`):**

| Campo | Tipo | Papel |
|---|---|---|
| `aceita` | boolean | `true` se atingiu o estado final |
| `estadoFinal` | string | Estado em que a máquina parou |
| `fitaFinal` | string | Fita completa, incluindo padding |
| `passos[]` | lista | Histórico da execução |

**Tratamento de entrada no controller:**

- `cadeia` nula vira string vazia;
- transições com qualquer campo nulo são **ignoradas**;
- símbolos e movimento usam apenas `charAt(0)` — logo `"01"` é lido como `'0'`;
- `movimento` é convertido para maiúscula; apenas `R` e `L` produzem deslocamento.

### 4.6 Interface web

A página tem três abas:

1. **Máquina de Turing** — formulário com cadeia, estado inicial, estado final e uma tabela editável de transições (adicionar/remover linhas), botão **Simular** e área de resultado.
2. **Linguagens Formais** — Módulo 1: Σ, cadeia, segunda cadeia (concatenação) e comprimento máximo; consome `POST /api/linguagem/analisar`.
3. **Scanner / Lexer** — demonstra o núcleo de leitura e consome `POST /api/scanner/analisar`.

O resultado da MT é renderizado como:

- selo `✓ Cadeia ACEITA` ou `✗ Cadeia REJEITADA`;
- estado final e fita final;
- tabela de passos com as colunas Passo, Estado atual, Símbolo lido, Transição aplicada e Fita, com a célula do cabeçote destacada em amarelo.

A interface não mantém estado no servidor: cada clique em **Simular** envia a configuração completa. Isso permite trocar de máquina sem reiniciar a aplicação.

#### 4.6.1 Módulo 1 — Linguagens Formais

`POST /api/linguagem/analisar` recebe `sigma`, `cadeia`, `outraCadeia` (opcional) e `comprimentoMaximo` (padrão 3).

- **Σ**: aceita `a,b`, `a, b` ou `ab`; cada símbolo tem um único caractere e duplicatas são removidas.
- **Pertinência**: `Alfabeto.validarCadeia` percorre a cadeia e aponta a posição do primeiro símbolo fora de Σ.
- **Símbolos**: a cadeia é separada pelo `Tokenizador` com uma regra `SIMBOLO` que aceita exatamente Σ — o mesmo motor do scanner.
- **Tamanho**: número de símbolos (0 para λ).
- **Σ\* e Σ⁺**: enumeração até o comprimento pedido, com teto de 500 cadeias para não estourar a resposta.
- **Concatenação**: `cadeia · outraCadeia`, validando as duas cadeias.

Exemplo: Σ = {a, b}, cadeia `abba`, outra `ba`, comprimento 2 → válida, tamanho 4, 7 cadeias em Σ\* (λ, `a`, `b`, `aa`, `ab`, `ba`, `bb`), 6 em Σ⁺ e concatenação `abbaba`.

A resposta inclui `simbolos[]` com `classe`, `lexema` e `posicao`, o que permite à interface mostrar exatamente onde cada símbolo foi lido.

### 4.7 A máquina de soma unária

Configuração sobre o motor genérico:

- `Q = {q0, q1, q2, q3}`
- `Σ = {0, 1}`, `Γ = {0, 1, B}`
- `q0 = q0`, `F = {q3}`

| Estado | Lê | Escreve | Move | Novo estado | Papel |
|:---:|:---:|:---:|:---:|:---:|---|
| `q0` | `0` | `0` | `R` | `q0` | percorre o primeiro operando |
| `q0` | `1` | `0` | `R` | `q1` | converte o separador em zero |
| `q1` | `0` | `0` | `R` | `q1` | percorre o segundo operando |
| `q1` | `B` | `B` | `L` | `q2` | chegou ao fim; volta ao último zero |
| `q2` | `0` | `B` | `L` | `q3` | apaga o zero excedente e aceita |

Representação como grafo:

```
             0/0,R               0/0,R
   ┌───────────────┐      ┌───────────────┐
   │               ▼      │               ▼
 ┌─────┐          ┌─────┐          ┌─────┐
 │ q0  │──1/0,R──▶│ q1  │──B/B,L──▶│ q2  │──0/B,L──▶ ((q3))
 └─────┘          └─────┘          └─────┘
```

**Funcionamento em três frases:** `q0` avança sobre os zeros até achar o separador `1`, que é sobrescrito por `0`; `q1` avança sobre o segundo bloco até o branco e recua uma célula; `q2` apaga o último zero e entra em `q3`. Como o separador virou zero, o total temporário é `a + b + 1`; apagar um zero corrige para `a + b`.

**Estado e fita após cada etapa (caso 3 + 2):**

| Passo | Estado | Lê | Fita (início do passo) | Cabeçote | Transição |
|:---:|:---:|:---:|:---:|:---:|---|
| 0 | `q0` | `0` | `B000100B` | 1 | `q0 --0/0,R--> q0` |
| 1 | `q0` | `0` | `B000100B` | 2 | `q0 --0/0,R--> q0` |
| 2 | `q0` | `0` | `B000100B` | 3 | `q0 --0/0,R--> q0` |
| 3 | `q0` | `1` | `B000100B` | 4 | `q0 --1/0,R--> q1` |
| 4 | `q1` | `0` | `B000000B` | 5 | `q1 --0/0,R--> q1` |
| 5 | `q1` | `0` | `B000000B` | 6 | `q1 --0/0,R--> q1` |
| 6 | `q1` | `B` | `B000000B` | 7 | `q1 --B/B,L--> q2` |
| 7 | `q2` | `0` | `B000000B` | 6 | `q2 --0/B,L--> q3` |

Resultado: `aceita = true`, `estadoFinal = "q3"`, `fitaFinal = "B00000BB"` (5 zeros) e 8 passos.

### 4.8 Como carregar a máquina na interface

O formulário já abre com um **preset didático** que apenas converte `1` em `0` e para no branco. Ele **não** é a máquina de soma: com `000100` produz `B000000BBB` (6 zeros, isto é, `a + b + 1`) e não apaga o zero excedente. Para reproduzir esta seção na interface, basta **substituir as cinco linhas de transição** pela tabela 4.7 — não é necessário alterar código:

- `q1` com `B` → `q2`, escrevendo `B`, direção **L** (no preset está **R**);
- acrescentar `q2` com `0` → `q3`, escrevendo `B`, direção **L**;
- remover `q2` com `B` → `q3`, direção **R**.

Alternativamente, use a chamada direta da API com o payload do [Anexo A](#anexo-a--payload-da-máquina).

### 4.9 Decisões e limitações

| Decisão | Efeito |
|---|---|
| Motor genérico orientado a dados | Qualquer MT de uma fita roda sem recompilar; a soma é só configuração |
| Primeira transição que casa vence | Duplicatas são mascaradas silenciosamente |
| Sem estado de rejeição | Rejeição = ausência de transição |
| Sem limite de passos | Máquinas com laço travam a requisição HTTP (não é o caso desta) |
| Um caractere por símbolo | Não há símbolos compostos como `#` + letra na mesma célula |
| Fita com padding fixo | O resultado sempre aparece entre `B`s; contar apenas `0` |
| Sem persistência | Cada requisição é independente; nada é salvo |

---

## 5. Análise de Complexidade (Módulo 6)

### 5.1 Modelo de custo

Adota-se o modelo clássico de MT: **custo = número de transições aplicadas** e **espaço = número de células não vazias visitadas/ocupadas**. Seja `n = a + b` o total de símbolos numéricos (a soma dos dois operandos). A cadeia de entrada tem `n + 1` caracteres, pois inclui o separador `1`.

### 5.2 Complexidade de tempo

A execução percorre cada símbolo não branco uma única vez:

| Trecho | Passos |
|---|---|
| `q0` sobre os `a` zeros | `a` |
| `q0` converte o separador `1` | `1` |
| `q1` sobre os `b` zeros | `b` |
| `q1` lê `B` e volta uma célula | `1` |
| `q2` apaga o último zero | `1` |
| **Total** | **a + b + 3 = n + 3** |

Portanto:

$$
T(n) = n + 3 \quad\Longrightarrow\quad T(n) = \Theta(n)
$$

Como o custo é exatamente `n + 3` para **toda** entrada válida, a análise é justa: `T(n) = O(n)`, `T(n) = Ω(n)` e `T(n) = Θ(n)`.

Exemplos medidos (Seção 6): `3 + 2` → 8 passos; `3 + 3` → 9; `2 + 2` → 7; `3 + 0` → 6; `0 + 0` → 3. Em todos, `passos = n + 3`.

### 5.3 Complexidade de espaço

A fita começa com `n + 3` células (entrada `n + 1` + dois paddings). A máquina:

- nunca avança além do branco à direita de forma que exija crescimento;
- recua no máximo uma célula em `q1 → q2`;
- não cria novas células.

Logo o espaço é `S(n) = n + 3 = Θ(n)`. A fita final mantém o mesmo tamanho; o zero apagado vira `B`, não é removido.

### 5.4 Melhor caso, caso médio e pior caso

Para o **domínio da linguagem** (entradas bem formadas `0ᵃ1 0ᵇ`):

| Caso | Entrada típica | Passos | Classe |
|---|---|---|---|
| Melhor | qualquer `0ᵃ1 0ᵇ` | `n + 3` | `Θ(n)` |
| Médio | qualquer `0ᵃ1 0ᵇ` | `n + 3` | `Θ(n)` |
| Pior | qualquer `0ᵃ1 0ᵇ` | `n + 3` | `Θ(n)` |

O tempo depende apenas de `n`, não da distribuição entre `a` e `b`: `a=3,b=2` e `a=2,b=3` custam o mesmo. Por isso melhor = médio = pior caso. "Caso médio" só teria sentido se houvesse variação estrutural entre entradas válidas, o que não ocorre.

Para entradas **arbitrárias** de comprimento `m` (fora da linguagem), a máquina:

- rejeita cedo se o primeiro símbolo não for `0` nem `1` (0 passos);
- rejeita ao encontrar um segundo `1`, pois não há transição `q1/1`;
- rejeita ao chegar ao branco ainda em `q0` (entrada só de zeros);
- no pior caso (entrada só de zeros), gasta `m` passos.

Assim, sobre strings arbitrárias, `T(m) ≤ m + 2 = O(m)`, com melhor caso `O(1)`.

### 5.5 Comparação com a Opção A (`w#w`)

| Aspecto | Opção A — `L = {w#w}` | Opção B — soma unária |
|---|---|---|
| Estratégia | marcar símbolos e comparar as duas metades | converter o separador e apagar um zero |
| Estados | vários (marcação + retorno + verificação) | 4 |
| Tempo | `Θ(n²)` — cada símbolo é revisitado a cada comparação | `Θ(n)` — cada símbolo é visitado uma vez |
| Espaço | `Θ(n)` | `Θ(n)` |
| Adequação à demonstração | boa para explicar comparação, longa para 10 min | curta, linear e fácil de acompanhar |

A Opção B foi escolhida por aliar simplicidade de configuração e custo linear, o que permite exibir o trace completo de uma execução em uma única tabela.

### 5.6 Terminação

Embora o motor não imponha limite de passos, esta máquina sempre termina. Invariante:

1. Em `q0` e `q1` o cabeçote **só se move para a direita** e nunca retorna;
2. as duas únicas transições que movem para a esquerda são `q1 → q2` e `q2 → q3`, e a segunda leva diretamente ao estado final `q3`;
3. cada passo em `q0`/`q1` consome uma célula nova; a fita tem tamanho finito `n + 3` e a máquina para no branco ou na primeira transição ausente.

Logo o número de transições é no máximo `n + 3` (entrada válida) ou `m + 2` (entrada arbitrária de comprimento `m`). Não existe laço possível nesta configuração — o que justifica, do ponto de vista didático, a ausência de um contador de segurança no motor.

### 5.7 Complexidade do Módulo 1

O Módulo 1 não executa busca nem simulação: percorre a cadeia e enumera conjuntos por construção. Com `n = |cadeia|` e `m = |outraCadeia|`:

| Operação | Tempo | Espaço extra | Observação |
|---|---|---|---|
| Pertinência e tamanho | `Θ(n)` | `O(1)` | um único laço sobre a cadeia |
| Tokenização em símbolos | `Θ(n)` | `Θ(n)` | a lista de símbolos é materializada |
| Concatenação | `Θ(n + m)` | `Θ(n + m)` | cria a cadeia resultante |
| Σ\* e Σ⁺ até `k` | `Θ(k·|Σ|^k)` | `Θ(k·|Σ|^k)` | a saída tem `Σ_{i=0..k}|Σ|^i` cadeias |

Melhor, médio e pior caso:

- **Cadeia válida**: os três casos são `Θ(n)`, porque todos os símbolos precisam ser lidos.
- **Cadeia inválida**: a validação para no primeiro símbolo fora de Σ. Melhor caso `Ω(1)` (o primeiro caractere já é inválido), pior caso `O(n)` (o último), e o caso médio depende da posição do erro.
- **Enumeração**: o custo é dominado pelo tamanho da saída; daí o teto de 500 cadeias — sem ele, `|Σ| = 2` e `k = 20` já produziriam mais de um milhão de cadeias.

---

## 6. Validação e Resultados

### 6.1 Casos executados

Todas as linhas abaixo foram obtidas por requisições reais a `POST /api/simular` com o payload do Anexo A (servidor `.\gradlew.bat bootRun`):

| Cadeia | Interpretação | `aceita` | `fitaFinal` | Zeros | Passos |
|---|---|:---:|---|:---:|:---:|
| `000100` | 3 + 2 | ✅ | `B00000BB` | 5 | 8 |
| `0001000` | 3 + 3 | ✅ | `B000000BB` | 6 | 9 |
| `00100` | 2 + 2 | ✅ | `B0000BB` | 4 | 7 |
| `0001` | 3 + 0 | ✅ | `B000BB` | 3 | 6 |
| `100` | 0 + 2 | ✅ | `B00BB` | 2 | 5 |
| `1` | 0 + 0 | ✅ | `BBB` | 0 | 3 |
| `000000` | sem separador | ❌ | `B000000B` | — | 6 |
| `01010` | dois separadores | ❌ | `B00010B` | — | 3 |
| _(vazia)_ | — | ❌ | `BB` | — | 0 |

### 6.2 Leitura dos resultados

- **Aceitação:** `aceita=true` e `estadoFinal="q3"` apenas quando a máquina chega ao estado final.
- **Resultado numérico:** contar os `0` da `fitaFinal`, ignorando os `B` de padding. Exemplo: `B00000BB` → 5.
- **Passos:** `passos = n + 3` para entradas válidas, confirmando a análise da Seção 5.2.
- **Rejeição:** ocorre por ausência de transição. `000000` percorre os zeros e para em `q0` diante de `B`; `01010` converte o primeiro `1` e para em `q1` diante do segundo `1`.
- **Cadeia vazia:** a máquina já começa lendo `B` em `q0`, sem transição, e rejeita com 0 passos.

### 6.3 Comparação com o preset da interface

O preset carregado na página (que **não** foi alterado) usa `q1/B → q2` movendo **R** e `q2/B → q3` movendo **R**. Com `000100`, ele aceita e produz `B000000BBB` — 6 zeros, ou seja, `a + b + 1`. A diferença em relação à máquina da Seção 4.7 é exatamente a correção do zero excedente. Isso evidencia que o **motor** está correto e que o comportamento é determinado pela **tabela de transições**, não pelo código.

---

## 7. Conclusão

O objetivo do Módulo 5 (Opção B) foi atingido: a máquina de soma unária roda sobre o simulador genérico, aceita `0ᵃ1 0ᵇ` e deixa na fita exatamente `a + b` zeros. Os nove casos executados cobrem somas com os dois operandos positivos, um operando zero, ambos zero e três formas de entrada inválida.

Do ponto de vista de engenharia, a separação entre **motor** e **configuração** mostrou-se adequada: a mesma implementação executa qualquer MT determinística de uma fita, e a máquina exigida é apenas uma tabela de cinco transições. A interface e a API expõem o passo a passo completo, com fita e cabeçote, que é o que o roteiro pede para a apresentação.

Do ponto de vista teórico, a análise confirma o esperado para a Opção B: tempo `Θ(n)` e espaço `Θ(n)`, sem variação entre melhor, médio e pior caso dentro da linguagem. A Opção A teria custo `Θ(n²)`, o que reforça a escolha da soma unária para uma demonstração curta.

Do ponto de vista teórico, a análise confirma o esperado para a Opção B: tempo `Θ(n)` e espaço `Θ(n)`, sem variação entre melhor, médio e pior caso dentro da linguagem. A Opção A teria custo `Θ(n²)`, o que reforça a escolha da soma unária para uma demonstração curta. A implementação do Módulo 1 sobre o núcleo compartilhado demonstra que a mesma base de leitura pode servir para modelos distintos, desde que declarem seu alfabeto como regras léxicas — o que abre caminho para os Módulos 2–4 sem reescrever o motor de análise.

**Limitações e trabalhos futuros:** os Módulos 2 a 4 ainda não estão implementados (o núcleo de leitura já existe e serve de base para eles); não há limite de passos no motor (seguro para esta máquina, mas não para MTs genéricas com laço); não há testes automatizados do motor; e o preset da interface é apenas ilustrativo, devendo ser substituído pelas transições da Seção 4.7 para reproduzir a soma.

---

## 8. Referências

- SIPSER, Michael. **Introdução à Teoria da Computação**. 2. ed. São Paulo: Cengage Learning, 2012.
- HOPCROFT, John E.; MOTWANI, Rajeev; ULLMAN, Jeffrey D. **Introdução à Teoria de Autômatos, Linguagens e Computação**. 2. ed. Rio de Janeiro: Campus, 2003.
- MENEZES, Paulo Blauth. **Linguagens Formais e Autômatos**. 6. ed. Porto Alegre: Bookman, 2011.
- SPRING. **Spring Boot Reference Documentation — Version 3.2.5**. Disponível em: <https://docs.spring.io/spring-boot/docs/3.2.5/reference/html/>.
- MERMAID. **Mermaid Documentation — Class and Sequence Diagrams**. Disponível em: <https://mermaid.js.org/>.

---

## Anexo A — Payload da máquina

Requisição completa da máquina de soma unária para `3 + 2`:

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
    { "estadoAtual": "q2", "simboloLido": "0", "novoEstado": "q3", "simboloEscrito": "B", "movimento": "L" }
  ]
}
```

Resposta esperada:

```json
{
  "aceita": true,
  "estadoFinal": "q3",
  "fitaFinal": "B00000BB",
  "passos": [
    { "passo": 0, "estadoAtual": "q0", "simboloLido": "0", "fita": "B000100B", "cabecote": 1,
      "transicao": { "estadoAtual": "q0", "simboloLido": "0", "novoEstado": "q0", "simboloEscrito": "0", "movimento": "R" } }
  ]
}
```

> A lista `passos` acima está truncada; a resposta real contém os 8 passos.

---

## Anexo B — Como executar

Requisitos: **JDK 21** e o wrapper do Gradle já incluído (`gradlew.bat`, Gradle 8.7). Não usar Gradle 9.x.

```powershell
# 1. subir a aplicação (API + interface em http://localhost:8080)
.\gradlew.bat bootRun

# 2. em outro terminal, simular via API
$body = Get-Content .\payload-soma-unaria.json -Raw
Invoke-RestMethod -Uri "http://localhost:8080/api/simular" -Method Post `
    -ContentType "application/json" -Body $body

# 3. testes e build
.\gradlew.bat test
.\gradlew.bat build
```

O arquivo `payload-soma-unaria.json` pode ser criado com o conteúdo do Anexo A. A interface fica em **http://localhost:8080/**; para a soma unária, substitua as transições conforme a Seção 4.8. O `README.md` traz o contrato completo da API e instruções adicionais de execução.
