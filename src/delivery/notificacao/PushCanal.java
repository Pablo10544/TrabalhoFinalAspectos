package delivery.notificacao;

import java.util.ArrayList;
import java.util.List;

public final class PushCanal implements CanalNotificacao {
    private final List<String> mensagens = new ArrayList<>();
    public void transmitir(String mensagem) { mensagens.add("[Push] " + mensagem); }
    public List<String> getMensagens() { return List.copyOf(mensagens); }
}
