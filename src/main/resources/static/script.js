// Consome o endpoint REST: POST /api/simular

// Transições de exemplo
const TRANSICOES_PADRAO = [
    { estadoAtual: "q0", simboloLido: "0", novoEstado: "q0", simboloEscrito: "0", movimento: "R" },
    { estadoAtual: "q0", simboloLido: "1", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
    { estadoAtual: "q1", simboloLido: "0", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
    { estadoAtual: "q1", simboloLido: "B", novoEstado: "q2", simboloEscrito: "B", movimento: "L" },
    { estadoAtual: "q2", simboloLido: "0", novoEstado: "q3", simboloEscrito: "B", movimento: "S" },
];

const corpoTransicoes = document.getElementById("corpoTransicoes");
const btnAdicionar = document.getElementById("btnAdicionar");
const btnSimular = document.getElementById("btnSimular");

// linhas de transição

function criarLinhaTransicao(transicao = {}) {
    const tr = document.createElement("tr");

    const campos = [
        { classe: "estadoAtual", tipo: "text", valor: transicao.estadoAtual || "", placeholder: "q0" },
        { classe: "simboloLido", tipo: "text", valor: transicao.simboloLido || "", placeholder: "0 ou B" },
        { classe: "novoEstado", tipo: "text", valor: transicao.novoEstado || "", placeholder: "q1" },
        { classe: "simboloEscrito", tipo: "text", valor: transicao.simboloEscrito || "", placeholder: "0 ou B" },
    ];

    for (const campo of campos) {
        const td = document.createElement("td");
        const input = document.createElement("input");
        input.type = campo.tipo;
        input.className = campo.classe;
        input.value = campo.valor;
        input.placeholder = campo.placeholder;
        td.appendChild(input);
        tr.appendChild(td);
    }

    // Direção (select)
    const tdDirecao = document.createElement("td");
    const select = document.createElement("select");
    select.className = "movimento";
    const opcoes = [
        { valor: "R", texto: "R — Direita" },
        { valor: "L", texto: "L — Esquerda" },
        { valor: "S", texto: "S — Parado" },
    ];
    for (const opcao of opcoes) {
        const opt = document.createElement("option");
        opt.value = opcao.valor;
        opt.textContent = opcao.texto;
        select.appendChild(opt);
    }
    select.value = transicao.movimento || "R";
    tdDirecao.appendChild(select);
    tr.appendChild(tdDirecao);

    // botão remover
    const tdAcao = document.createElement("td");
    const btnRemover = document.createElement("button");
    btnRemover.type = "button";
    btnRemover.className = "btn-remover";
    btnRemover.textContent = "Remover";
    btnRemover.addEventListener("click", () => tr.remove());
    tdAcao.appendChild(btnRemover);
    tr.appendChild(tdAcao);

    return tr;
}

function adicionarLinha(transicao) {
    corpoTransicoes.appendChild(criarLinhaTransicao(transicao));
}

// Carrega as transições de exemplo
TRANSICOES_PADRAO.forEach(adicionarLinha);

btnAdicionar.addEventListener("click", () => adicionarLinha());

// coleta dos dados

function coletarTransicoes() {
    const transicoes = [];
    corpoTransicoes.querySelectorAll("tr").forEach((tr) => {
        const t = {
            estadoAtual: tr.querySelector(".estadoAtual").value.trim(),
            simboloLido: tr.querySelector(".simboloLido").value.trim(),
            novoEstado: tr.querySelector(".novoEstado").value.trim(),
            simboloEscrito: tr.querySelector(".simboloEscrito").value.trim(),
            movimento: tr.querySelector(".movimento").value,
        };
        // envia qualquer linha com pelo menos um campo preenchido (o back-end valida se está completa)
        if (t.estadoAtual || t.simboloLido || t.novoEstado || t.simboloEscrito) {
            transicoes.push(t);
        }
    });
    return transicoes;
}

// renderização do resultado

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

function renderizarPassos(passos, aceita) {
    const container = document.createElement("div");

    if (!passos || passos.length === 0) {
        if (aceita) {
            const p = document.createElement("p");
            p.textContent = "Nenhum passo executado (a máquina já iniciou em um estado final).";
            container.appendChild(p);
        }
        return container;
    }

    const tabela = document.createElement("table");
    tabela.className = "tabela-passos";

    const thead = document.createElement("thead");
    thead.innerHTML = `
        <tr>
            <th>Passo</th>
            <th>Estado atual</th>
            <th>Símbolo lido</th>
            <th>Transição aplicada</th>
            <th>Fita (cabeçote em destaque)</th>
        </tr>`;
    tabela.appendChild(thead);

    const tbody = document.createElement("tbody");
    passos.forEach((p) => {
        const tr = document.createElement("tr");

        const tdPasso = document.createElement("td");
        tdPasso.textContent = p.passo;
        tr.appendChild(tdPasso);

        const tdEstado = document.createElement("td");
        tdEstado.className = "estado-atual-passo";
        tdEstado.textContent = p.estadoAtual;
        tr.appendChild(tdEstado);

        const tdSimbolo = document.createElement("td");
        tdSimbolo.textContent = p.simboloLido;
        tr.appendChild(tdSimbolo);

        const tdTransicao = document.createElement("td");
        tdTransicao.className = "transicao-aplicada";
        const t = p.transicao;
        tdTransicao.textContent = t
            ? `${t.estadoAtual} --${t.simboloLido}/${t.simboloEscrito},${t.movimento}--> ${t.novoEstado}`
            : "-";
        tr.appendChild(tdTransicao);

        const tdFita = document.createElement("td");
        tdFita.appendChild(renderizarFita(p.fita, p.cabecote));
        tr.appendChild(tdFita);

        tbody.appendChild(tr);
    });
    tabela.appendChild(tbody);
    container.appendChild(tabela);
    return container;
}

function renderizarResultado(dados) {
    const section = document.getElementById("resultado");
    section.hidden = false;

    const resumo = document.getElementById("resumo");
    resumo.innerHTML = "";

    const badge = document.createElement("span");
    badge.className = "badge " + (dados.aceita ? "aceita" : "rejeitada");
    badge.textContent = dados.aceita ? "✓ Cadeia ACEITA" : "✗ Cadeia REJEITADA";
    resumo.appendChild(badge);

    if (dados.mensagem) {
        const linhaMsg = document.createElement("p");
        linhaMsg.className = "resumo-linha";
        linhaMsg.innerHTML = "<strong>Retorno:</strong> ";
        linhaMsg.appendChild(document.createTextNode(dados.mensagem));
        resumo.appendChild(linhaMsg);
    }

    if (dados.estadoFinal) {
        const linha1 = document.createElement("p");
        linha1.className = "resumo-linha";
        linha1.innerHTML = "<strong>Estado final:</strong> ";
        linha1.appendChild(document.createTextNode(dados.estadoFinal));
        resumo.appendChild(linha1);
    }

    if (dados.fitaFinal !== undefined && dados.fitaFinal !== null) {
        const linha2 = document.createElement("p");
        linha2.className = "resumo-linha";
        linha2.innerHTML = "<strong>Fita final:</strong> ";
        linha2.appendChild(document.createTextNode(dados.fitaFinal));
        resumo.appendChild(linha2);
    }

    const areaPassos = document.getElementById("areaPassos");
    areaPassos.innerHTML = "";
    areaPassos.appendChild(renderizarPassos(dados.passos, dados.aceita));
}
// simulação

async function simular() {
    const payload = {
        estadoInicial: document.getElementById("estadoInicial").value.trim(),
        estadoFinal: document.getElementById("estadoFinal").value.trim(),
        cadeia: document.getElementById("cadeia").value,
        transicoes: coletarTransicoes(),
    };

    if (!payload.estadoInicial || !payload.estadoFinal) {
        alert("Preencha os estados inicial e final.");
        return;
    }
    if (payload.transicoes.length === 0) {
        alert("Adicione pelo menos uma transição.");
        return;
    }

    btnSimular.disabled = true;
    btnSimular.textContent = "Simulando...";

    try {
        const resposta = await fetch("/api/simular", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload),
        });

        if (!resposta.ok) {
            throw new Error("Erro HTTP " + resposta.status + " — " + (await resposta.text()));
        }

        const dados = await resposta.json();
        renderizarResultado(dados);
    } catch (erro) {
        const section = document.getElementById("resultado");
        section.hidden = false;
        document.getElementById("resumo").innerHTML = "";
        document.getElementById("areaPassos").innerHTML =
            `<div class="erro">Falha ao simular: ${erro.message}</div>`;
    } finally {
        btnSimular.disabled = false;
        btnSimular.textContent = "Simular";
    }
}

