package delivery.operacao;

import delivery.pedido.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Mediator e Observer: colegas se comunicam pela central. */
public final class CentralOperacoes implements PedidoObserver {
    private final EstoqueService estoque;
    private final EntregaService entrega;
    private final NotificacaoService notificacao;
    private final List<String> eventos = new ArrayList<>();
    public CentralOperacoes(EstoqueService estoque, EntregaService entrega, NotificacaoService notificacao) {
        this.estoque = Objects.requireNonNull(estoque);
        this.entrega = Objects.requireNonNull(entrega);
        this.notificacao = Objects.requireNonNull(notificacao);
        estoque.setCentral(this);
        entrega.setCentral(this);
        notificacao.setCentral(this);
    }
    public void reservar(Pedido pedido) { estoque.reservar(pedido); }
    public void liberar(Pedido pedido) { estoque.liberar(pedido); }
    public void prepararEntrega(Pedido pedido, int prazo) { entrega.preparar(pedido, prazo); }
    public void atualizar(Pedido pedido) { coordenar(pedido); }
    public void coordenar(Pedido pedido) {
        if (pedido.getEstado() instanceof Pago) estoque.reservar(pedido);
        if (pedido.getEstado() instanceof EmRota) entrega.despachar(pedido);
        if (pedido.getEstado() instanceof Entregue) estoque.concluir(pedido);
        if (pedido.getEstado() instanceof Cancelado) estoque.liberar(pedido);
        notificacao.notificar(pedido);
    }
    public void receberEvento(String origem, String evento) { eventos.add(origem + ": " + evento); }
    public List<String> getEventos() { return List.copyOf(eventos); }
}
