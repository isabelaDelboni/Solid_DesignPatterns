package Q4_DocumentosFiscais;

public class ResultadoValidacao {
    private boolean sucesso;
    private String mensagem;
    private boolean deveInterromper;
    private String validador;
    
    public ResultadoValidacao(boolean sucesso, String mensagem) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
        this.deveInterromper = !sucesso; //Falhas interrompem
    }
    
    public ResultadoValidacao(boolean sucesso, String mensagem, boolean deveInterromper) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
        this.deveInterromper = deveInterromper;
    }
    
    //Getters e Setters
    public boolean isSucesso() { return sucesso; }
    public String getMensagem() { return mensagem; }
    public boolean isDeveInterromper() { return deveInterromper; }
    public void setDeveInterromper(boolean deveInterromper) { this.deveInterromper = deveInterromper; }
    public String getValidador() { return validador; }
    public void setValidador(String validador) { this.validador = validador; }
}