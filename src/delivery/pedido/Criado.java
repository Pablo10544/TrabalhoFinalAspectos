package delivery.pedido;

public final class Criado implements EstadoPedido {
    public void avancar(Pedido p) {
        if (!p.isPagamentoConfirmado()) throw new IllegalStateException("Confirme o pagamento antes de avançar.");
        p.setEstado(new Pago());
    }
    public void cancelar(Pedido p) { p.setEstado(new Cancelado()); }
}
