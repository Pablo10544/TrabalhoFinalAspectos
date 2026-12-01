package delivery.pedido;

public interface EstadoPedido {
    void avancar(Pedido pedido);
    void cancelar(Pedido pedido);
    default String nome() { return getClass().getSimpleName(); }
}
