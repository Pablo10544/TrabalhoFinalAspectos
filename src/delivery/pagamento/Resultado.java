package delivery.pagamento;

public record Resultado(boolean aprovado, String transacao, String mensagem) {
    public Resultado {
        if (aprovado && (transacao == null || transacao.isBlank()))
            throw new IllegalArgumentException("Pagamento aprovado exige transação.");
    }
    public static Resultado recusa(String motivo) { return new Resultado(false, "", motivo); }
}
