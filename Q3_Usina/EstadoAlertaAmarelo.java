package Q3_Usina;

public class EstadoAlertaAmarelo extends EstadoUsina {
    private long inicioTemperaturaAlta;
    private boolean temperaturaAltaIniciada;
    private boolean contagemAtiva;
    
    public EstadoAlertaAmarelo(ReatorNuclear reactor) {
        super(reactor);
        this.temperaturaAltaIniciada = false;
        this.contagemAtiva = false;
    }
    
    @Override
    public void onTemperaturaUpdate(double temp) {
        if (reactor.isModoManutencao()) {
            cancelarContagem();
            return;
        }
        
        System.out.println("Alerta Amarelo - Temperatura: " + temp + "°C");
        
        //ALERTA_AMARELO para ALERTA_VERMELHO, se a temperatura > 400°C por mais de 30 segundos
        if (temp > 400.0) {
            if (!temperaturaAltaIniciada) {
                inicioTemperaturaAlta = System.currentTimeMillis();
                temperaturaAltaIniciada = true;
                System.out.println("Iniciando contagem de 30 segundos para Alerta Vermelho...");
                iniciarContagemParaVermelho();
            } else {
                long tempoAcimaLimite = System.currentTimeMillis() - inicioTemperaturaAlta;
                System.out.println("Temperatura > 400°C há " + (tempoAcimaLimite/1000) + " segundos");
                
                if (tempoAcimaLimite > 30000 && !contagemAtiva) {
                    System.out.println("30 segundos completos - Ativando ALERTA VERMELHO");
                    reactor.transicaoPara(new EstadoAlertaVermelho(reactor));
                    return;
                }
            }
        } else {
            //Temperatura baixou, reseta contagem
            if (temperaturaAltaIniciada) {
                System.out.println("Temperatura normalizada, cancelando contagem");
                cancelarContagem();
            }
        }
        
        //Transição reversa ALERTA_AMARELO para OPERACAO_NORMAL
        if (temp <= 300.0 && reactor.getPressao() <= 3.0 && reactor.getNivelRadiacao() <= 30.0) {
            System.out.println("Condições normalizadas - Voltando para Operação Normal");
            reactor.transicaoPara(new EstadoOperacaoNormal(reactor));
        }
    }
    
    private void iniciarContagemParaVermelho() {
        contagemAtiva = true;
        new Thread(() -> {
            try {
                Thread.sleep(30000); //30 segundos
                if (contagemAtiva && reactor.getEstadoAtual() instanceof EstadoAlertaAmarelo) {
                    //Verifica se ainda está acima de 400°C após 30 segundos
                    if (reactor.getTemperatura() > 400.0) {
                        System.out.println("CONTAGEM COMPLETA - Transição para ALERTA VERMELHO");
                        reactor.transicaoPara(new EstadoAlertaVermelho(reactor));
                        reactor.marcarJaPassouPorAlertaVermelho();
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("Contagem interrompida");
            }
            contagemAtiva = false;
        }).start();
    }
    
    private void cancelarContagem() {
        contagemAtiva = false;
        temperaturaAltaIniciada = false;
        System.out.println("Contagem para alerta vermelho cancelada");
    }
    
    @Override
    public void onPressaoUpdate(double pressao) {
        if (reactor.isModoManutencao()) return;
        
        //Pressão muito crítica pode acelerar transições
        if (pressao > 7.0) {
            System.out.println("Pressão extremamente crítica: " + pressao);
            reactor.transicaoPara(new EstadoAlertaVermelho(reactor));
        }
    }
    
    @Override
    public void onNivelRadiacaoUpdate(double nivel) {
        if (reactor.isModoManutencao()) return;
        
        //Radiação muito alta pode causar transição direta
        if (nivel > 80.0) {
            System.out.println("Nível de radiação extremamente alto: " + nivel);
            reactor.transicaoPara(new EstadoAlertaVermelho(reactor));
        }
    }
    
    @Override
    public void monitorar() {
        if (reactor.isModoManutencao()) return;
        
        //Monitoramento contínuo
        onTemperaturaUpdate(reactor.getTemperatura());
        onPressaoUpdate(reactor.getPressao());
        onNivelRadiacaoUpdate(reactor.getNivelRadiacao());
    }
    
    @Override
    public void ativarModoManutencao() {
        super.ativarModoManutencao();
        cancelarContagem();
    }
    
    @Override
    public String getNome() {
        return "ALERTA_AMARELO";
    }
}