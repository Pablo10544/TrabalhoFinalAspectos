package delivery.catalogo;

import delivery.comum.Dinheiro;
import java.math.BigDecimal;

public final class AdicionalProduto extends ProdutoDecorator {
    private final String adicional;
    private final BigDecimal valor;
    public AdicionalProduto(ItemCatalogo item, String adicional, BigDecimal valor) {
        super(item);
        if (adicional == null || adicional.isBlank()) throw new IllegalArgumentException("Adicional sem nome.");
        this.adicional = adicional;
        this.valor = Dinheiro.normalizar(valor);
    }
    public String getNome() { return item.getNome() + " + " + adicional; }
    public BigDecimal preco() { return item.preco().add(valor); }
    public AdicionalProduto clone() { return new AdicionalProduto(item.clone(), adicional, valor); }
}