btnSimular.addEventListener("click", simular);

// ---------------------------------------------------------------------------
// Abas: Máquina de Turing (home) e Scanner / Lexer
// ---------------------------------------------------------------------------

const CONTEUDO_ABAS = {
    "view-ap": {
        titulo: "Autômato com Pilha (AP)",
        subtitulo: "Simule a leitura da cadeia, os estados e as operações de empilhar/desempilhar."
    },
    "view-glic": {
        titulo: "Gramática Livre de Contexto (GLC)",
        subtitulo: "Defina G = (V, Σ, P, S) e verifique se a cadeia possui derivação mais à esquerda.",
    },
    "view-turing": {
        titulo: "Simulador de Máquina de Turing",
        subtitulo: "Configure a máquina, informe a cadeia de entrada e simule a validação.",
    },
    "view-linguagem": {
        titulo: "Linguagens Formais",
        subtitulo: "Defina Σ, valide a cadeia, meça o tamanho e calcule Σ*, Σ+ e a concatenação.",
    },
    "view-automato": {
        titulo: "Autômato Finito",
        subtitulo: "Defina um AFD ou AFN e teste se uma cadeia é aceita.",
    },
    "view-scanner": {
        titulo: "Scanner / Lexer",
        subtitulo: "Tokenize a expressão de atribuição e valide a sintaxe reconhecida pelo parser.",
    },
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

document.querySelectorAll(".aba").forEach((aba) => {
    aba.addEventListener("click", () => ativarAba(aba.dataset.alvo));
});

// ---------------------------------------------------------------------------
// Scanner / Lexer — consome o endpoint REST: POST /api/scanner/analisar
// ---------------------------------------------------------------------------

const btnAnalisar = document.getElementById("btnAnalisar");
const expressao = document.getElementById("expressao");

// rótulos legíveis para os tipos de token
const ROTULOS_TOKEN = {
    ID: "Identificador",
    NUM: "Número",
    ASSIGN: "Atribuição (=)",
    PLUS: "Soma (+)",
    MINUS: "Subtração (-)",
    MULTIPLY: "Multiplicação (*)",
    DIVIDE: "Divisão (/)",
    LPAREN: "Parêntese (",
    RPAREN: "Parêntese )",
    EOF: "Fim da entrada",
};

function descreverToken(type) {
    return ROTULOS_TOKEN[type] || type;
}

function renderizarTokens(tokens) {
    const container = document.createElement("div");

    if (!tokens || tokens.length === 0) {
        const p = document.createElement("p");
        p.textContent = "Nenhum token gerado.";
        container.appendChild(p);
        return container;
    }

    const tabela = document.createElement("table");
    tabela.className = "tabela-tokens";
    tabela.innerHTML = `
        <thead>
            <tr>
                <th>#</th>
                <th>Lexema</th>
                <th>Tipo</th>
                <th>Posição</th>
            </tr>
        </thead>`;

    const tbody = document.createElement("tbody");
    tokens.forEach((token, indice) => {
        const tr = document.createElement("tr");

        const tdIndice = document.createElement("td");
        tdIndice.textContent = indice + 1;
        tr.appendChild(tdIndice);

        const tdLexema = document.createElement("td");
        tdLexema.className = "lexema";
        tdLexema.textContent = token.lexeme === "" ? "(vazio)" : token.lexeme;
        tr.appendChild(tdLexema);

        const tdTipo = document.createElement("td");
        tdTipo.className = "tipo-token";
        tdTipo.textContent = descreverToken(token.type);
        tr.appendChild(tdTipo);

        const tdPosicao = document.createElement("td");
        tdPosicao.textContent = token.position;
        tr.appendChild(tdPosicao);

        tbody.appendChild(tr);
    });
    tabela.appendChild(tbody);
    container.appendChild(tabela);
    return container;
}

function renderizarResultadoScanner(dados) {
    const section = document.getElementById("resultadoScanner");
    section.hidden = false;

    const resumo = document.getElementById("resumoScanner");
    resumo.innerHTML = "";

    const badge = document.createElement("span");
    badge.className = "badge " + (dados.valida ? "aceita" : "rejeitada");
    badge.textContent = dados.valida ? "✓ Expressão VÁLIDA" : "✗ Expressão INVÁLIDA";
    resumo.appendChild(badge);

    const linha = document.createElement("p");
    linha.className = "resumo-linha";
    linha.innerHTML = "<strong>Retorno:</strong> ";
    linha.appendChild(document.createTextNode(dados.mensagem || "-"));
    resumo.appendChild(linha);

    const areaTokens = document.getElementById("areaTokens");
    areaTokens.innerHTML = "";

    const titulo = document.createElement("h3");
    titulo.textContent = "Tokens gerados";
    areaTokens.appendChild(titulo);
    areaTokens.appendChild(renderizarTokens(dados.tokens));
}

async function analisar() {
    const entrada = expressao.value;

    if (!entrada.trim()) {
        alert("Digite uma expressão para analisar.");
        return;
    }

    btnAnalisar.disabled = true;
    btnAnalisar.textContent = "Analisando...";

    try {
        const resposta = await fetch("/api/scanner/analisar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ entrada }),
        });

        if (!resposta.ok) {
            throw new Error("Erro HTTP " + resposta.status + " — " + (await resposta.text()));
        }

        const dados = await resposta.json();
        renderizarResultadoScanner(dados);
    } catch (erro) {
        const section = document.getElementById("resultadoScanner");
        section.hidden = false;
        document.getElementById("resumoScanner").innerHTML = "";
        document.getElementById("areaTokens").innerHTML =
            `<div class="erro">Falha ao analisar: ${erro.message}</div>`;
    } finally {
        btnAnalisar.disabled = false;
        btnAnalisar.textContent = "Analisar";
    }
}

