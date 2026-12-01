package delivery.pedido;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

import static delivery.suporte.DadosTeste.*;

@Tag("unitario")
public final class EnderecoTest {
    @Test
    @DisplayName("aceita CEP com máscara padrão e somente dígitos")
    void aceitaCepComMascaraPadraoESomenteDigitos() {
        assertTrue(ENDERECO.valido());
        assertTrue(new Endereco("Rua A", "s/n", "01001000").valido());
    }

    @Test
    @DisplayName("rejeita rua ou número ausente")
    void rejeitaRuaOuNumeroAusente() {
        assertTrue(!new Endereco(null, "1", "01001000").valido());
        assertTrue(!new Endereco(" ", "1", "01001000").valido());
        assertTrue(!new Endereco("Rua A", null, "01001000").valido());
        assertTrue(!new Endereco("Rua A", " ", "01001000").valido());
    }

    @Test
    @DisplayName("rejeita CEP incompleto, com letras ou máscara incorreta")
    void rejeitaCepIncompletoComLetrasOuMascaraIncorreta() {
        for (String cep : new String[] {null, "", "0100100", "010010000", "01001ABC", "01-001000", "01001--000"}) {
            assertTrue(!new Endereco("Rua A", "1", cep).valido());
        }
    }

}
