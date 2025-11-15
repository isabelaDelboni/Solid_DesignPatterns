# DOCUMENTO DE JUSTIFICATIVA DOS DESIGN PATTERNS UTILIZADOS

Este documento apresenta **a justificativa técnica e arquitetural** da escolha de cada padrão de projeto aplicado nas quatro questões. O foco é explicar **por que** cada padrão é o mais adequado ao contexto, considerando requisitos funcionais, flexibilidade, manutenção, extensibilidade e princípios SOLID.

---

# ✅ **QUESTÃO 1 — Padrão Strategy + Factory**
### **Contexto do problema:**
A empresa financeira precisa trocar algoritmos de risco durante a execução. Os algoritmos são independentes, devem ser intercambiáveis e compartilham o mesmo contexto complexo.

---
## ✔ Por que usar **Strategy**
O padrão **Strategy** foi escolhido porque resolve precisamente o problema: 
- encapsula algoritmos diferentes atrás de uma interface única;
- permite trocar o algoritmo em tempo de execução sem alterar o cliente;
- promove o princípio **OCP (Open-Closed Principle)**: novos algoritmos podem ser adicionados sem mudar o código existente;
- promove o **DIP (Dependency Inversion Principle)**: o motor de risco depende de abstrações e não de implementações concretas.

Assim, cada algoritmo (VAR, ES, Stress Testing) é uma estratégia intercambiável.

---
## ✔ Por que usar **Factory Method**
A fábrica foi usada porque:
- o cliente não deve conhecer detalhes de construção dos algoritmos;
- a troca de algoritmo deve ocorrer de forma segura e padronizada;
- evita acoplamento direto entre cliente e implementação concreta.

A Factory reforça o DIP e centraliza a criação das estratégias.

---

# ✅ **QUESTÃO 2 — Padrão Adapter**
### **Contexto do problema:**
A empresa precisa integrar uma interface moderna com um legado incompatível, com tipos de dados obsoletos e formato diferente.

---
## ✔ Por que usar **Adapter**
O padrão Adapter é o mais adequado quando:
- duas interfaces são incompatíveis;
- precisamos preservar um sistema legado sem modificá-lo;
- o sistema moderno deve conversar com o legado como se fossem naturalmente compatíveis.

O Adapter converte:
- requisições novas → formato legado;
- respostas do legado → formato novo (bidirecional).

Essa separação garante:
- **SRP (Single Responsibility Principle):** o Adapter é o único responsável pela conversão;
- **OCP:** mudanças no legado não afetam o sistema principal;
- **LSP:** o adapter se comporta como o novo processador de transações.

Além disso, o Adapter encapsula regras específicas do legado, como:
- códigos de moedas USD=1, EUR=2, BRL=3;
- campos obrigatórios ausentes na interface moderna.

---

# ✅ **QUESTÃO 3 — Padrão State**
### **Contexto do problema:**
A usina nuclear possui estados de operação complexos, com regras de transição, condições e restrições específicas.

---
## ✔ Por que usar **State**
O padrão State foi escolhido pois resolve problemas envolvendo:
- sistemas com múltiplos estados bem definidos;
- regras que mudam o comportamento da máquina dependendo do estado atual;
- transições condicionais, algumas bidirecionais, outras proibidas.

Vantagens:
- **SRP:** cada estado possui sua lógica isolada;
- **OCP:** novos estados podem ser criados sem modificar o restante;
- **DIP:** o reator depende da interface EstadoUsina e não dos estados concretos;
- impede transições perigosas e circulares.

Além disso, o padrão permite implementar facilmente:
- regra de *ALERTA_AMARELO → ALERTA_VERMELHO após 30s*;
- EMERGENCIA só após ALERTA_VERMELHO;
- modo manutenção que sobrescreve regras.

Sem o padrão State, as regras ficariam espalhadas em estruturas *if/else* gigantes, violando SRP e OCP.

---

# ✅ **QUESTÃO 4 — Chain of Responsibility + Circuit Breaker + Rollback**
### **Contexto do problema:**
A validação da NF-e é composta por diversas etapas sequenciais, dependentes entre si, com possibilidade de interrupção e rollback.

---
## ✔ Por que usar **Chain of Responsibility**
O padrão Chain foi escolhido porque:
- permite organizar validadores em cadeia;
- cada validador executa sua parte e decide se passa para o próximo;
- permite condicionais naturais: alguns validadores só rodam se os anteriores passarem.

Benefícios:
- **SRP:** cada validador tem responsabilidade única;
- **OCP:** novos validadores podem ser adicionados sem alterar os existentes.

---
## ✔ Por que usar **Circuit Breaker**
No contexto da NF-e, várias validações externas podem falhar (ex: SEFAZ).
O Circuit Breaker foi escolhido porque:
- protege o sistema interrompendo a cadeia após 3 falhas;
- evita travamentos e timeouts sucessivos;
- melhora resiliência e disponibilidade.

Em conjunto com timeouts individuais, garante robustez.

---
## ✔ Por que usar **Rollback**
Alguns validadores modificam o documento — especialmente:
- Validação de Banco de Dados (inserção de NF-e).

Caso validadores posteriores falhem:
- é necessário reverter para manter consistência.

O rollback:
- garante atomicidade;
- evita dados inconsistentes;
- segue princípios de transação.

---

# 🎯 **CONCLUSÃO GERAL**
Cada escolha de design pattern foi feita de forma **intencional**, baseada nos requisitos de:
- extensibilidade;
- baixo acoplamento;
- clareza de responsabilidades;
- segurança e consistência;
- interação com sistemas legados;
- controle preciso de estados;
- resiliência em validações externas.

O conjunto de soluções segue rigorosamente **SOLID** e usa padrões consagrados para resolver cada problema da forma mais apropriada.