btnAnalisar.addEventListener("click", analisar);

// ---------------------------------------------------------------------------
// Linguagens Formais (Módulo 1) — consome POST /api/linguagem/analisar
// ---------------------------------------------------------------------------

const btnAnalisarLinguagem = document.getElementById("btnAnalisarLinguagem");
const sigma = document.getElementById("sigma");
const cadeiaLinguagem = document.getElementById("cadeiaLinguagem");
const outraCadeia = document.getElementById("outraCadeia");
const comprimentoMaximo = document.getElementById("comprimentoMaximo");
const tipoLinguagem = document.getElementById("tipoLinguagem");
const definicaoLinguagem = document.getElementById("definicaoLinguagem");

function criarBloco(titulo, legenda) {
    const bloco = document.createElement("div");
    bloco.className = "bloco-resultado";

    const h3 = document.createElement("h3");
    h3.textContent = titulo;
    bloco.appendChild(h3);

    if (legenda) {
        const p = document.createElement("p");
        p.className = "legenda-conjunto";
        p.textContent = legenda;
        bloco.appendChild(p);
    }
    return bloco;
}

function renderizarChips(cadeias) {
    if (!cadeias || cadeias.length === 0) {
        const vazio = document.createElement("p");
        vazio.className = "legenda-conjunto";
        vazio.textContent = "Nenhuma cadeia no limite informado.";
        return vazio;
    }

    const container = document.createElement("div");
    container.className = "chips";

    cadeias.forEach((cadeia) => {
        const chip = document.createElement("span");
        chip.className = "chip" + (cadeia === "" ? " lambda" : "");
        chip.textContent = cadeia === "" ? "λ" : cadeia;
        container.appendChild(chip);
    });
    return container;
}

