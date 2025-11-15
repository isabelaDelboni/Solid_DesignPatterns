public class FabricaAlgoritmoRisco {
    public static AlgoritmoRisco criarAlgoritmo(TipoAlgoritmo tipo) {
        switch (tipo) {
            case VAR: return new ValueAtRisk();
            case ES: return new ExpectedShortFall();
            case STRESS_TEST: return new StressTesting();
            default: throw new IllegalArgumentException("Algoritmo não suportado");
        }
    }
}