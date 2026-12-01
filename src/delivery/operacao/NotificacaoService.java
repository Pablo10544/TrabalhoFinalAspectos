package delivery.operacao;

import delivery.notificacao.CanalNotificacao;
import delivery.pedido.Pedido;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public final class NotificacaoService {
    private final CanalNotificacao canal;
    private final Set<String> enviados = new HashSet<>();
    private CentralOperacoes central;
    public NotificacaoService(CanalNotificacao canal) { this.canal = Objects.requireNonNull(canal); }
    void setCentral(CentralOperacoes central) { this.central = central; }
    public void notificar(Pedido pedido) {
        String chave = pedido.getId() + ":" + pedido.getEstado().nome();
        if (enviados.contains(chave)) return;
        canal.transmitir("Pedido: " + pedido.getId() + " - " + pedido.getEstado().nome());
        enviados.add(chave);
        if (central != null) central.receberEvento("Notificação", chave);
    }
}
