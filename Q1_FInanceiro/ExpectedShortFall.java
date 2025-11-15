public class ExpectedShortFall implements AlgoritmoRisco {
    @Override
    public String calcularMetrica(ContextoRisco contexto) {
        //Pega o dado que preccisa
        double var = (double) contexto.obterParametro("varValue");
        double tailRisk = (double) contexto.obterParametro("tailRisk");
         
        //Faz o seu cálculo
        double es = var * (1 + tailRisk);
        return String.format("ES Calculado: $%.2f (Além do VaR: $%.2f)", es, var);
    }
}