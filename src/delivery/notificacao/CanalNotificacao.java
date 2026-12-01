package delivery.notificacao;

@FunctionalInterface
public interface CanalNotificacao { void transmitir(String mensagem); }
