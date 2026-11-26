// Consome o endpoint REST: POST /api/simular

// Transições de exemplo
const TRANSICOES_PADRAO = [
    { estadoAtual: "q0", simboloLido: "0", novoEstado: "q0", simboloEscrito: "0", movimento: "R" },
    { estadoAtual: "q0", simboloLido: "1", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
    { estadoAtual: "q1", simboloLido: "0", novoEstado: "q1", simboloEscrito: "0", movimento: "R" },
    { estadoAtual: "q1", simboloLido: "B", novoEstado: "q2", simboloEscrito: "B", movimento: "R" },
    { estadoAtual: "q2", simboloLido: "B", novoEstado: "q3", simboloEscrito: "B", movimento: "R" },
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
        // envia linhas completamente preenchidas
        if (t.estadoAtual && t.simboloLido && t.novoEstado && t.simboloEscrito && t.movimento) {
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

function renderizarPassos(passos) {
    const container = document.createElement("div");

    if (!passos || passos.length === 0) {
        const p = document.createElement("p");
        p.textContent = "Nenhum passo executado (a máquina pode já ter iniciado no estado final).";
        container.appendChild(p);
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

    const linha1 = document.createElement("p");
    linha1.className = "resumo-linha";
    linha1.innerHTML = `<strong>Estado final:</strong> ${dados.estadoFinal}`;
    resumo.appendChild(linha1);

    const linha2 = document.createElement("p");
    linha2.className = "resumo-linha";
    linha2.innerHTML = "<strong>Fita final:</strong> ";
    linha2.appendChild(document.createTextNode(dados.fitaFinal));
    resumo.appendChild(linha2);

    const areaPassos = document.getElementById("areaPassos");
    areaPassos.innerHTML = "";
    areaPassos.appendChild(renderizarPassos(dados.passos));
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