function renderizarSimbolosLinguagem(simbolos) {
    const bloco = criarBloco(
        "Símbolos da cadeia",
        "Lidos pelo tokenizador do núcleo, um token por símbolo de Σ."
    );

    if (!simbolos || simbolos.length === 0) {
        const vazio = document.createElement("p");
        vazio.className = "legenda-conjunto";
        vazio.textContent = "Nenhum símbolo (cadeia vazia).";
        bloco.appendChild(vazio);
        return bloco;
    }

    const tabela = document.createElement("table");
    tabela.className = "tabela-tokens";
    tabela.innerHTML = `
        <thead>
            <tr>
                <th>#</th>
                <th>Símbolo</th>
                <th>Posição</th>
            </tr>
        </thead>`;

    const tbody = document.createElement("tbody");
    simbolos.forEach((simbolo, indice) => {
        const tr = document.createElement("tr");

        const tdIndice = document.createElement("td");
        tdIndice.textContent = indice + 1;
        tr.appendChild(tdIndice);

        const tdLexema = document.createElement("td");
        tdLexema.className = "lexema";
        tdLexema.textContent = simbolo.lexema;
        tr.appendChild(tdLexema);

        const tdPosicao = document.createElement("td");
        tdPosicao.textContent = simbolo.posicao;
        tr.appendChild(tdPosicao);

        tbody.appendChild(tr);
    });
    tabela.appendChild(tbody);
    bloco.appendChild(tabela);
    return bloco;
}

