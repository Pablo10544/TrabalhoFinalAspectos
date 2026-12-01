package delivery.pedido;

public final class Entregue implements EstadoPedido {
    public void avancar(Pedido p) { throw new IllegalStateException("Pedido já entregue."); }
    public void cancelar(Pedido p) { throw new IllegalStateException("Pedido já entregue."); }
}
