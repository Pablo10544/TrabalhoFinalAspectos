package delivery.pedido;

import delivery.catalogo.ItemCatalogo;
import delivery.comum.Dinheiro;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class PedidoBuilder {
    private Cliente cliente;
    private Endereco endereco;
    private List<ItemCatalogo> itens = List.of();
    private BigDecimal frete = Dinheiro.ZERO;
    private ModalidadeEntrega modalidade = ModalidadeEntrega.PADRAO;
    public PedidoBuilder comCliente(String id) { return comCliente(new Cliente(id, id, false)); }
    public PedidoBuilder comCliente(Cliente cliente) { this.cliente = Objects.requireNonNull(cliente); return this; }
    public PedidoBuilder comEndereco(Endereco endereco) { this.endereco = Objects.requireNonNull(endereco); return this; }
    public PedidoBuilder comItens(List<ItemCatalogo> itens) {
        this.itens = itens.stream().map(ItemCatalogo::clone).toList(); return this;
    }
    public PedidoBuilder comFrete(BigDecimal frete) { this.frete = Dinheiro.normalizar(frete); return this; }
    public PedidoBuilder comModalidade(ModalidadeEntrega modalidade) { this.modalidade = Objects.requireNonNull(modalidade); return this; }
    public Pedido build() {
        if (cliente == null || endereco == null) throw new IllegalStateException("Informe cliente e endereço.");
        if (itens.stream().allMatch(i -> i.unidades().isEmpty())) throw new IllegalStateException("Pedido deve conter produtos.");
        return new Pedido(cliente, endereco, itens, frete, modalidade);
    }
}
