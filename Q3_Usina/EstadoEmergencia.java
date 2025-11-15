package Q3_Usina;

public class EstadoEmergencia extends EstadoUsina {
    
    public EstadoEmergencia(ReatorNuclear reactor) {
        super(reactor);
        ativarProcedimentosEmergencia();
    }
    
    private void ativarProcedimentosEmergencia() {
        System.out.println("ESTADO DE EMERGÊNCIA ATIVADO");
        System.out.println("Ativando todos os sistemas de segurança...");
        System.out.println("Inserindo barras de controle de emergência...");
        System.out.println("Ativando sistema de resfriamento de emergência...");
        System.out.println("Isolando núcleo do reator...");
        System.out.println("Alertando equipe de resposta a emergências...");
        
        reactor.ativarTodosSistemasSeguranca();
    }
    
    @Override
    public void onTemperaturaUpdate(double temp) {
        //Em emergência a temperatura é monitorada
        System.out.println("Emergência - Temperatura: " + temp + "°C");
        
        if (temp > 600.0) {
            System.out.println("TEMPERATURA EXTREMA - RISCO DE FUSÃO DO NÚCLEO");
        }
    }
    
    @Override
    public void onPressaoUpdate(double pressao) {
        //Em emergência a pressão é monitorada
        System.out.println("Emergência - Pressão: " + pressao);
    }
    
    @Override
    public void onNivelRadiacaoUpdate(double nivel) {
        //Em emergência a radiação é monitorada
        System.out.println("Emergência - Radiação: " + nivel);
        
        if (nivel > 100.0) {
            System.out.println("NIVEL DE RADIAÇÃO EXTREMO - EVACUAÇÃO IMEDIATA");
        }
    }
    
    @Override
    public void monitorar() {
        //Estado final ele apenas monitora
        System.out.println("Monitoramento de Emergência Ativo");
        onTemperaturaUpdate(reactor.getTemperatura());
        onPressaoUpdate(reactor.getPressao());
        onNivelRadiacaoUpdate(reactor.getNivelRadiacao());
    }
    
    @Override
    public void ativarModoManutencao() {
        System.out.println("Modo manutenção NÃO DISPONÍVEL em estado de EMERGÊNCIA");
    }
    
    @Override
    public void desativarModoManutencao() {
        System.out.println("Modo manutenção NÃO DISPONÍVEL em estado de EMERGÊNCIA");
    }
    
    @Override
    public String getNome() {
        return "EMERGENCIA";
    }
}