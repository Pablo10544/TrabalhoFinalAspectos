package delivery.operacao;

import delivery.pedido.EmRota;
import delivery.pedido.Pedido;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class EntregaService {
    private final Map<String, Integer> prazos = new HashMap<>();
    private final Set<String> despachados = new HashSet<>();
    private CentralOperacoes central;
    void setCentral(CentralOperacoes central) { this.central = central; }
    public void preparar(Pedido pedido, int prazoMinutos) {
        if (prazoMinutos <= 0 || !pedido.isPagamentoConfirmado())
            throw new IllegalStateException("Entrega exige pagamento e prazo válido.");
        if (prazos.putIfAbsent(pedido.getId(), prazoMinutos) == null)
            evento("Entrega " + pedido.getModalidade() + " preparada: " + prazoMinutos + " min");
    }
    public void despachar(Pedido pedido) {
        if (!(pedido.getEstado() instanceof EmRota) || !prazos.containsKey(pedido.getId()))
            throw new IllegalStateException("Entrega não está pronta para despacho.");
        if (despachados.add(pedido.getId())) evento("Despachado: " + pedido.getId());
    }
    public int prazo(Pedido pedido) { return prazos.getOrDefault(pedido.getId(), 0); }
    public boolean foiDespachado(Pedido pedido) { return despachados.contains(pedido.getId()); }
    private void evento(String mensagem) { if (central != null) central.receberEvento("Entrega", mensagem); }
}
