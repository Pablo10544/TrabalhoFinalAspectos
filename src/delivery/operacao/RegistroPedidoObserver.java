package delivery.operacao;

import delivery.pedido.Pedido;
import delivery.pedido.PedidoObserver;
import java.util.ArrayList;
import java.util.List;

/** Registro de eventos consumível por serviços de cliente ou lojista, sem UI. */
public final class RegistroPedidoObserver implements PedidoObserver {
    private final String destinatario;
    private final List<String> eventos = new ArrayList<>();
    public RegistroPedidoObserver(String destinatario) { this.destinatario = destinatario; }
    public void atualizar(Pedido pedido) {
        eventos.add(destinatario + ": " + pedido.getId() + " -> " + pedido.getEstado().nome());
    }
    public List<String> getEventos() { return List.copyOf(eventos); }
}
