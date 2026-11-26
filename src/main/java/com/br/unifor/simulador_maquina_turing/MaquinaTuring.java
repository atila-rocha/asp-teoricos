package com.br.unifor.simulador_maquina_turing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public class MaquinaTuring {
    private String estadoAtual;
    private String estadoFinal;
    private Fita fita;
    private List<Transicao> transicaos = new ArrayList<>();
    private boolean aceita = false; // indica se a máquina chegou ao estado final

    public MaquinaTuring(String estadoAtual, String estadoFinal, Fita fita) {
        this.estadoAtual = estadoAtual;
        this.estadoFinal = estadoFinal;
        this.fita = fita;
    }

    public void adicionarTransicao(Transicao transicao){
        transicaos.add(transicao);
    }

    public List<Passo> executar(){
        int passo =0;
        List<Passo> passos = new ArrayList<>();

        while(!estadoAtual.equals(estadoFinal)){
            char simbolo = fita.ler();

            Optional<Transicao> transicaoEntrada = transicaos.stream().filter(transicao -> transicao.getEstadoAtual().equals(estadoAtual)&&transicao.getSimboloLido()==simbolo).findFirst();

            if (transicaoEntrada.isEmpty()){
                // System.out.println("Máquina parou sem transição válida!");
                aceita = false;
                break;
            }

            Transicao t = transicaoEntrada.get();

            // System.out.println("Passo: "+passo);
            // System.out.println("Estado Atual: "+estadoAtual);
            // System.out.println("Símbolo lido: "+simbolo);
            // System.out.println("Fita: "+fita.conteudo());
            // System.out.println("Cabecote: "+fita.getCabecote());
            // System.out.println("=====================================================");

            // captura o passo da simulação para ser exposto via REST
            passos.add(new Passo(passo, estadoAtual, simbolo, fita.conteudo(), fita.getCabecote(), t));

            fita.escrever(t.getSimboloEscrito());
            fita.mover(t.getMovimento());
            estadoAtual=t.getNovoEstado();
            passo++;
        }
        // System.out.println("Máquina Finalizada!");
        // System.out.println("Estado Final: "+estadoAtual);
        // System.out.println("Fita final: ");

        aceita = estadoAtual.equals(estadoFinal);
        return passos;
    }

    // getters adicionados para expor o resultado via REST
    public String getEstadoAtual() {
        return estadoAtual;
    }

    public String getEstadoFinal() {
        return estadoFinal;
    }

    public Fita getFita() {
        return fita;
    }

    public boolean isAceita() {
        return aceita;
    }
}
