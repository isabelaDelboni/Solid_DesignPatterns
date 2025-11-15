package Q3_Usina;

public class EstadoDesligado extends EstadoUsina {
    
    public EstadoDesligado(ReatorNuclear reactor) {
        super(reactor);
    }
    
    @Override
    public void onTemperaturaUpdate(double temp) {
        if (reactor.isModoManutencao()) return;
        
        //Condição para ligar, temperatura estável
        if (temp > 50 && temp < 100) {
            reactor.transicaoPara(new EstadoOperacaoNormal(reactor));
        }
    }
    
    @Override
    public void onPressaoUpdate(double pressao) {
        //No estado desligado a pressão não causa transições
    }
    
    @Override
    public void onNivelRadiacaoUpdate(double nivel) {
        //No estado desligado a radiação não causa transições
    }
    
    @Override
    public void monitorar() {
        if (reactor.isModoManutencao()) return;
        
        //Verifica as condições para ligar automaticamente
        if (reactor.getTemperatura() > 50 && reactor.getTemperatura() < 100 &&
            reactor.getPressao() > 1.0 && reactor.getPressao() < 2.0) {
            reactor.transicaoPara(new EstadoOperacaoNormal(reactor));
        }
    }
    
    @Override
    public String getNome() {
        return "DESLIGADO";
    }
}