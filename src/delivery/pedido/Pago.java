package delivery.pedido;

public final class Pago implements EstadoPedido {
    public void avancar(Pedido p) { p.setEstado(new EmRota()); }
    public void cancelar(Pedido p) {
        throw new IllegalStateException("Pedido pago exige estorno; o simulador permite cancelar somente antes de pagar.");
    }
}
