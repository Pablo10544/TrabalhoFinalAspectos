package delivery.pagamento;

public final class FabricaPix extends FabricaGateway {
    private final ApiPix api;
    public FabricaPix() { this(new ApiPix()); }
    public FabricaPix(ApiPix api) { this.api = java.util.Objects.requireNonNull(api); }
    protected GatewayPagamento criarGateway() { return new PixAdapter(api); }
}
