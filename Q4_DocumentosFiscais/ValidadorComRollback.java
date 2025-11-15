package Q4_DocumentosFiscais;

public interface ValidadorComRollback {
    void executarRollback();
    boolean fezAlteracao();
}