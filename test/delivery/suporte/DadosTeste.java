package delivery.suporte;

import delivery.carrinho.Carrinho;
import delivery.catalogo.*;
import delivery.comum.Dinheiro;
import delivery.pagamento.Resultado;
import delivery.pedido.*;
import java.util.List;

/** Apenas dados de domínio; não monta o checkout para os testes unitários. */
public final class DadosTeste {
    public static final Cliente VIP = new Cliente("vip", "Ana", true);
    public static final Cliente COMUM = new Cliente("comum", "Bruno", false);
    public static final Endereco ENDERECO = new Endereco("Rua das Flores", "100", "01001-000");
    private DadosTeste() { }
    public static Produto lanche() { return new Produto("LANCHE", "Hambúrguer", Dinheiro.valor("25")); }
    public static Produto bebida() { return new Produto("BEBIDA", "Suco", Dinheiro.valor("8")); }
    public static Categoria combo() {
        Categoria c = new Categoria("Combo"); c.adicionar(lanche()); c.adicionar(bebida()); return c;
    }
    public static Carrinho carrinho(ItemCatalogo... itens) {
        Carrinho c = new Carrinho(); for (ItemCatalogo item : itens) c.adicionar(item); return c;
    }
    public static Pedido pedido(ItemCatalogo... itens) { return pedido(COMUM, itens); }
    public static Pedido pedido(Cliente cliente, ItemCatalogo... itens) {
        return new PedidoBuilder().comCliente(cliente).comEndereco(ENDERECO).comItens(List.of(itens)).build();
    }
    public static Resultado aprovado() { return new Resultado(true, "SIMULADO", "Aprovado"); }
}
