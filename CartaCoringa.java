public class CartaCoringa extends Carta { // Coringa herda de Carta
    public CartaCoringa() { super("Sem cor", "Coringa"); } // chama o construtor da mãe: coringa nasce "Sem cor"

    @Override // indica que o método abaixo sobrescreve o da classe Carta
    public void aplicarEfeito(Jogo jogo) { jogo.solicitarCor(); } // efeito: pede a escolha de uma cor
} // fim da classe CartaCoringa
