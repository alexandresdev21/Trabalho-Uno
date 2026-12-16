public class CartaMaisDois extends Carta { // +2 herda de Carta
    public CartaMaisDois(String cor) { super(cor, "+2"); } // chama o construtor da mãe com o valor fixo "+2"

    @Override // indica que o método abaixo sobrescreve o da classe Carta
    public void aplicarEfeito(Jogo jogo) { // efeito do +2
        jogo.comprarParaProximo(2); // o próximo jogador compra duas cartas
        jogo.pularProximo(); // e depois perde a vez
    } // fim do método
} // fim da classe CartaMaisDois
