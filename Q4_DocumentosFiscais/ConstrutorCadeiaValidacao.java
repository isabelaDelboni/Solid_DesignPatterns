package Q4_DocumentosFiscais;

public class ConstrutorCadeiaValidacao {
    public static ValidadorNFE construirCadeiaCompleta() {
        ValidadorNFE validador = new ValidadorComCircuitBreaker();
        
        ValidadorNFE schema = new ValidadorSchemaXML();
        ValidadorNFE certificado = new ValidadorCertificadoDigital();
        ValidadorNFE fiscal = new ValidadorRegrasFiscais();
        ValidadorNFE banco = new ValidadorBancoDados();
        ValidadorNFE sefaz = new ValidadorSefaz();
        
        schema.setProximo(certificado);
        certificado.setProximo(fiscal);
        fiscal.setProximo(banco);
        banco.setProximo(sefaz);
        
        return schema;
    }
}
