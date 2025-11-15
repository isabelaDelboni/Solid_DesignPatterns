package Q4_DocumentosFiscais;

import java.util.*;

public class GerenciadorValidacaoNFE {
    private ValidadorNFE primeiroValidador;
    private List<ValidadorComRollback> validadoresComRollback;
    
    public GerenciadorValidacaoNFE() {
        this.validadoresComRollback = new ArrayList<>();
        construirCadeia();
    }
    
    private void construirCadeia() {
        //Cria os validadores com timeouts específicos
        ValidadorNFE schema = new ValidadorSchemaXML();
        ValidadorNFE certificado = new ValidadorCertificadoDigital();  
        ValidadorNFE fiscal = new ValidadorRegrasFiscais();
        ValidadorBancoDados banco = new ValidadorBancoDados();
        ValidadorNFE sefaz = new ValidadorSefaz();
        
        //Configura os timeouts individuais
        schema.setTimeoutMillis(3000);
        certificado.setTimeoutMillis(4000);
        fiscal.setTimeoutMillis(6000);
        banco.setTimeoutMillis(3000);
        sefaz.setTimeoutMillis(10000);
        
        //Registra os validadores com rollback
        validadoresComRollback.add(banco);
        
        //Constrói cadeia, Schema → Certificado → Fiscal → Banco → SEFAZ
        schema.setProximo(certificado);
        certificado.setProximo(fiscal);
        fiscal.setProximo(banco);
        banco.setProximo(sefaz);
        
        //Envolve com circuit breaker
        ValidadorComCircuitBreaker circuitBreaker = new ValidadorComCircuitBreaker();
        circuitBreaker.setProximo(schema);
        
        this.primeiroValidador = circuitBreaker;
    }
    
    public ResultadoValidacao validarDocumento(DocumentoFiscal documento) {
        System.out.println("\nINICIANDO VALIDAÇÃO DE NF-e: " + documento.getNumero());
        
        //Reseta estado do documento
        resetarEstadoDocumento(documento);
        
        ResultadoValidacao resultado = primeiroValidador.validar(documento);
        
        //Se houve falha e algum validador fez alterações e executa rollback
        if (!resultado.isSucesso()) {
            executarRollbackGlobal();
        }
        
        System.out.println("VALIDAÇÃO CONCLUÍDA: " + (resultado.isSucesso() ? "APROVADA" : "REJEITADA"));
        System.out.println("RESULTADO FINAL: " + resultado.getMensagem());
        
        return resultado;
    }
    
    private void resetarEstadoDocumento(DocumentoFiscal documento) {
        documento.setSchemaValido(false);
        documento.setCertificadoValido(false);
        documento.setImpostosCalculados(false);
        documento.setRegistradoBanco(false);
        documento.setConsultadoSefaz(false);
        documento.getDadosAdicionais().clear();
    }
    
    private void executarRollbackGlobal() {
        System.out.println("\nExecutando rollback global...");
        for (ValidadorComRollback validador : validadoresComRollback) {
            if (validador.fezAlteracao()) {
                validador.executarRollback();
            }
        }
        System.out.println("Rollback global concluído");
    }
}