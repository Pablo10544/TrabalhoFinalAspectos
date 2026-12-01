package delivery.pagamento;

/** Factory Method: subclasses escolhem o adapter, o criador aplica o proxy. */
public abstract class FabricaGateway {
    private GatewayPagamento gateway;
    public final synchronized GatewayPagamento obterGateway() {
        if (gateway == null) gateway = new GatewayProxy(criarGateway());
        return gateway;
    }
    protected abstract GatewayPagamento criarGateway();
}
