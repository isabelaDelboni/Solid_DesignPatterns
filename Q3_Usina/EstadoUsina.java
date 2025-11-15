package Q3_Usina;

public abstract class EstadoUsina {
    protected ReatorNuclear reactor;
    protected long tempoEntradaEstado;
    
    public EstadoUsina(ReatorNuclear reactor) {
        this.reactor = reactor;
        this.tempoEntradaEstado = System.currentTimeMillis();
    }
    
    //Métodos de monitoramento
    public abstract void onTemperaturaUpdate(double temp);
    public abstract void onPressaoUpdate(double pressao);
    public abstract void onNivelRadiacaoUpdate(double nivel);
    public abstract void monitorar();
    
    //Método de transição
    public void onFalhaResfriamento() {
        
    }
    
    //Métodos de modo manutenção
    public void ativarModoManutencao() {
        reactor.setModoManutencao(true);
        System.out.println("Modo manutenção ativado no estado: " + getNome());
    }
    
    public void desativarModoManutencao() {
        reactor.setModoManutencao(false);
        System.out.println("Modo manutenção desativado no estado: " + getNome());
    }
    
    public abstract String getNome();
    
    protected long getTempoNoEstado() {
        return System.currentTimeMillis() - tempoEntradaEstado;
    }
}