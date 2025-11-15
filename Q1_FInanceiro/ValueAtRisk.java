public class ValueAtRisk implements AlgoritmoRisco {
    @Override
    public String calcularMetrica(ContextoRisco contexto) {
        //Pega os dados que precisa do contexto
        double portfolio = (double) contexto.obterParametro("portfolioValue");
        double volatilidade = (double) contexto.obterParametro("volatility");
        double confianca = (double) contexto.obterParametro("confidenceLevel");
        
        //Faz o cálculo
        double var = portfolio * volatilidade * confianca;
        return String.format("VaR Calculado: $%.2f (Portfolio: $%.2f, Vol: %.2f%%)", var, portfolio, volatilidade * 100);
    }
}