function renderizarResultadoLinguagem(dados) {
    const section = document.getElementById("resultadoLinguagem");
    section.hidden = false;

    const resumo = document.getElementById("resumoLinguagem");
    resumo.innerHTML = "";

    const badge = document.createElement("span");
    badge.className = "badge " + (dados.valida ? "aceita" : "rejeitada");
    badge.textContent = dados.valida ? "✓ CADEIA VÁLIDA PARA Σ" : "✗ CADEIA INVÁLIDA PARA Σ";
    resumo.appendChild(badge);

    const linha = document.createElement("p");
    linha.className = "resumo-linha";
    linha.innerHTML = "<strong>Retorno:</strong> ";
    linha.appendChild(document.createTextNode(dados.mensagem || "-"));
    resumo.appendChild(linha);

    if (dados.alfabeto) {
        const info = document.createElement("p");
        info.className = "resumo-linha";
        info.innerHTML = `<strong>Σ:</strong> ${dados.alfabeto}
            &nbsp;|&nbsp; <strong>|Σ|:</strong> ${dados.quantidadeSimbolos}
            &nbsp;|&nbsp; <strong>Tamanho da cadeia:</strong> ${dados.tamanhoCadeia}`;
        resumo.appendChild(info);
    }

    if (dados.definicaoLinguagem) {
        const linhaL = document.createElement("p");
        linhaL.className = "resumo-linha";
        linhaL.innerHTML = "<strong>Linguagem:</strong> ";
        linhaL.appendChild(document.createTextNode(dados.definicaoLinguagem));
        resumo.appendChild(linhaL);
    }

    if (dados.pertenceALinguagem !== null && dados.pertenceALinguagem !== undefined) {
        const blocoL = document.createElement("p");
        blocoL.className = "resumo-linha";

        const badgeL = document.createElement("span");
        badgeL.className = "badge " + (dados.pertenceALinguagem ? "aceita" : "rejeitada");
        badgeL.textContent = dados.pertenceALinguagem ? "✓ CADEIA ∈ L" : "✗ CADEIA ∉ L";
        blocoL.appendChild(badgeL);

        if (dados.mensagemLinguagem) {
            blocoL.appendChild(document.createTextNode(" " + dados.mensagemLinguagem));
        }
        resumo.appendChild(blocoL);
    } else if (dados.mensagemLinguagem) {
        const erroL = document.createElement("div");
        erroL.className = "erro";
        erroL.textContent = "L: " + dados.mensagemLinguagem;
        resumo.appendChild(erroL);
    }

    const areaSimbolos = document.getElementById("simbolosLinguagem");
    areaSimbolos.innerHTML = "";
    areaSimbolos.appendChild(renderizarSimbolosLinguagem(dados.simbolos));

    const fechos = document.getElementById("fechosLinguagem");
    fechos.innerHTML = "";

    const blocoEstrela = criarBloco(
        `Σ* (comprimento ≤ ${dados.comprimentoMaximo})`,
        `${(dados.sigmaEstrela || []).length} cadeias, incluindo λ.`
    );
    blocoEstrela.appendChild(renderizarChips(dados.sigmaEstrela));
    fechos.appendChild(blocoEstrela);

    const blocoMais = criarBloco(
        `Σ+ (comprimento ≤ ${dados.comprimentoMaximo})`,
        `${(dados.sigmaMais || []).length} cadeias, sem λ.`
    );
    blocoMais.appendChild(renderizarChips(dados.sigmaMais));
    fechos.appendChild(blocoMais);

    if (dados.concatenacao !== null && dados.concatenacao !== undefined) {
        const blocoConcat = criarBloco("Concatenação", `${dados.cadeia} · ${outraCadeia.value} = ${dados.concatenacao === "" ? "λ" : dados.concatenacao}`);
        blocoConcat.appendChild(renderizarChips([dados.concatenacao]));
        fechos.appendChild(blocoConcat);
    }
}

async function analisarLinguagem() {
    const corpo = {
        sigma: sigma.value,
        cadeia: cadeiaLinguagem.value,
        outraCadeia: outraCadeia.value,
        comprimentoMaximo: comprimentoMaximo.value === "" ? null : Number(comprimentoMaximo.value),
        tipoLinguagem: tipoLinguagem.value === "" ? null : tipoLinguagem.value,
        linguagem: definicaoLinguagem.value,
    };

    btnAnalisarLinguagem.disabled = true;
    btnAnalisarLinguagem.textContent = "Analisando...";

    try {
        const resposta = await fetch("/api/linguagem/analisar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(corpo),
        });

        if (!resposta.ok) {
            throw new Error("Erro HTTP " + resposta.status + " — " + (await resposta.text()));
        }

        renderizarResultadoLinguagem(await resposta.json());
    } catch (erro) {
        const section = document.getElementById("resultadoLinguagem");
        section.hidden = false;
        document.getElementById("resumoLinguagem").innerHTML =
            `<div class="erro">Falha ao analisar: ${erro.message}</div>`;
        document.getElementById("simbolosLinguagem").innerHTML = "";
        document.getElementById("fechosLinguagem").innerHTML = "";
    } finally {
        btnAnalisarLinguagem.disabled = false;
        btnAnalisarLinguagem.textContent = "Analisar";
    }
}

btnAnalisarLinguagem.addEventListener("click", analisarLinguagem);

// ---------------------------------------------------------------------------
// Módulo 2 — Autômato Finito (AFD / AFN)
// ---------------------------------------------------------------------------

const btnAnalisarAutomato = document.getElementById("btnAnalisarAutomato");

