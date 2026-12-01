package delivery.pedido;

import delivery.catalogo.ItemCatalogo;
import delivery.comum.Dinheiro;
import delivery.pagamento.Resultado;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Contexto do State e Subject do Observer. Itens são snapshots do checkout. */
public final class Pedido {
    private final String id = UUID.randomUUID().toString();
    private final Cliente cliente;
    private final Endereco endereco;
    private final List<ItemCatalogo> itens;
    private final BigDecimal subtotal;
    private final BigDecimal frete;
    private final ModalidadeEntrega modalidade;
    private BigDecimal desconto = Dinheiro.ZERO;
    private EstadoPedido estado = new Criado();
    private Resultado pagamento;
    private final List<PedidoObserver> observadores = new ArrayList<>();
    private final List<String> falhasNotificacao = new ArrayList<>();
    Pedido(Cliente cliente, Endereco endereco, List<ItemCatalogo> itens,
           BigDecimal frete, ModalidadeEntrega modalidade) {
        this.cliente = Objects.requireNonNull(cliente);
        this.endereco = Objects.requireNonNull(endereco);
        this.itens = itens.stream().map(ItemCatalogo::clone).toList();
        this.subtotal = this.itens.stream().map(ItemCatalogo::preco).reduce(Dinheiro.ZERO, BigDecimal::add);
        this.frete = Dinheiro.normalizar(frete);
        this.modalidade = Objects.requireNonNull(modalidade);
    }
    public String getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Endereco getEndereco() { return endereco; }
    public List<ItemCatalogo> getItens() { return itens.stream().map(ItemCatalogo::clone).toList(); }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getFrete() { return frete; }
    public BigDecimal getDesconto() { return desconto; }
    public BigDecimal getTotal() { return subtotal.subtract(desconto).add(frete); }
    public ModalidadeEntrega getModalidade() { return modalidade; }
    public EstadoPedido getEstado() { return estado; }
    public Resultado getPagamento() { return pagamento; }
    public boolean isPagamentoConfirmado() { return pagamento != null && pagamento.aprovado(); }
    public void aplicarDesconto(BigDecimal valor) {
        if (!(estado instanceof Criado) || pagamento != null) throw new IllegalStateException("Pedido já processado.");
        valor = Dinheiro.normalizar(valor);
        if (valor.compareTo(subtotal) > 0) throw new IllegalArgumentException("Desconto excede o subtotal.");
        desconto = valor;
    }
    public void confirmarPagamento(Resultado resultado) {
        Objects.requireNonNull(resultado);
        if (!(estado instanceof Criado) || pagamento != null) throw new IllegalStateException("Pedido já processado.");
        if (!resultado.aprovado()) throw new IllegalArgumentException("Pagamento recusado: " + resultado.mensagem());
        pagamento = resultado;
        avancar();
    }
    public void avancar() { estado.avancar(this); }
    public void cancelar() { estado.cancelar(this); }
    void setEstado(EstadoPedido proximo) {
        estado = Objects.requireNonNull(proximo);
        notificar();
    }
    public void inscrever(PedidoObserver observer) {
        Objects.requireNonNull(observer);
        if (!observadores.contains(observer)) observadores.add(observer);
    }
    public void desinscrever(PedidoObserver observer) { observadores.remove(observer); }
    public void notificar() {
        // Uma falha de um observador não deve desfazer uma cobrança aprovada.
        for (PedidoObserver observer : List.copyOf(observadores)) {
            try { observer.atualizar(this); }
            catch (RuntimeException e) { falhasNotificacao.add(observer.getClass().getSimpleName() + ": " + e.getMessage()); }
        }
    }
    public List<String> getFalhasNotificacao() { return List.copyOf(falhasNotificacao); }
}
