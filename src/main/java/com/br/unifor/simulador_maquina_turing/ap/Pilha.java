package com.br.unifor.simulador_maquina_turing.ap;

import java.util.ArrayList;
import java.util.List;

public class Pilha {
    private final List<String> elementos = new ArrayList<>();

    public void empilhar(String simbolo) {
        if (simbolo != null && !simbolo.isEmpty()) {
            elementos.add(simbolo);
        }
    }

    public String desempilhar() {
        if (estaVazia()) {
            return null;
        }
        return elementos.remove(elementos.size() - 1);
    }

    public String topo() {
        if (estaVazia()) {
            return null;
        }
        return elementos.get(elementos.size() - 1);
    }

    public boolean estaVazia() {
        return elementos.isEmpty();
    }

    /** Retorna cópia dos elementos da base (índice 0) até o topo (último índice). */
    public List<String> copiarElementos() {
        return new ArrayList<>(elementos);
    }
}