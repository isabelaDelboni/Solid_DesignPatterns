package Q3_Usina;

public class EstadoOperacaoNormal extends EstadoUsina {
    
    public EstadoOperacaoNormal(ReatorNuclear reactor) {
        super(reactor);
    }
    
    @Override
    public void onTemperaturaUpdate(double temp) {
        if (reactor.isModoManutencao()) return;
        
        System.out.println("Operação Normal - Temperatura: " + temp + "°C");
        
        //OPERACAO_NORMAL para ALERTA_AMARELO, se  a temperatura > 300°C
        if (temp > 300.0) {
            System.out.println("Temperatura crítica detectada: " + temp + "°C > 300°C");
            reactor.transicaoPara(new EstadoAlertaAmarelo(reactor));
        }
        
        //Volta para o desligado se temperatura estiver muito baixa
        if (temp < 30.0) {
            reactor.transicaoPara(new EstadoDesligado(reactor));
        }
    }
    
    @Override
    public void onPressaoUpdate(double pressao) {
        if (reactor.isModoManutencao()) return;
        
        //Pressão muito alta pode causar alerta
        if (pressao > 5.0) {
            System.out.println("Pressão crítica detectada: " + pressao + " > 5.0");
            reactor.transicaoPara(new EstadoAlertaAmarelo(reactor));
        }
    }
    
    @Override
    public void onNivelRadiacaoUpdate(double nivel) {
        if (reactor.isModoManutencao()) return;
        
        //Nível de radiação alto pode causar alerta
        if (nivel > 50.0) {
            System.out.println("Nível de radiação crítico: " + nivel + " > 50");
            reactor.transicaoPara(new EstadoAlertaAmarelo(reactor));
        }
    }
    
    @Override
    public void monitorar() {
        if (reactor.isModoManutencao()) return;
        
        //Monitoramento contínuo de todas as variáveis
        onTemperaturaUpdate(reactor.getTemperatura());
        onPressaoUpdate(reactor.getPressao());
        onNivelRadiacaoUpdate(reactor.getNivelRadiacao());
    }
    
    @Override
    public String getNome() {
        return "OPERACAO_NORMAL";
    }
}