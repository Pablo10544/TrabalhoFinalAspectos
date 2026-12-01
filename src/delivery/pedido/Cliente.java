package delivery.pedido;

public record Cliente(String id, String nome, boolean vip) {
    public Cliente {
        if (id == null || id.isBlank() || nome == null || nome.isBlank())
            throw new IllegalArgumentException("Cliente exige identificação e nome.");
    }
}
