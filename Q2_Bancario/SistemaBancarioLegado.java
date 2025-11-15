package Q2_Bancario;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class SistemaBancarioLegado {
    
    public HashMap<String, Object> processarTransacao(HashMap<String, Object> parametros) {
        //Validação de campos obrigatórios do legado
        validarParametrosObrigatorios(parametros);
        String numeroCartao = (String) parametros.get("numeroCartao");
        Double valor = (Double) parametros.get("valor");
        Integer codigoMoeda = (Integer) parametros.get("codigoMoeda");
        String codigoSeguranca = (String) parametros.get("codigoSeguranca");
        String codigoProcessamento = (String) parametros.get("codigoProcessamento");
        
        //Simulação de processamento
        HashMap<String, Object> resposta = new HashMap<>();
        
        //Lógica de negócio, validações específicas
        boolean aprovada = validarTransacaoLegado(numeroCartao, valor, codigoMoeda, codigoSeguranca);
        int codigoResposta = aprovada ? 0 : 51;
        String mensagemLegado = aprovada ? "TRANSACAO_APROVADA" : "TRANSACAO_REJEITADA";
        
        //Gera o ID 
        String idTransacaoLegado = "LEG_" + System.currentTimeMillis() + "_" + codigoProcessamento;
        
        resposta.put("idTransacao", idTransacaoLegado);
        resposta.put("status", mensagemLegado);
        resposta.put("codigoResposta", codigoResposta);
        resposta.put("codigoAutorizacao", aprovada ? "AUTH" + System.currentTimeMillis() : "REJ");
        resposta.put("dataProcessamento", new java.util.Date());
        resposta.put("codigoMoeda", codigoMoeda);
        resposta.put("valorOriginal", valor);
        resposta.put("referenciaLegado", "REF_" + codigoProcessamento + "_" + codigoMoeda);
        
        return resposta;
    }
    
    //Consulta de status
    public HashMap<String, Object> consultarStatus(String idTransacaoLegado) {
        HashMap<String, Object> status = new HashMap<>();
        
        //Consulta ao legado
        if (idTransacaoLegado != null && idTransacaoLegado.startsWith("LEG_")) {
            status.put("status", "CONFIRMADO");
            status.put("codigoResposta", "0");
            status.put("ultimaAtualizacao", new java.util.Date());
            status.put("referenciaLegado", idTransacaoLegado.split("_")[2]);
        } else {
            status.put("status", "NAO_ENCONTRADO");
            status.put("codigoResposta", "99");
        }
        
        return status;
    }
    
    private void validarParametrosObrigatorios(HashMap<String, Object> parametros) {
        String[] camposObrigatorios = {
            "numeroCartao", "valor", "codigoMoeda", "codigoSeguranca", "codigoProcessamento"
        };
        
        for (String campo : camposObrigatorios) {
            if (!parametros.containsKey(campo)) {
                throw new IllegalArgumentException("Campo obrigatório do legado não informado: " + campo);
            }
        }
        
        //Validações específicas
        if (((String) parametros.get("codigoSeguranca")).length() != 3) {
            throw new IllegalArgumentException("Código de segurança deve ter 3 dígitos");
        }
    }
    
    private boolean validarTransacaoLegado(String numeroCartao, Double valor, Integer codigoMoeda, String codigoSeguranca) {
        if (numeroCartao == null || !numeroCartao.matches("\\d{16}")) {
            return false;
        }
        
        if (valor == null || valor <= 0) {
            return false;
        }
        
        //Limites por moeda
        switch (codigoMoeda) {
            case 1: // USD
                return valor <= 5000.0;
            case 2: // EUR
                return valor <= 4500.0;
            case 3: // BRL
                return valor <= 10000.0;
            default:
                return false;
        }
    }
}