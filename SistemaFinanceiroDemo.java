import Q2_Bancario.*;
import Q3_Usina.*;
import Q4_DocumentosFiscais.*;

public class SistemaFinanceiroDemo {
    public static void main(String[] args) {
        System.out.println("=== SISTEMA FINANCEIRO INTEGRADO ===\n");
        
        //Questão 1
        testarSistemaRisco();
        
        //Questão 2
        testarAdaptadorTransacoes();
        
        //Questão 3
        testarUsinaNuclear();
        
        //Questão 4
        testarValidacaoNFE();
    }
    
    private static void testarSistemaRisco() {
        System.out.println("1. SISTEMA DE RISCO FINANCEIRO");
        
        //Cria e  adicionatodos os dados
        MotorRisco motor = MotorRisco.getInstancia();
        ContextoRisco contexto = new ContextoRisco();
        contexto.adicionarParametro("portfolioValue", 1000000.0);
        contexto.adicionarParametro("volatility", 0.15);
        contexto.adicionarParametro("confidenceLevel", 0.95);
        contexto.adicionarParametro("varValue", 50000.0);
        contexto.adicionarParametro("tailRisk", 0.1);
        contexto.adicionarParametro("stressScenario", "Crise Mercado");
        contexto.adicionarParametro("impactFactor", 0.25);
        
        // Teste com diferentes algoritmos
        motor.definirAlgoritmo(FabricaAlgoritmoRisco.criarAlgoritmo(TipoAlgoritmo.VAR));
        System.out.println("Resultado VAR: " + motor.executarCalculo(contexto));
        
        motor.definirAlgoritmo(FabricaAlgoritmoRisco.criarAlgoritmo(TipoAlgoritmo.ES));
        System.out.println("Resultado ES: " + motor.executarCalculo(contexto));
        
        motor.definirAlgoritmo(FabricaAlgoritmoRisco.criarAlgoritmo(TipoAlgoritmo.STRESS_TEST));
        System.out.println("Resultado Stress Test: " + motor.executarCalculo(contexto));
        
        System.out.println();
    }
    
