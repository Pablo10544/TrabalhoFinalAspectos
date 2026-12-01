package delivery.validacao;

import delivery.pedido.Pedido;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

/** Chain of Responsibility: falha interrompe a cadeia antes de cobrar. */
public abstract class ValidadorPedido {
    private ValidadorPedido proximo;
    public final ValidadorPedido setProximo(ValidadorPedido validador) {
        Objects.requireNonNull(validador);
        Set<ValidadorPedido> vistos = new HashSet<>();
        for (ValidadorPedido v = validador; v != null; v = v.proximo) {
            if (v == this || !vistos.add(v)) throw new IllegalArgumentException("Ciclo na cadeia de validadores.");
        }
        proximo = validador;
        return validador;
    }
    public final boolean validar(Pedido pedido) {
        verificar(Objects.requireNonNull(pedido));
        return proximo == null || proximo.validar(pedido);
    }
    protected abstract void verificar(Pedido pedido);
}
