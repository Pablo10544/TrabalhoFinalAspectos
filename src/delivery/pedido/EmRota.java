package delivery.pedido;

public final class EmRota implements EstadoPedido {
    public void avancar(Pedido p) { p.setEstado(new Entregue()); }
    public void cancelar(Pedido p) { throw new IllegalStateException("Pedido em rota não pode ser cancelado."); }
}
