package Q4_DocumentosFiscais;

public class CircuitBreaker {
    private int falhasConsecutivas = 0;
    private static final int LIMITE_FALHAS = 3;
    private long ultimaFalhaTime = 0;
    private static final long TEMPO_RESET_CIRCUITO = 60000; //1 minuto
    private boolean circuitoAberto = false;
    
    public void registrarSucesso() {
        falhasConsecutivas = 0;
        circuitoAberto = false;
    }
    
    public void registrarFalha() {
        falhasConsecutivas++;
        ultimaFalhaTime = System.currentTimeMillis();
        
        if (falhasConsecutivas >= LIMITE_FALHAS) {
            circuitoAberto = true;
            System.out.println("CIRCUIT BREAKER ABERTO: " + LIMITE_FALHAS + " falhas consecutivas");
        }
    }
    
    public boolean permitirExecucao() {
        if (!circuitoAberto) {
            return true;
        }
        
        long tempoDesdeFalha = System.currentTimeMillis() - ultimaFalhaTime;
        if (tempoDesdeFalha > TEMPO_RESET_CIRCUITO) {
            circuitoAberto = false;
            falhasConsecutivas = 0;
            System.out.println("Circuit breaker reaberto após timeout");
            return true;
        }
        
        System.out.println("Circuit breaker bloqueando execução");
        return false;
    }
    
    public boolean isCircuitoAberto() {
        return circuitoAberto;
    }
    
    public int getFalhasConsecutivas() {
        return falhasConsecutivas;
    }
}
