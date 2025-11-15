package Q4_DocumentosFiscais;

import java.util.HashMap;
import java.util.Map;

public class DocumentoFiscal {
    private String xml;
    private String numero;
    private boolean schemaValido;
    private boolean certificadoValido;
    private boolean impostosCalculados;
    private boolean registradoBanco;
    private boolean consultadoSefaz;
    private Map<String, Object> dadosAdicionais;
    
    public DocumentoFiscal() {
        this.dadosAdicionais = new HashMap<>();
    }
    
    //Getters e Setters
    public String getXml() { return xml; }
    public void setXml(String xml) { this.xml = xml; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public boolean isSchemaValido() { return schemaValido; }
    public void setSchemaValido(boolean schemaValido) { this.schemaValido = schemaValido; }
    public boolean isCertificadoValido() { return certificadoValido; }
    public void setCertificadoValido(boolean certificadoValido) { this.certificadoValido = certificadoValido; }
    public boolean isImpostosCalculados() { return impostosCalculados; }
    public void setImpostosCalculados(boolean impostosCalculados) { this.impostosCalculados = impostosCalculados; }
    public boolean isRegistradoBanco() { return registradoBanco; }
    public void setRegistradoBanco(boolean registradoBanco) { this.registradoBanco = registradoBanco; }
    public boolean isConsultadoSefaz() { return consultadoSefaz; }
    public void setConsultadoSefaz(boolean consultadoSefaz) { this.consultadoSefaz = consultadoSefaz; }
    public Map<String, Object> getDadosAdicionais() { return dadosAdicionais; }
}