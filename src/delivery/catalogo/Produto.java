package delivery.catalogo;

import delivery.comum.Dinheiro;
import java.math.BigDecimal;
import java.util.Map;

public final class Produto implements ItemCatalogo {
    private final String codigo;
    private final String nome;
    private final BigDecimal preco;
    public Produto(String codigo, String nome, BigDecimal preco) {
        if (codigo == null || codigo.isBlank() || nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Produto exige código e nome.");
        }
        this.codigo = codigo;
        this.nome = nome;
        this.preco = Dinheiro.normalizar(preco);
    }
    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public BigDecimal preco() { return preco; }
    public Map<String, Integer> unidades() { return Map.of(codigo, 1); }
    public Produto clone() { return new Produto(codigo, nome, preco); }
}
