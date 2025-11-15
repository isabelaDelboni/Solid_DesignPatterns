package Q4_DocumentosFiscais;

import java.util.UUID;

public class ValidadorBancoDados extends ValidadorNFE implements ValidadorComRollback {
    private boolean fezInsercao = false;
    private String idInserido;
    
    public ValidadorBancoDados() {
        super("Validador de Banco de Dados");
        setTimeoutMillis(3000);
    }
    
    @Override
    protected ResultadoValidacao executarValidacao(DocumentoFiscal documento) {
        try {
            //Simulação de verificação de duplicidade
            Thread.sleep(800);
            
            //Cchance de duplicidade
            if (Math.random() < 0.03) {
                return new ResultadoValidacao(false, "Número de NF-e duplicado no banco de dados", true);
            }
            
            //Simulaa inserção no banco
            fezInsercao = true;
            idInserido = "DB_" + documento.getNumero() + "_" + UUID.randomUUID().toString();
            documento.setRegistradoBanco(true);
            documento.getDadosAdicionais().put("idBancoDados", idInserido);
            
            System.out.println("Inserido no BD com ID: " + idInserido);
            
            return new ResultadoValidacao(true, "Documento registrado no banco de dados sem duplicidade");
            
        } catch (InterruptedException e) {
            return new ResultadoValidacao(false, "Operação no banco de dados interrompida");
        }
    }
    
    @Override
    public void executarRollback() {
        if (fezInsercao) {
            System.out.println("Executando ROLLBACK da inserção no BD: " + idInserido);
            //Remove do banco
            fezInsercao = false;
            idInserido = null;
        }
    }
    
    @Override
    public boolean fezAlteracao() {
        return fezInsercao;
    }
}