function renderizarResultadoAutomato(dados, cadeiaTestada) {
    const section = document.getElementById("resultadoAutomato");
    section.hidden = false;

    const resumo = document.getElementById("resumoAutomato");
    resumo.innerHTML = "";

    const badge = document.createElement("span");
    badge.className = "badge " + (dados.aceita ? "aceita" : "rejeitada");
    badge.textContent = dados.aceita ? "✓ Cadeia ACEITA" : "✗ Cadeia REJEITADA";
    resumo.appendChild(badge);

    const pCadeia = document.createElement("p");
    pCadeia.className = "resumo-linha";
    pCadeia.innerHTML = `<strong>Cadeia testada:</strong> `;
    pCadeia.appendChild(document.createTextNode(cadeiaTestada === "" ? "λ (vazia)" : cadeiaTestada));
    resumo.appendChild(pCadeia);

    const pMsg = document.createElement("p");
    pMsg.className = "resumo-linha";
    pMsg.innerHTML = `<strong>Resultado:</strong> `;
    pMsg.appendChild(document.createTextNode(dados.mensagem || ""));
    resumo.appendChild(pMsg);

    if (dados.resumoAutomato) {
        const pDef = document.createElement("p");
        pDef.className = "resumo-linha";
        pDef.innerHTML = `<strong>Definição:</strong> `;
        pDef.appendChild(document.createTextNode(dados.resumoAutomato));
        resumo.appendChild(pDef);
    }

    const traceDiv = document.getElementById("traceAutomato");
    traceDiv.innerHTML = "";

    const linhas = (dados.trace || "").split("\n").filter((l) => l.trim().length > 0);
    if (linhas.length > 0) {
        const tabela = document.createElement("table");
        tabela.className = "tabela-passos";
        tabela.innerHTML = `
            <thead>
                <tr>
                    <th>Etapa</th>
                    <th>Transição / Evolução dos Estados</th>
                </tr>
            </thead>`;
        const tbody = document.createElement("tbody");
        linhas.forEach((linha, idx) => {
            const tr = document.createElement("tr");
            const tdIdx = document.createElement("td");
            tdIdx.textContent = String(idx);
            const tdDesc = document.createElement("td");
            tdDesc.className = "transicao-aplicada";
            tdDesc.textContent = linha.replace(/^Passo \d+:\s*/, "");
            tr.appendChild(tdIdx);
            tr.appendChild(tdDesc);
            tbody.appendChild(tr);
        });
        tabela.appendChild(tbody);
        traceDiv.appendChild(tabela);
    }
}

async function analisarAutomato() {
    const payload = {
        sigma: document.getElementById("sigmaAutomato").value.trim(),
        estados: document.getElementById("estadosAutomato").value.trim(),
        estadoInicial: document.getElementById("estadoInicialAutomato").value.trim(),
        estadosFinais: document.getElementById("estadosFinaisAutomato").value.trim(),
        transicoes: document.getElementById("transicoesAutomato").value.trim(),
        afn: document.getElementById("tipoAutomato").value === "afn",
        cadeia: document.getElementById("cadeiaAutomato").value,
    };

    if (!payload.sigma || !payload.estados || !payload.estadoInicial || !payload.transicoes) {
        alert("Preencha Σ, o conjunto de estados Q, o estado inicial q0 e as transições δ.");
        return;
    }

    btnAnalisarAutomato.disabled = true;
    btnAnalisarAutomato.textContent = "Analisando...";

    try {
        const resposta = await fetch("/api/automato/analisar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload),
        });

        if (!resposta.ok) {
            throw new Error("Erro HTTP " + resposta.status + " — " + (await resposta.text()));
        }

        const dados = await resposta.json();
        renderizarResultadoAutomato(dados, payload.cadeia);
    } catch (erro) {
        const section = document.getElementById("resultadoAutomato");
        section.hidden = false;
        document.getElementById("resumoAutomato").innerHTML = "";
        document.getElementById("traceAutomato").innerHTML =
            `<div class="erro">Falha ao analisar autômato: ${erro.message}</div>`;
    } finally {
        btnAnalisarAutomato.disabled = false;
        btnAnalisarAutomato.textContent = "Analisar";
    }
}

if (btnAnalisarAutomato) {
    btnAnalisarAutomato.addEventListener("click", analisarAutomato);
}
// ---------------------------------------------------------------------------
// Gramática Livre de Contexto (Módulo 3) — consome POST /api/glic/analisar
// ---------------------------------------------------------------------------

const btnAnalisarGlic = document.getElementById("btnAnalisarGlic");

