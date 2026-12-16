public class Carta { // classe base: representa uma carta e é a mãe das cartas especiais
    private String cor; // cor da carta: Vermelho, Amarelo, Verde, Azul ou Sem cor
    private String valor; // número ou símbolo da carta, como "7", "Bloqueio" ou "+2"

    public Carta(String cor, String valor) { // construtor: recebe a cor e o valor
        this.cor = cor; // guarda a cor recebida no atributo
        this.valor = valor; // guarda o valor recebido no atributo
    } // fim do construtor

    public String getCor() { return cor; } // devolve a cor da carta
    public String getValor() { return valor; } // devolve o número ou símbolo da carta
    public String mostrar() { return cor + " " + valor; } // devolve um texto com cor e valor

    // Cartas numéricas não têm efeito; as subclasses sobrescrevem este método.
    public void aplicarEfeito(Jogo jogo) { } // não faz nada (efeito vazio das cartas numéricas)
} // fim da classe Carta
