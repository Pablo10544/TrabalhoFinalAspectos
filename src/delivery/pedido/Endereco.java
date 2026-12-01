package delivery.pedido;

public record Endereco(String rua, String numero, String cep) {
    public boolean valido() {
        return rua != null && !rua.isBlank() && numero != null && !numero.isBlank()
                && cep != null && cep.matches("[0-9]{5}-?[0-9]{3}");
    }
}
