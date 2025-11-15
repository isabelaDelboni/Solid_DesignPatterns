package Q2_Bancario;

public class RespostaTransacao {
    private final String idTransacao;
    private final StatusTransacao status;
    private final String codigoAutorizacao;
    private final String mensagem;
    
    public RespostaTransacao(String idTransacao, StatusTransacao status, String codigoAutorizacao, String mensagem) {
        this.idTransacao = idTransacao;
        this.status = status;
        this.codigoAutorizacao = codigoAutorizacao;
        this.mensagem = mensagem;
    }
    
    //Getters
    public String getIdTransacao() { return idTransacao; }
    public StatusTransacao getStatus() { return status; }
    public String getCodigoAutorizacao() { return codigoAutorizacao; }
    public String getMensagem() { return mensagem; }
    
    public boolean isAprovada() {
        return status == StatusTransacao.AUTORIZADO;
    }
}