public class CartaBloqueio extends Carta { // Bloqueio herda de Carta
    public CartaBloqueio(String cor) { super(cor, "Bloqueio"); } // chama o construtor da mãe com o valor fixo "Bloqueio"

    @Override // indica que o método abaixo sobrescreve o da classe Carta
    public void aplicarEfeito(Jogo jogo) { jogo.pularProximo(); } // efeito: o próximo jogador perde a vez
} // fim da classe CartaBloqueio
