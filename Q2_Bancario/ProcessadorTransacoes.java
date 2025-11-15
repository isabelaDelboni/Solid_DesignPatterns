package Q2_Bancario;

public interface ProcessadorTransacoes {
    RespostaTransacao autorizar(String cartao, double valor, String moeda);
    StatusTransacao obterStatus(String idTransacao);
}