package Q4_DocumentosFiscais;

public class ValidadorComCircuitBreaker extends ValidadorNFE {
    private CircuitBreaker circuitBreaker;
    
    public ValidadorComCircuitBreaker() {
        super("Circuit Breaker");
        this.circuitBreaker = new CircuitBreaker();
    }
    
    @Override
    public ResultadoValidacao validar(DocumentoFiscal documento) {
        if (!circuitBreaker.permitirExecucao()) {
            return new ResultadoValidacao(false, 
                "Sistema temporariamente indisponível. Circuit breaker ativado após " + 
                circuitBreaker.getFalhasConsecutivas() + " falhas.", true);
        }
        
        ResultadoValidacao resultado = super.validar(documento);
        
        //Atualiza o circuit breaker
        if (resultado.isSucesso()) {
            circuitBreaker.registrarSucesso();
        } else {
            circuitBreaker.registrarFalha();
        }
        
        return resultado;
    }
    
    @Override
    protected ResultadoValidacao executarValidacao(DocumentoFiscal documento) {
        return new ResultadoValidacao(true, "Circuit breaker - delegando para validadores");
    }
}