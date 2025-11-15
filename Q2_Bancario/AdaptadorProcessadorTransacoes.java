package Q2_Bancario;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AdaptadorProcessadorTransacoes implements ProcessadorTransacoes {

    private final SistemaBancarioLegado legado;
    //Bi-direcional
    private final Map<String, String> mapeamentoIdTransacoes; 
    private final Map<String, RespostaTransacao> cacheRespostas;
    
    //Específicacação  para moedas (USD=1, EUR=2, BRL=3)
    private final Map<String, Integer> codificacaoMoedas;
    
    public AdaptadorProcessadorTransacoes() {
        this.legado = new SistemaBancarioLegado();
        this.mapeamentoIdTransacoes = new HashMap<>();
        this.cacheRespostas = new HashMap<>();
        this.codificacaoMoedas = inicializarCodificacaoMoedas();
    }
    
    public AdaptadorProcessadorTransacoes(SistemaBancarioLegado legado) {
        this.legado = legado;
        this.mapeamentoIdTransacoes = new HashMap<>();
        this.cacheRespostas = new HashMap<>();
        this.codificacaoMoedas = inicializarCodificacaoMoedas();
    }
    
    private Map<String, Integer> inicializarCodificacaoMoedas() {
        Map<String, Integer> moedas = new HashMap<>();
        moedas.put("USD", 1);
        moedas.put("EUR", 2);
        moedas.put("BRL", 3);
        return moedas;
    }
    
    @Override
    public RespostaTransacao autorizar(String cartao, double valor, String moeda) {
        try {
            //Validação da moeda
            if (!codificacaoMoedas.containsKey(moeda.toUpperCase())) {
                return new RespostaTransacao(
                    "ERRO_VALIDACAO", 
                    StatusTransacao.REJEITADO, 
                    null, 
                    "Moeda não suportada: " + moeda
                );
            }
            
            //Prepara os parâmetros para o legado
            HashMap<String, Object> parametrosLegado = new HashMap<>();
            
            //Campos da interface
            parametrosLegado.put("numeroCartao", cartao);
            parametrosLegado.put("valor", valor);
            parametrosLegado.put("codigoMoeda", codificacaoMoedas.get(moeda.toUpperCase()));
            
            //Campos obrigatórios do legado que não existem na interface
            parametrosLegado.put("codigoSeguranca", "999");
            parametrosLegado.put("codigoProcessamento", "PROC_" + System.currentTimeMillis());
            
            //Chama o sistema legado
            HashMap<String, Object> respostaLegado = legado.processarTransacao(parametrosLegado);
            
            //Converte resposta do legado para formato moderno
            return converterRespostaLegadoParaModerna(respostaLegado, moeda);
            
        } catch (IllegalArgumentException e) {
            //Tratamento de erros de validação do legado
            return new RespostaTransacao(
                "ERRO_VALIDACAO",
                StatusTransacao.REJEITADO,
                null,
                "Erro de validação: " + e.getMessage()
            );
        } catch (Exception e) {
            //Tratamento de outros erros
            return new RespostaTransacao(
                "ERRO_PROCESSAMENTO",
                StatusTransacao.ERRO_PROCESSAMENTO,
                null,
                "Erro no processamento: " + e.getMessage()
            );
        }
    }
    
    @Override
    public StatusTransacao obterStatus(String idTransacao) {
        try {
            //Identifica se é ID moderno ou legado
            String idLegado = identificarIdLegado(idTransacao);
            
            if (idLegado == null) {
                return StatusTransacao.DESCONHECIDO;
            }
            
            //Consulta o status no legado
            HashMap<String, Object> statusLegado = legado.consultarStatus(idLegado);
            
            //Converte o status do legado para formato moderno
            return converterStatusLegadoParaModerno(statusLegado);
            
        } catch (Exception e) {
            return StatusTransacao.ERRO_PROCESSAMENTO;
        }
    }
    
    private RespostaTransacao converterRespostaLegadoParaModerna(
            HashMap<String, Object> respostaLegado, String moeda) {
        
        String idTransacaoLegado = (String) respostaLegado.get("idTransacao");
        String statusLegado = (String) respostaLegado.get("status");
        Integer codigoResposta = (Integer) respostaLegado.get("codigoResposta");
        String codigoAutorizacao = (String) respostaLegado.get("codigoAutorizacao");
        
        //Gera o ID moderno
        String idTransacaoModerno = "MOD_" + UUID.randomUUID().toString();
        
        //Mapeamento bi-direcional
        mapeamentoIdTransacoes.put(idTransacaoModerno, idTransacaoLegado);
        mapeamentoIdTransacoes.put(idTransacaoLegado, idTransacaoModerno);
        
        //Converte o status
        StatusTransacao statusModerno = converterStatusStringParaModerno(statusLegado);
        
        //Cria uma mensagem descritiva
        String mensagem = criarMensagemResposta(statusModerno, codigoResposta, moeda);
        
        //Cria uma resposta moderna
        RespostaTransacao resposta = new RespostaTransacao(
            idTransacaoModerno,
            statusModerno,
            codigoAutorizacao,
            mensagem
        );
        
        //Cache para consultas futuras
        cacheRespostas.put(idTransacaoModerno, resposta);
        
        return resposta;
    }
    
    private StatusTransacao converterStatusLegadoParaModerno(HashMap<String, Object> statusLegado) {
        String statusLegadoStr = (String) statusLegado.get("status");
        String codigoResposta = String.valueOf(statusLegado.get("codigoResposta"));
        
        switch (statusLegadoStr) {
            case "CONFIRMADO":
                return StatusTransacao.CONFIRMADO;
            case "TRANSACAO_APROVADA":
                return StatusTransacao.AUTORIZADO;
            case "TRANSACAO_REJEITADA":
                return StatusTransacao.REJEITADO;
            case "NAO_ENCONTRADO":
                return StatusTransacao.DESCONHECIDO;
            default:
                return StatusTransacao.PENDENTE;
        }
    }
    
    private StatusTransacao converterStatusStringParaModerno(String statusLegado) {
        switch (statusLegado) {
            case "TRANSACAO_APROVADA":
                return StatusTransacao.AUTORIZADO;
            case "TRANSACAO_REJEITADA":
                return StatusTransacao.REJEITADO;
            default:
                return StatusTransacao.PENDENTE;
        }
    }
    
    private String identificarIdLegado(String idTransacao) {
        if (idTransacao.startsWith("MOD_")) {
            //se é ID moderno, então busca correspondente legado
            return mapeamentoIdTransacoes.get(idTransacao);
        } else if (idTransacao.startsWith("LEG_")) {
            //se já é ID legado
            //garante o mapeamento bidirecional se precisar
            if (!mapeamentoIdTransacoes.containsKey(idTransacao)) {
                String idModerno = "MOD_" + UUID.randomUUID().toString();
                mapeamentoIdTransacoes.put(idModerno, idTransacao);
                mapeamentoIdTransacoes.put(idTransacao, idModerno);
            }
            return idTransacao;
        } else {
            //ID inválido ou não reconheceu
            return null;
        }
    }
    
    private String criarMensagemResposta(StatusTransacao status, Integer codigoResposta, String moeda) {
        switch (status) {
            case AUTORIZADO:
                return "Transação autorizada com sucesso em " + moeda;
            case REJEITADO:
                return "Transação rejeitada pelo sistema legado. Código: " + codigoResposta;
            case PENDENTE:
                return "Transação pendente de processamento";
            default:
                return "Status: " + status.toString();
        }
    }
    
    //Métodos para teste e debug
    public String obterIdLegado(String idModerno) {
        return mapeamentoIdTransacoes.get(idModerno);
    }
    
    public String obterIdModerno(String idLegado) {
        return mapeamentoIdTransacoes.get(idLegado);
    }
    
    public boolean isValidMoeda(String moeda) {
        return codificacaoMoedas.containsKey(moeda.toUpperCase());
    }
}