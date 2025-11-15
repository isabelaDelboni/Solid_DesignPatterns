import java.util.HashMap;
import java.util.Map;

public class ContextoRisco {
    //Para guardar pares de valor
    private Map<String, Object> parametros;
    
    public ContextoRisco() {
        this.parametros = new HashMap<>();
    }
    
    public void adicionarParametro(String chave, Object valor) {
        parametros.put(chave, valor);
    }
    
    public Object obterParametro(String chave) {
        return parametros.get(chave);
    }
}