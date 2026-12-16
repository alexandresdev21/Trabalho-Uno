public class CartaInverter extends Carta { // Inverter herda de Carta
    public CartaInverter(String cor) { super(cor, "Inverter"); } // chama o construtor da mãe com o valor fixo "Inverter"

    @Override // indica que o método abaixo sobrescreve o da classe Carta
    public void aplicarEfeito(Jogo jogo) { jogo.inverterSentido(); } // efeito: troca o sentido da partida
} // fim da classe CartaInverter
