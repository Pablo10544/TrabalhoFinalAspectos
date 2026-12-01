package delivery.pedido;

public final class Cancelado implements EstadoPedido {
    public void avancar(Pedido p) { throw new IllegalStateException("Pedido cancelado."); }
    public void cancelar(Pedido p) { throw new IllegalStateException("Pedido já cancelado."); }
}
