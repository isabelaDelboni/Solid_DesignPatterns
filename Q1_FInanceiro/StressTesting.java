public class StressTesting implements AlgoritmoRisco {
    @Override
    public String calcularMetrica(ContextoRisco contexto) {
        //Pega os dados
        String cenario = (String) contexto.obterParametro("stressScenario");
        double impacto = (double) contexto.obterParametro("impactFactor");
        
        //Formata eles
        return String.format("Teste de Estresse - Cenário: %s, Impacto Máximo: %.1f%%", 
                           cenario, impacto * 100);
    }
}