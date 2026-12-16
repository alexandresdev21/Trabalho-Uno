public class CartaMaisQuatro extends Carta { // Coringa +4 herda de Carta
    public CartaMaisQuatro() { super("Sem cor", "Coringa +4"); } // chama o construtor da mãe: nasce "Sem cor"

    @Override // indica que o método abaixo sobrescreve o da classe Carta
    public void aplicarEfeito(Jogo jogo) { // efeito do Coringa +4
        jogo.comprarParaProximo(4); // o próximo jogador compra quatro cartas
        jogo.pularProximo(); // e perde a vez
        jogo.solicitarCor(); // quem jogou escolhe a nova cor
    } // fim do método
} // fim da classe CartaMaisQuatro
