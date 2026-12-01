package delivery.carrinho;

public final class PainelCarrinho {
    private final Historico historico = new Historico();
    public void executar(Comando comando) { comando.executar(); historico.registrar(comando); }
    public boolean desfazer() { return historico.desfazer(); }
    public int getQuantidadeComandos() { return historico.tamanho(); }
}
