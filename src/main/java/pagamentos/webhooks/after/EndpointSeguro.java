package pagamentos.webhooks.after;

import pagamentos.simulador.Endpoint;
import pagamentos.simulador.Relogio;
import pagamentos.simulador.RequisicaoHttp;
import pagamentos.simulador.RespostaHttp;
import pagamentos.webhooks.Credito;

import java.time.Duration;

/** Recebe as notificações do banco: verifica, guarda e responde. Nada além disso dentro da requisição. */
public final class EndpointSeguro implements Endpoint {

    private static final Duration RAPIDO = Duration.ofMillis(50);

    private final Assinatura assinatura;
    private final Inbox inbox;
    private final Relogio relogio;
    private int recusadas;

    public EndpointSeguro(Assinatura assinatura, Inbox inbox, Relogio relogio) {
        this.assinatura = assinatura;
        this.inbox = inbox;
        this.relogio = relogio;
    }

    // <region entrada>
    @Override
    public RespostaHttp receber(RequisicaoHttp r) {
        if (!assinatura.valida(r, relogio.agora())) {
            recusadas++;
            return new RespostaHttp(401, RAPIDO);
        }
        String id = Credito.ler(r.corpo()).id();           // o id do corpo assinado, não de um cabeçalho que ninguém assinou
        inbox.guardar(id, r.corpo(), relogio.agora());     // repetido: já está guardado, nada muda
        return new RespostaHttp(200, RAPIDO);              // 200 também na repetição, para o banco parar de reenviar
    }
    // </region>

    public int recusadas() {
        return recusadas;
    }
}
