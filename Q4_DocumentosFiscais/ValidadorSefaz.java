package Q4_DocumentosFiscais;

public class ValidadorSefaz extends ValidadorNFE {
    
    public ValidadorSefaz() {
        super("Validador SEFAZ");
        setTimeoutMillis(10000); //Timeout 
    }
    
    @Override
    protected ResultadoValidacao executarValidacao(DocumentoFiscal documento) {
        try {
            //Simula a consulta web service SEFAZ
            Thread.sleep(3000);
            
            //Chance de rejeição pela SEFAZ
            if (Math.random() < 0.08) {
                return new ResultadoValidacao(false, "SEFAZ: Documento rejeitado - inconsistência fiscal identificada", true);
            }
            
            //Chance de serviço indisponível
            if (Math.random() < 0.02) {
                return new ResultadoValidacao(false, "SEFAZ: Serviço temporariamente indisponível", false);
            }
            
            documento.setConsultadoSefaz(true);
            String numeroProtocolo = "SEFAZ_" + System.currentTimeMillis();
            documento.getDadosAdicionais().put("protocoloAutorizacao", numeroProtocolo);
            
            return new ResultadoValidacao(true, "SEFAZ: Autorizado - Protocolo " + numeroProtocolo);
            
        } catch (InterruptedException e) {
            return new ResultadoValidacao(false, "Consulta SEFAZ interrompida");
        }
    }
}