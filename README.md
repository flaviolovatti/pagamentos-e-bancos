# Caderno de Pagamentos e Bancos

Este é um dos cadernos de estudo da [Trilha dos cadernos](https://flaviolovatti.github.io/), que diz por onde começar e onde um continua o outro.

Dinheiro entre sistemas que não combinam entre si, em três níveis: uma transação com o banco, fechar as contas e pagamentos em escala, em Java puro e sem dependências. Cada exemplo tem:

- uma **demo executável** (`XxxDemo.java`) que roda as alternativas lado a lado e **falha** se qualquer afirmação dela deixar de valer;
- uma **página em `docs/`** com simulador interativo, diagramas, limites da técnica, técnicas vizinhas e perguntas de entrevista.

As páginas trazem cópias dos trechos marcados com `// <region>` nos arquivos Java, e o `scripts/check_docs.py` confere que as cópias continuam iguais ao código. Não há JUnit: a própria demo é o teste.

## Os três níveis

Estude na ordem: cada nível usa o que o anterior construiu. O [índice](https://flaviolovatti.github.io/pagamentos-e-bancos/) mostra o que você domina ao fim de cada nível e guarda, no seu navegador, quais exemplos você já estudou.

1. **Uma transação com o banco**: uma transferência, do pedido ao status final: códigos que chegam fora de ordem, a resposta que não veio e as notificações que chegam repetidas.
2. **Fechar as contas**: provar que o que o sistema acha que aconteceu bate com o que o banco fez, e só ler dados do cliente com permissão dele.
3. **Pagamentos em escala**: a plataforma inteira: isolar o banco lento, cobrar uma vez em qualquer falha e casar ordens numa bolsa em ordem justa.

Antes deste caderno, ajudam a [Anti-Corruption Layer](https://flaviolovatti.github.io/modelagem-de-dominio/nivel-3/09-anti-corruption-layer.html), que traduz o modelo de cada banco, e o [Transactional Outbox](https://flaviolovatti.github.io/mensageria-e-integracao/nivel-2/06-outbox.html). Depois dele, vêm o [circuit breaker](https://flaviolovatti.github.io/resiliencia/nivel-2/07-circuit-breaker.html) e o [bulkhead](https://flaviolovatti.github.io/resiliencia/nivel-2/08-bulkhead.html), que as células combinam, e o [OAuth com PKCE](https://flaviolovatti.github.io/seguranca/nivel-1/01-oauth-pkce.html), por trás do consentimento.

## Como rodar

Requer JDK 25 ou mais recente. Não é preciso instalar o Maven: o wrapper (`./mvnw`) baixa a versão certa na primeira execução.

```bash
./mvnw -q compile exec:java                         # lista os exemplos
./mvnw -q compile exec:java -Dexec.args=3           # roda pelo número
./mvnw -q compile exec:java -Dexec.args=cells       # ou pelo id
```

Ou gere o jar uma vez e rode direto:

```bash
./mvnw -q package
java -jar target/pagamentos-e-bancos-1.0-SNAPSHOT.jar exchange
```

Na IDE, abra a pasta como projeto Maven (pelo `pom.xml`) e rode o `main` de qualquer `XxxDemo`. A saída das demos é em UTF-8; se os acentos saírem quebrados no terminal, rode com `-Dstdout.encoding=UTF-8`.

## Conferindo as páginas

As páginas são HTML estático, e os trechos de código e as saídas que elas mostram são cópias. Um script confere que elas continuam em dia com o código e entre si (Launcher, navegação, índice, README, links, regiões de código e saídas das demos):

```bash
python3 scripts/check_docs.py              # conferências estáticas
python3 scripts/check_docs.py --run        # também compila e compara as saídas mostradas com as das demos
python3 scripts/check_docs.py --siblings   # também os links para os outros cadernos, clonados ao lado
scripts/run_all.sh                         # roda todas as demos e falha se alguma der erro
```

O GitHub Actions (`.github/workflows/check.yml`) roda, a cada push, o `run_all.sh` e o `check_docs.py --run`. O `--siblings` precisa dos outros cadernos clonados ao lado e fica para rodar localmente.

## Exemplos

| # | Exemplo | Nível | Cenário | Código | Página |
|---|---|---|---|---|---|
| 01 | Máquina de estados e ACL de status por banco | 1 · Uma transação | Transferências por três bancos, cada um com o seu dialeto de status | `statemachine` | [página](docs/nivel-1/01-state-machine.html) |
| 02 | Idempotência e resultado desconhecido | 1 · Uma transação | Transferências com timeout em bancos que oferecem chave, consulta ou nada | `idempotency` | [página](docs/nivel-1/02-idempotency.html) |
| 03 | Webhooks confiáveis: entrada e saída | 1 · Uma transação | Créditos notificados pelo banco e avisos às lojas | `webhooks` | [página](docs/nivel-1/03-webhooks.html) |
| 04 | Ingestão idempotente de arquivos de retorno | 2 · Fechar as contas | Créditos do dia no arquivo do banco, com reenvio, retificador e queda no meio | `returnfiles` | [página](docs/nivel-2/04-return-files.html) |
| 05 | Reconciliação, liquidação D+1 e livro pendente × efetivado | 2 · Fechar as contas | Transferências do Boreal conciliadas com o extrato de liquidação | `reconciliation` | [página](docs/nivel-2/05-reconciliation.html) |
| 06 | Gestão de consentimento (Open Finance) | 2 · Fechar as contas | Consentimentos de Open Finance revogados no banco e na plataforma, expirados e renovados | `consent` | [página](docs/nivel-2/06-consent.html) |
| 07 | Cell-based architecture com hot connector e retry storm | 3 · Em escala | 40 lojas e três bancos, com banco lento, banco fora, loja quente e versão ruim | `cells` | [página](docs/nivel-3/07-cells.html) |
| 08 | Sistema de pagamentos | 3 · Em escala | Pagamentos com partidas dobradas, idempotência e conciliação | `payments` | [página](docs/nivel-3/08-payment-system.html) |
| 09 | Motor de ordens de bolsa | 3 · Em escala | Um livro de ordens com prioridade preço-tempo e sequenciador | `exchange` | [página](docs/nivel-3/09-order-matching-engine.html) |

O código de cada exemplo fica em `src/main/java/pagamentos/<pacote>`.

## Notas sobre o caderno

O simulador de bancos fica num pacote compartilhado (`simulador`), e não dentro de um exemplo, porque os exemplos 01 a 07 usam o mesmo. Ele já nasceu determinístico: relógio injetado, falhas (timeout, duplicação, reordenação, arquivo repetido) sorteadas por um `Random` com seed e nenhuma dependência do escalonador de threads. Por isso a [Deterministic simulation testing (testes, 08)](https://flaviolovatti.github.io/testes/nivel-3/08-deterministic-simulation.html) e o [Load testing (testes, 09)](https://flaviolovatti.github.io/testes/nivel-3/09-load-testing.html) o reaproveitam sem refatorar nada.

**mTLS e rotação de certificados** têm casa no [mTLS e zero trust (seguranca, 05)](https://flaviolovatti.github.io/seguranca/nivel-2/05-mtls-zero-trust.html): identidade do workload por SPIFFE ID, certificados de vida curta e permissão por operação. Aqui fica só o lado da integração bancária: a rotação de segredos com os dois válidos durante a troca, no exemplo 03.

## Origem

Os nove exemplos vieram de dois cadernos, na reorganização por tema: sete do software-architecture-learning (antes 11, 12, 13, 14, 15, 16 e 17) e dois do system-design-learning (antes 41 e 60).