    private static void testarAdaptadorTransacoes() {
        System.out.println("2. ADAPTADOR TRANSAÇÕES BANCÁRIAS");
        
        ProcessadorTransacoes processador = new AdaptadorProcessadorTransacoes();
        
        //Teste com transação aprovada
        RespostaTransacao resultado1 = processador.autorizar("1234567890123456", 500.0, "BRL");
        System.out.println("Transação 1: " + (resultado1.isAprovada() ? "APROVADA" : "REJEITADA") + 
                         " - ID: " + resultado1.getIdTransacao() + " - " + resultado1.getMensagem());
        
        //Teste com transação rejeitada (valor alto)
        RespostaTransacao resultado2 = processador.autorizar("1234567890123456", 6000.0, "USD");
        System.out.println("Transação 2: " + (resultado2.isAprovada() ? "APROVADA" : "REJEITADA") + 
                         " - Motivo: " + resultado2.getMensagem());
        
        //Teste consulta de status
        if (resultado1.isAprovada()) {
            StatusTransacao status = processador.obterStatus(resultado1.getIdTransacao());
            System.out.println("Status Transação 1: " + status);
        }
        
        //Teste com moeda não suportada
        try {
            RespostaTransacao resultado3 = processador.autorizar("1234567890123456", 100.0, "JPY");
            System.out.println("Transação 3: " + (resultado3.isAprovada() ? "APROVADA" : "REJEITADA") + 
                             " - " + resultado3.getMensagem());
        } catch (Exception e) {
            System.out.println("Transação 3: ERRO - " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void testarUsinaNuclear() {
        System.out.println("3. SISTEMA USINA NUCLEAR");
        
        ReatorNuclear reator = new ReatorNuclear();
        
        //Cenário completo de emergência
        System.out.println("--- Fase 1: Operação Normal -> Alerta Amarelo ---");
        reator.setTemperatura(350); //MAior de 300°C
        reator.monitorar(); //ALERTA_AMARELO
        
        System.out.println("--- Fase 2: Alerta Amarelo -> Alerta Vermelho ---");
        reator.setTemperatura(450); //Maior de 400°C
   
        try { 
            System.out.println("Aguardando 31 segundos com temperatura crítica...");
            Thread.sleep(31000); 
        } catch (InterruptedException e) {}
        reator.monitorar(); //ALERTA_VERMELHO
        
        System.out.println("--- Fase 3: Alerta Vermelho -> Emergência ---");
        reator.simularFalhaResfriamento(); //Falha no resfriamento
        reator.monitorar(); //EMERGENCIA
        
        System.out.println("--- Fase 4: Tentativa de transição circular ---");
        try {
            //Tentativa de voltar para operação normal a partir de emergência
            reator.transicaoPara(new EstadoOperacaoNormal(reator));
        } catch (Exception e) {
            System.out.println("CORRETO: " + e.getMessage());
        }
        
        System.out.println("--- Fase 5: Teste modo manutenção ---");
        ReatorNuclear reator2 = new ReatorNuclear();
        reator2.setTemperatura(350);
        reator2.ativarModoManutencao();
        reator2.monitorar(); //Não deve transicionar
        reator2.desativarModoManutencao();
        
        System.out.println();
    }
    
    private static void testarValidacaoNFE() {
        System.out.println("4. SISTEMA VALIDAÇÃO NFE");
        
        GerenciadorValidacaoNFE gerenciador = new GerenciadorValidacaoNFE();
        
        //Documento válido
        System.out.println("--- Teste 1: Documento Válido ---");
        DocumentoFiscal documento1 = new DocumentoFiscal();
        documento1.setXml("<nfe>Conteúdo válido da NF-e</nfe>");
        documento1.setNumero("NF123456789");
        
        ResultadoValidacao resultado1 = gerenciador.validarDocumento(documento1);
        System.out.println("Resultado: " + resultado1.getMensagem());
        System.out.println("Status: " + (resultado1.isSucesso() ? "APROVADO" : "REJEITADO"));
        System.out.println("Schema válido: " + documento1.isSchemaValido());
        System.out.println("Certificado válido: " + documento1.isCertificadoValido());
        System.out.println("Impostos calculados: " + documento1.isImpostosCalculados());
        System.out.println("Registrado BD: " + documento1.isRegistradoBanco());
        System.out.println("Consultado SEFAZ: " + documento1.isConsultadoSefaz());
        
        //Documento inválido (sem XML)
        System.out.println("\n--- Teste 2: Documento Inválido ---");
        DocumentoFiscal documento2 = new DocumentoFiscal();
        documento2.setNumero("NF999999999");
        
        ResultadoValidacao resultado2 = gerenciador.validarDocumento(documento2);
        System.out.println("Resultado: " + resultado2.getMensagem());
        System.out.println("Status: " + (resultado2.isSucesso() ? "APROVADO" : "REJEITADO"));
        
        //Documento com certificado inválido
        System.out.println("\n--- Teste 3: Certificado Inválido ---");
        DocumentoFiscal documento3 = new DocumentoFiscal();
        documento3.setXml("<nfe>Documento com certificado inválido</nfe>");
        documento3.setNumero("NF_CERT_INV");
        //inválido pelo validador
        
        ResultadoValidacao resultado3 = gerenciador.validarDocumento(documento3);
        System.out.println("Resultado: " + resultado3.getMensagem());
        System.out.println("Status: " + (resultado3.isSucesso() ? "APROVADO" : "REJEITADO"));
        
        //Circuit Breaker
        System.out.println("\n--- Teste 4: Circuit Breaker ---");
        for (int i = 1; i <= 5; i++) {
            DocumentoFiscal doc = new DocumentoFiscal();
            doc.setNumero("FALHA_" + i); //Sem XML
            ResultadoValidacao resultado = gerenciador.validarDocumento(doc);
            System.out.println("Tentativa " + i + ": " + resultado.getMensagem());
            
            if (resultado.getMensagem().contains("Circuit breaker") || 
                resultado.getMensagem().contains("indisponível")) {
                System.out.println("CIRCUIT BREAKER ATIVADO CORRETAMENTE!");
                break;
            }
            try { Thread.sleep(100); } catch (InterruptedException e) {}
        }
        
        //Validações condicionais
        System.out.println("\n--- Teste 5: Validações Condicionais ---");
        DocumentoFiscal documento5 = new DocumentoFiscal();
        documento5.setXml("<nfe>Teste condicional</nfe>");
        documento5.setNumero("NF_COND");
        
        ResultadoValidacao resultado5 = gerenciador.validarDocumento(documento5);
        System.out.println("Resultado: " + resultado5.getMensagem());
        System.out.println("Status: " + (resultado5.isSucesso() ? "APROVADO" : "REJEITADO"));
        System.out.println("Validador que falhou: " + resultado5.getValidador());
        
        System.out.println();
    }
}