function renderizarResultadoGlic(dados) {
    const section = document.getElementById("resultadoGlic");
    section.hidden = false;

    const resumo = document.getElementById("resumoGlic");
    resumo.innerHTML = "";

    const badge = document.createElement("span");
    badge.className = "badge " + (dados.pertence ? "aceita" : "rejeitada");
    badge.textContent = dados.pertence ? "✓ Cadeia ACEITA" : "✗ Cadeia REJEITADA";
    resumo.appendChild(badge);

    const linhaMsg = document.createElement("p");
    linhaMsg.className = "resumo-linha";
    linhaMsg.innerHTML = "<strong>Retorno:</strong> ";
    linhaMsg.appendChild(document.createTextNode(dados.mensagem || "-"));
    resumo.appendChild(linhaMsg);

    if (dados.resumoGramatica) {
        const linhaResumo = document.createElement("p");
        linhaResumo.className = "resumo-linha";
        linhaResumo.innerHTML = "<strong>Gramática:</strong> ";
        linhaResumo.appendChild(document.createTextNode(dados.resumoGramatica));
        resumo.appendChild(linhaResumo);
    }

    const areaTrace = document.getElementById("traceGlic");
    areaTrace.innerHTML = "";

    if (dados.trace) {
        const titulo = document.createElement("h3");
        titulo.textContent = "Derivação mais à esquerda";
        areaTrace.appendChild(titulo);

        const pre = document.createElement("pre");
        pre.style.whiteSpace = "pre-wrap";
        pre.textContent = dados.trace;
        areaTrace.appendChild(pre);
    }
}

async function analisarGlic() {
    const payload = {
        sigma: document.getElementById("sigmaGlic").value.trim(),
        variaveis: document.getElementById("variaveisGlic").value.trim(),
        simboloInicial: document.getElementById("simboloInicialGlic").value.trim(),
        transicoes: document.getElementById("transicoesGlic").value.trim(),
        cadeia: document.getElementById("cadeiaGlic").value,
    };

    if (!payload.sigma || !payload.variaveis || !payload.simboloInicial || !payload.transicoes) {
        alert("Preencha Σ, as variáveis V, o símbolo inicial S e as produções P.");
        return;
    }

    btnAnalisarGlic.disabled = true;
    btnAnalisarGlic.textContent = "Analisando...";

    try {
        const resposta = await fetch("/api/glic/analisar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload),
        });

        if (!resposta.ok) {
            throw new Error("Erro HTTP " + resposta.status + " — " + (await resposta.text()));
        }

        const dados = await resposta.json();
        renderizarResultadoGlic(dados);
    } catch (erro) {
        const section = document.getElementById("resultadoGlic");
        section.hidden = false;
        document.getElementById("resumoGlic").innerHTML = "";
        document.getElementById("traceGlic").innerHTML =
            `<div class="erro">Falha ao analisar: ${erro.message}</div>`;
    } finally {
        btnAnalisarGlic.disabled = false;
        btnAnalisarGlic.textContent = "Analisar";
    }
}

if (btnAnalisarGlic) {
    btnAnalisarGlic.addEventListener("click", analisarGlic);
}
// =======================================================
// Módulo 4 — Autômato com Pilha (AP)
// =======================================================
const TRANSICOES_AP_PADRAO = [
    { estadoAtual: "q0", simboloLido: "a", simboloTopo: "Z", novoEstado: "q0", simbolosEmpilhar: "AZ" },
    { estadoAtual: "q0", simboloLido: "a", simboloTopo: "A", novoEstado: "q0", simbolosEmpilhar: "AA" },
    { estadoAtual: "q0", simboloLido: "b", simboloTopo: "A", novoEstado: "q1", simbolosEmpilhar: "ε" },
    { estadoAtual: "q1", simboloLido: "b", simboloTopo: "A", novoEstado: "q1", simbolosEmpilhar: "ε" },
    { estadoAtual: "q1", simboloLido: "ε", simboloTopo: "Z", novoEstado: "q2", simbolosEmpilhar: "Z" },
];

const corpoTransicoesAP = document.getElementById("corpoTransicoesAP");

function adicionarLinhaTransicaoAP(t = {}) {
    const tr = document.createElement("tr");
    tr.innerHTML = `
        <td><input type="text" class="ap-estadoAtual" value="${t.estadoAtual || ""}" placeholder="q0"></td>
        <td><input type="text" class="ap-simboloLido" value="${t.simboloLido || ""}" placeholder="a ou ε"></td>
        <td><input type="text" class="ap-simboloTopo" value="${t.simboloTopo || ""}" placeholder="Z ou ε"></td>
        <td><input type="text" class="ap-novoEstado" value="${t.novoEstado || ""}" placeholder="q1"></td>
        <td><input type="text" class="ap-simbolosEmpilhar" value="${t.simbolosEmpilhar || ""}" placeholder="AZ ou ε"></td>
        <td><button type="button" class="btn-remover" title="Remover">×</button></td>
    `;
    tr.querySelector(".btn-remover").addEventListener("click", () => tr.remove());
    corpoTransicoesAP.appendChild(tr);
}

