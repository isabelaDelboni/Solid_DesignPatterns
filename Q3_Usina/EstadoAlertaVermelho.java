package Q3_Usina;

public class EstadoAlertaVermelho extends EstadoUsina {
    private static final long TEMPO_MINIMO_ESTADO = 10000; //10 segundos mínimo
    
    public EstadoAlertaVermelho(ReatorNuclear reactor) {
        super(reactor);
        System.out.println("ALERTA VERMELHO ATIVADO - Procedimentos de segurança iniciados");
    }
    
    @Override
    public void onTemperaturaUpdate(double temp) {
        if (reactor.isModoManutencao()) {
            System.out.println("Modo manutenção ativo em ALERTA VERMELHO");
            return;
        }
        
        System.out.println("Alerta Vermelho - Temperatura: " + temp + "°C");
        
        //Prevenção, não permite sair do alerta vermelho muito rápido
        long tempoNoEstado = getTempoNoEstado();
        if (tempoNoEstado < TEMPO_MINIMO_ESTADO) {
            System.out.println("Aguardando estabilização mínima: " + 
                             (TEMPO_MINIMO_ESTADO - tempoNoEstado)/1000 + "s restantes");
            return;
        }
        
        //Transição reversa, ALERTA_VERMELHO para ALERTA_AMARELO
        if (temp < 350.0 && reactor.getPressao() < 4.0 && 
            reactor.isSistemaResfriamentoAtivo() && reactor.getNivelRadiacao() < 40.0) {
            System.out.println("Condições melhorando - Voltando para Alerta Amarelo");
            reactor.transicaoPara(new EstadoAlertaAmarelo(reactor));
        }
    }
    
    @Override
    public void onPressaoUpdate(double pressao) {
        //No alerta vermelho, mudanças de pressão são monitoradas
        System.out.println("Alerta Vermelho - Pressão: " + pressao);
    }
    
    @Override
    public void onNivelRadiacaoUpdate(double nivel) {
        //No alerta vermelho, radiação é monitorada
        System.out.println("Alerta Vermelho - Radiação: " + nivel);
    }
    
    @Override
    public void onFalhaResfriamento() {
        //ALERTA_VERMELHO para EMERGENCIA, se o sistema de resfriamento falhar
        if (reactor.jaPassouPorAlertaVermelho()) {
            System.out.println("FALHA NO SISTEMA DE RESFRIAMENTO - ATIVANDO EMERGÊNCIA");
            reactor.transicaoPara(new EstadoEmergencia(reactor));
        }
    }
    
    @Override
    public void monitorar() {
        if (reactor.isModoManutencao()) {
            System.out.println("Modo manutenção ativo em ALERTA VERMELHO");
            return;
        }
        
        //Monitoramento contínuo
        onTemperaturaUpdate(reactor.getTemperatura());
        onPressaoUpdate(reactor.getPressao());
        onNivelRadiacaoUpdate(reactor.getNivelRadiacao());
        
        //Verificação automática de falha de resfriamento
        if (!reactor.isSistemaResfriamentoAtivo()) {
            onFalhaResfriamento();
        }
    }
    
    @Override
    public void ativarModoManutencao() {
        super.ativarModoManutencao();
        System.out.println("ALERTA VERMELHO - Modo manutenção ativado com procedimentos críticos");
    }
    
    @Override
    public String getNome() {
        return "ALERTA_VERMELHO";
    }
}