package delivery.validacao;

import delivery.pedido.Pedido;

public final class ValidadorEndereco extends ValidadorPedido {
    protected void verificar(Pedido pedido) {
        if (!pedido.getEndereco().valido()) throw new ValidacaoException("Endereço inválido: informe rua, número e CEP de 8 dígitos.");
    }
}
