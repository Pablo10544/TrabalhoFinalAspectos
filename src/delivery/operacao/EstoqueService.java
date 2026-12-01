package delivery.operacao;

import delivery.pedido.Pedido;
import java.util.HashMap;
import java.util.Map;

/** Reservas atômicas por pedido. Cada folha do Composite consome uma unidade. */
public final class EstoqueService {
    private final Map<String, Integer> disponiveis = new HashMap<>();
    private final Map<String, Map<String, Integer>> reservas = new HashMap<>();
    private CentralOperacoes central;
    void setCentral(CentralOperacoes central) { this.central = central; }
    public synchronized void repor(String codigo, int quantidade) {
        if (codigo == null || codigo.isBlank() || quantidade <= 0)
            throw new IllegalArgumentException("Reposição exige código e quantidade positiva.");
        disponiveis.merge(codigo, quantidade, Math::addExact);
    }
    public synchronized int disponivel(String codigo) { return disponiveis.getOrDefault(codigo, 0); }
    private Map<String, Integer> demanda(Pedido pedido) {
        Map<String, Integer> quantidades = new HashMap<>();
        pedido.getItens().forEach(i -> i.unidades().forEach((codigo, quantidade) -> quantidades.merge(codigo, quantidade, Math::addExact)));
        return quantidades;
    }
    public synchronized boolean temDisponibilidade(Pedido pedido) {
        return reservas.containsKey(pedido.getId()) || demanda(pedido).entrySet().stream()
                .allMatch(e -> disponivel(e.getKey()) >= e.getValue());
    }
    public synchronized void reservar(Pedido pedido) {
        if (reservas.containsKey(pedido.getId())) return;
        Map<String, Integer> demanda = demanda(pedido);
        if (!temDisponibilidade(pedido)) throw new IllegalStateException("Estoque insuficiente.");
        demanda.forEach((codigo, quantidade) -> disponiveis.put(codigo, disponivel(codigo) - quantidade));
        reservas.put(pedido.getId(), demanda);
        evento("Reserva efetuada: " + pedido.getId());
    }
    public synchronized void liberar(Pedido pedido) {
        Map<String, Integer> reserva = reservas.remove(pedido.getId());
        if (reserva == null) return;
        reserva.forEach((codigo, quantidade) -> disponiveis.merge(codigo, quantidade, Math::addExact));
        evento("Reserva liberada: " + pedido.getId());
    }
    public synchronized void concluir(Pedido pedido) {
        if (reservas.remove(pedido.getId()) != null) evento("Consumo concluído: " + pedido.getId());
    }
    public synchronized boolean possuiReserva(Pedido pedido) { return reservas.containsKey(pedido.getId()); }
    private void evento(String mensagem) {
        if (central != null) central.receberEvento("Estoque", mensagem);
    }
}
