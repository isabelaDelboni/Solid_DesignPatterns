package Q4_DocumentosFiscais;

public class ValidadorRegrasFiscais extends ValidadorNFE {
    
    public ValidadorRegrasFiscais() {
        super("Validador de Regras Fiscais");
        setTimeoutMillis(6000);
    }
    
    @Override
    protected ResultadoValidacao executarValidacao(DocumentoFiscal documento) {
        try {
            //Simula o cálculo de impostos
            Thread.sleep(2000);
            
            //chance de erro no cálculo 
            if (Math.random() < 0.10) {
                return new ResultadoValidacao(false, "Erro no cálculo de ICMS - valor divergente", false);
            }
            
            //chance de erro no calculo
            if (Math.random() < 0.05) {
                return new ResultadoValidacao(false, "Erro no cálculo de PIS/COFINS - base de cálculo inválida", false);
            }
            
            documento.setImpostosCalculados(true);
            return new ResultadoValidacao(true, "Regras fiscais validadas - impostos calculados corretamente");
            
        } catch (InterruptedException e) {
            return new ResultadoValidacao(false, "Cálculo fiscal interrompido");
        }
    }
}