public class MotorRisco {
    private static MotorRisco instancia;
    private AlgoritmoRisco algoritmoAtual;
    
    private MotorRisco() {
        //Algoritmo padrão
        this.algoritmoAtual = FabricaAlgoritmoRisco.criarAlgoritmo(TipoAlgoritmo.VAR);
    }
    
    //Singleton, apenas uma instância do Motor
    public static MotorRisco getInstancia() {
        if (instancia == null) {
            instancia = new MotorRisco();
        }
        return instancia;
    }
    
    //Strategy, troca o algoritmo
    public void definirAlgoritmo(AlgoritmoRisco algoritmo) {
        this.algoritmoAtual = algoritmo;
        System.out.println("Algoritmo alterado para: " + algoritmo.getClass().getSimpleName());
    }
    
    //Cálculo com o algoritmo atual
    public String executarCalculo(ContextoRisco contexto) {
        return algoritmoAtual.calcularMetrica(contexto);
    }
}