function coletarTransicoesAP() {
    const lista = [];
    corpoTransicoesAP.querySelectorAll("tr").forEach((tr) => {
        const t = {
            estadoAtual: tr.querySelector(".ap-estadoAtual").value.trim(),
            simboloLido: tr.querySelector(".ap-simboloLido").value.trim(),
            simboloTopo: tr.querySelector(".ap-simboloTopo").value.trim(),
            novoEstado: tr.querySelector(".ap-novoEstado").value.trim(),
            simbolosEmpilhar: tr.querySelector(".ap-simbolosEmpilhar").value.trim(),
        };
        if (t.estadoAtual || t.simboloLido || t.simboloTopo || t.novoEstado || t.simbolosEmpilhar) {
            lista.push(t);
        }
    });
    return lista;
}

function renderizarPilhaVisual(elementos) {
    const div = document.createElement("div");
    div.className = "pilha-visual";

    if (!elementos || elementos.length === 0) {
        const vazio = document.createElement("span");
        vazio.className = "pilha-vazia";
        vazio.textContent = "[vazia]";
        div.appendChild(vazio);
        return div;
    }

    elementos.forEach((simbolo, idx) => {
        const span = document.createElement("span");
        const ehTopo = idx === elementos.length - 1;
        span.className = "celula-pilha" + (ehTopo ? " topo" : "");
        span.textContent = simbolo;
        span.title = ehTopo ? "Topo da pilha" : "Base / corpo da pilha";
        div.appendChild(span);
    });

    return div;
}

function renderizarResultadoAP(dados) {
    const section = document.getElementById("resultadoAP");
    section.hidden = false;

    const resumo = document.getElementById("resumoAP");
    resumo.innerHTML = "";

    const badge = document.createElement("span");
    badge.className = "badge " + (dados.aceita ? "aceita" : "rejeitada");
    badge.textContent = dados.aceita ? "✓ Cadeia ACEITA" : "✗ Cadeia REJEITADA";
    resumo.appendChild(badge);

    if (dados.mensagem) {
        const p = document.createElement("p");
        p.className = "resumo-linha";
        p.innerHTML = "<strong>Retorno:</strong> ";
        p.appendChild(document.createTextNode(dados.mensagem));
        resumo.appendChild(p);
    }

    if (dados.estadoFinal) {
        const p = document.createElement("p");
        p.className = "resumo-linha";
        p.innerHTML = "<strong>Estado final:</strong> ";
        p.appendChild(document.createTextNode(dados.estadoFinal));
        resumo.appendChild(p);
    }

    const area = document.getElementById("areaPassosAP");
    area.innerHTML = "";

    if (!dados.passos || dados.passos.length === 0) return;

    const tabela = document.createElement("table");
    tabela.className = "tabela-passos";
    tabela.innerHTML = `
        <thead>
            <tr>
                <th>Passo</th>
                <th>Estado</th>
                <th>Leitura</th>
                <th>Restante</th>
                <th>Transição</th>
                <th>Operação na pilha</th>
                <th>Pilha (base → topo)</th>
            </tr>
        </thead>
    `;

    const tbody = document.createElement("tbody");
    dados.passos.forEach((p) => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${p.passo}</td>
            <td class="estado-atual-passo">${p.estadoAtual}</td>
            <td>${p.simboloLido}</td>
            <td><code>${p.cadeiaRestante}</code></td>
            <td class="transicao-aplicada">${p.transicao}</td>
            <td>${p.operacaoPilha}</td>
        `;
        const tdPilha = document.createElement("td");
        tdPilha.appendChild(renderizarPilhaVisual(p.pilha));
        tr.appendChild(tdPilha);
        tbody.appendChild(tr);
    });

    tabela.appendChild(tbody);
    area.appendChild(tabela);
}

if (corpoTransicoesAP) {
    TRANSICOES_AP_PADRAO.forEach(adicionarLinhaTransicaoAP);

    document.getElementById("btnAdicionarAP").addEventListener("click", () => {
        adicionarLinhaTransicaoAP();
    });

    document.getElementById("btnAnalisarAP").addEventListener("click", async () => {
        const finais = document.getElementById("estadosFinaisAP").value
            .split(",")
            .map((s) => s.trim())
            .filter(Boolean);

        const payload = {
            cadeia: document.getElementById("cadeiaAP").value,
            estadoInicial: document.getElementById("estadoInicialAP").value.trim(),
            estadosFinais: finais,
            simboloInicialPilha: document.getElementById("simboloInicialPilhaAP").value.trim(),
            transicoes: coletarTransicoesAP(),
        };

        try {
            const resp = await fetch("/api/ap/analisar", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload),
            });
            const dados = await resp.json();
            renderizarResultadoAP(dados);
        } catch (err) {
            renderizarResultadoAP({
                aceita: false,
                mensagem: "Erro ao comunicar com o servidor: " + err.message,
                passos: [],
            });
        }
    });
}