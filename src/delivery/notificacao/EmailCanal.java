package delivery.notificacao;

import java.util.ArrayList;
import java.util.List;

/** Canal de e-mail simulado, inspecionável sem enviar mensagens externas. */
public final class EmailCanal implements CanalNotificacao {
    private final List<String> mensagens = new ArrayList<>();
    public void transmitir(String mensagem) { mensagens.add("[E-mail] " + mensagem); }
    public List<String> getMensagens() { return List.copyOf(mensagens); }
}
