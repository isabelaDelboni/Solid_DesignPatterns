package Q4_DocumentosFiscais;

import java.util.concurrent.*;

public abstract class ValidadorNFE {
    protected ValidadorNFE proximo;
    protected boolean habilitado = true;
    protected String nome;
    protected long timeoutMillis = 5000;
    
    public ValidadorNFE(String nome) {
        this.nome = nome;
    }
    
    public void setProximo(ValidadorNFE proximo) {
        this.proximo = proximo;
    }
    
    public void setHabilitado(boolean habilitado) {
        this.habilitado = habilitado;
    }
    
    public void setTimeoutMillis(long timeoutMillis) {
        this.timeoutMillis = timeoutMillis;
    }
    
    public ResultadoValidacao validar(DocumentoFiscal documento) {
        if (!habilitado) {
            System.out.println(nome + " pulado (desabilitado)");
            return proximo != null ? proximo.validar(documento) : 
                   new ResultadoValidacao(true, "Validação concluída");
        }
        
        System.out.println("Iniciando " + nome + " (timeout: " + timeoutMillis + "ms)");
        
        ResultadoValidacao resultado = executarValidacaoComTimeout(documento);
        resultado.setValidador(nome);
        
        if (!resultado.isSucesso()) {
            System.out.println(nome + " FALHOU: " + resultado.getMensagem());
            if (resultado.isDeveInterromper()) {
                System.out.println("Interrompendo cadeia devido a falha crítica");
                return resultado;
            }
        } else {
            System.out.println(nome + " APROVADO");
        }
        
        //VALIDAÇÕES CONDICIONAIS, pula os validadores 3 e 5 se osanteriores falharem
        if (proximo != null && !resultado.isDeveInterromper()) {
            //Configura as validações condicionais
            configurarValidadoresCondicionais(documento, resultado);
            resultado = proximo.validar(documento);
        }
        
        return resultado;
    }
    
    private ResultadoValidacao executarValidacaoComTimeout(DocumentoFiscal documento) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<ResultadoValidacao> future = executor.submit(() -> executarValidacao(documento));
        
        try {
            return future.get(timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            return new ResultadoValidacao(false, "Timeout após " + timeoutMillis + "ms");
        } catch (Exception e) {
            return new ResultadoValidacao(false, "Erro: " + e.getMessage());
        } finally {
            executor.shutdownNow();
        }
    }
    
    private void configurarValidadoresCondicionais(DocumentoFiscal documento, ResultadoValidacao resultado) {
        ValidadorNFE validadorAtual = this.proximo;
        
        while (validadorAtual != null) {
            //Validador 3 (Regras Fiscais) ,só executa se Schema e Certificado passarem
            if (validadorAtual instanceof ValidadorRegrasFiscais) {
                boolean habilitar = documento.isSchemaValido() && documento.isCertificadoValido();
                validadorAtual.setHabilitado(habilitar);
                if (!habilitar) {
                    System.out.println("ValidadorRegrasFiscais pulado - pré-requisitos não atendidos");
                }
            }
            
            //Validador 5 (SEFAZ) só executa se impostos foram calculados
            if (validadorAtual instanceof ValidadorSefaz) {
                boolean habilitar = documento.isImpostosCalculados();
                validadorAtual.setHabilitado(habilitar);
                if (!habilitar) {
                    System.out.println(" ValidadorSefaz pulado - cálculo fiscal não realizado");
                }
            }
            
            validadorAtual = validadorAtual.proximo;
        }
    }
    
    protected abstract ResultadoValidacao executarValidacao(DocumentoFiscal documento);
}