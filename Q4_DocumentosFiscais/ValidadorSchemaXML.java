package Q4_DocumentosFiscais;

public class ValidadorSchemaXML extends ValidadorNFE {
    
    public ValidadorSchemaXML() {
        super("Validador de Schema XML");
        setTimeoutMillis(3000);
    }
    
    @Override
    protected ResultadoValidacao executarValidacao(DocumentoFiscal documento) {
        try {
            //Simula a validação XSD
            Thread.sleep(800);
            
            if (documento.getXml() == null || documento.getXml().isEmpty()) {
                return new ResultadoValidacao(false, "XML vazio ou nulo", true);
            }
            
            if (!documento.getXml().contains("<nfe>")) {
                return new ResultadoValidacao(false, "Estrutura XML inválida - tag <nfe> não encontrada", true);
            }
            
            documento.setSchemaValido(true);
            return new ResultadoValidacao(true, "Schema XML validado com sucesso contra XSD");
            
        } catch (InterruptedException e) {
            return new ResultadoValidacao(false, "Validação de schema interrompida");
        }
    }
}