package delivery.catalogo;

import java.math.BigDecimal;
import java.util.Map;

/** Composite e Prototype: itens simples, combos e personalizados têm o mesmo contrato. */
public interface ItemCatalogo {
    String getNome();
    BigDecimal preco();
    Map<String, Integer> unidades();
    ItemCatalogo clone();
}
