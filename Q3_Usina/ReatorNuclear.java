package Q3_Usina;

import java.util.*;

public class ReatorNuclear {
    private EstadoUsina estadoAtual;
    private boolean modoManutencao;
    private double temperatura;
    private double pressao;
    private double nivelRadiacao;
    private boolean sistemaResfriamentoAtivo;
    private boolean jaPassouPorAlertaVermelho;
    private List<String> historicoTransicoes;
    
    public ReatorNuclear() {
        this.estadoAtual = new EstadoDesligado(this);
        this.sistemaResfriamentoAtivo = true;
        this.jaPassouPorAlertaVermelho = false;
        this.historicoTransicoes = new ArrayList<>();
        registrarTransicao("INICIO", "DESLIGADO");
    }
    
    //Métodos de transição
    public void transicaoPara(EstadoUsina novoEstado) {
        if (modoManutencao && !(novoEstado instanceof EstadoEmergencia)) {
            System.out.println("Transição bloqueada - Sistema em modo manutenção");
            return;
        }
        
        String estadoAnterior = estadoAtual.getNome();
        estadoAtual = novoEstado;
        String novoEstadoNome = novoEstado.getNome();
        
        registrarTransicao(estadoAnterior, novoEstadoNome);
        System.out.println("Transição: " + estadoAnterior + " → " + novoEstadoNome);
    }
    
    public void registrarTransicao(String de, String para) {
        String transacao = String.format("[%s] %s -> %s", 
            new Date(), de, para);
        historicoTransicoes.add(transacao);
    }
    
    //Métodos de segurança
    public void ativarTodosSistemasSeguranca() {
        System.out.println("Ativando todos os sistemas de segurança...");
        sistemaResfriamentoAtivo = true; //Forçaa ativação do resfriamento
    }
    
    public void simularFalhaResfriamento() {
        System.out.println("SIMULAÇÃO: Falha no sistema de resfriamento");
        sistemaResfriamentoAtivo = false;
        estadoAtual.onFalhaResfriamento();
    }
    
    //Getters e Setters
    public EstadoUsina getEstadoAtual() { return estadoAtual; }
    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { 
        this.temperatura = temperatura; 
        estadoAtual.onTemperaturaUpdate(temperatura);
    }
    public double getPressao() { return pressao; }
    public void setPressao(double pressao) { 
        this.pressao = pressao; 
        estadoAtual.onPressaoUpdate(pressao);
    }
    public double getNivelRadiacao() { return nivelRadiacao; }
    public void setNivelRadiacao(double nivelRadiacao) { 
        this.nivelRadiacao = nivelRadiacao; 
        estadoAtual.onNivelRadiacaoUpdate(nivelRadiacao);
    }
    public boolean isModoManutencao() { return modoManutencao; }
    public void setModoManutencao(boolean modoManutencao) { this.modoManutencao = modoManutencao; }
    public boolean isSistemaResfriamentoAtivo() { return sistemaResfriamentoAtivo; }
    public void setSistemaResfriamentoAtivo(boolean ativo) { this.sistemaResfriamentoAtivo = ativo; }
    public boolean jaPassouPorAlertaVermelho() { return jaPassouPorAlertaVermelho; }
    public void marcarJaPassouPorAlertaVermelho() { this.jaPassouPorAlertaVermelho = true; }
    public List<String> getHistoricoTransicoes() { return new ArrayList<>(historicoTransicoes); }
    
    public void monitorar() {
        estadoAtual.monitorar();
    }
    
    public void ativarModoManutencao() {
        estadoAtual.ativarModoManutencao();
    }
    
    public void desativarModoManutencao() {
        estadoAtual.desativarModoManutencao();
    }
}