package pagamentos;

import pagamentos.cells.CelulasDemo;
import pagamentos.consent.ConsentimentoDemo;
import pagamentos.exchange.ExchangeDemo;
import pagamentos.idempotency.IdempotenciaDemo;
import pagamentos.payments.PaymentsDemo;
import pagamentos.reconciliation.ConciliacaoDemo;
import pagamentos.returnfiles.ArquivosDeRetornoDemo;
import pagamentos.statemachine.MaquinaDeEstadosDemo;
import pagamentos.webhooks.WebhooksDemo;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Ponto de entrada único para todos os exemplos, na ordem de estudo.
 *
 * <pre>
 *   Launcher            lista os exemplos
 *   Launcher 3          roda o exemplo pelo número
 *   Launcher cells      roda o exemplo pelo id
 * </pre>
 *
 * Os exemplos estão em três níveis, e cada nível usa o que o anterior construiu:
 * 1 uma transação com o banco, 2 fechar as contas, 3 pagamentos em escala.
 * Cada exemplo traz as alternativas lado a lado num pacote só, e cada demo tem o seu próprio {@code main}
 * e pode ser rodada direto pela IDE.
 * Para adicionar um exemplo novo: crie o pacote com a classe {@code XxxDemo} e registre uma linha em {@link #EXAMPLES}.
 */
public final class Launcher {

    @FunctionalInterface
    interface Demo {
        void run(String[] args) throws Exception;
    }

    record Example(String number, String id, String title, String doc, Demo demo) {
    }

    static final List<Example> EXAMPLES = List.of(
            // Nível 1 · Uma transação com o banco
            new Example("01", "state-machine", "Máquina de estados e ACL de status por banco", "nivel-1/01-state-machine.html", MaquinaDeEstadosDemo::main),
            new Example("02", "idempotency", "Idempotência e resultado desconhecido", "nivel-1/02-idempotency.html", IdempotenciaDemo::main),
            new Example("03", "webhooks", "Webhooks confiáveis: entrada e saída", "nivel-1/03-webhooks.html", WebhooksDemo::main),
            // Nível 2 · Fechar as contas
            new Example("04", "return-files", "Ingestão idempotente de arquivos de retorno", "nivel-2/04-return-files.html", ArquivosDeRetornoDemo::main),
            new Example("05", "reconciliation", "Reconciliação, liquidação D+1 e livro pendente × efetivado", "nivel-2/05-reconciliation.html", ConciliacaoDemo::main),
            new Example("06", "consent", "Gestão de consentimento (Open Finance)", "nivel-2/06-consent.html", ConsentimentoDemo::main),
            // Nível 3 · Pagamentos em escala
            new Example("07", "cells", "Cell-based architecture com hot connector e retry storm", "nivel-3/07-cells.html", CelulasDemo::main),
            new Example("08", "payments", "Sistema de pagamentos", "nivel-3/08-payment-system.html", PaymentsDemo::main),
            new Example("09", "exchange", "Motor de ordens de bolsa", "nivel-3/09-order-matching-engine.html", ExchangeDemo::main)
    );

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printList();
            return;
        }
        Optional<Example> found = find(args[0]);
        if (found.isEmpty()) {
            System.out.println("Exemplo não encontrado: " + args[0]);
            printList();
            System.exit(1);
        }
        Example e = found.get();
        System.out.printf("▶ %s %s  (página: docs/%s)%n", e.number(), e.title(), e.doc());
        e.demo().run(Arrays.copyOfRange(args, 1, args.length));
    }

    static Optional<Example> find(String key) {
        String k = key.toLowerCase();
        return EXAMPLES.stream()
                .filter(e -> e.number().equals(k) || e.id().equals(k) || String.valueOf(Integer.parseInt(e.number())).equals(k))
                .findFirst();
    }

    private static void printList() {
        System.out.println("Uso: Launcher <número|id>\n");
        for (Example e : EXAMPLES) {
            System.out.printf("  %s  %-20s %s%n", e.number(), e.id(), e.title());
        }
    }
}
