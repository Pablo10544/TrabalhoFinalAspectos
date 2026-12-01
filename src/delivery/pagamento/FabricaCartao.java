package delivery.pagamento;

public final class FabricaCartao extends FabricaGateway {
    private final ApiCartao api;
    public FabricaCartao() { this(new ApiCartao()); }
    public FabricaCartao(ApiCartao api) { this.api = java.util.Objects.requireNonNull(api); }
    protected GatewayPagamento criarGateway() { return new CartaoAdapter(api); }
}
