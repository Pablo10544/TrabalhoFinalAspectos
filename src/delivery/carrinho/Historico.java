package delivery.carrinho;

import java.util.ArrayDeque;
import java.util.Deque;

public final class Historico {
    private final Deque<Comando> comandos = new ArrayDeque<>();
    public void registrar(Comando comando) { comandos.push(comando); }
    public boolean desfazer() {
        if (comandos.isEmpty()) return false;
        comandos.peek().desfazer();
        comandos.pop();
        return true;
    }
    public int tamanho() { return comandos.size(); }
}
