package Q4_DocumentosFiscais;

public class ValidadorCertificadoDigital extends ValidadorNFE {
    
    public ValidadorCertificadoDigital() {
        super("Validador de Certificado Digital");
        setTimeoutMillis(4000);
    }
    
    @Override
    protected ResultadoValidacao executarValidacao(DocumentoFiscal documento) {
        try {
            //Simulação de validação de certificado
            Thread.sleep(1200);
            
            //chance de certificado expirado
            if (Math.random() < 0.15) {
                return new ResultadoValidacao(false, "Certificado digital expirado", true);
            }
            
            //Chance de certificado revogado
            if (Math.random() < 0.05) {
                return new ResultadoValidacao(false, "Certificado digital revogado pela autoridade certificadora", true);
            }
            
            documento.setCertificadoValido(true);
            return new ResultadoValidacao(true, "Certificado digital válido (não expirado e não revogado)");
            
        } catch (InterruptedException e) {
            return new ResultadoValidacao(false, "Validação de certificado interrompida");
        }
    }
}