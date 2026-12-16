public class Baralho { // baralho de onde os jogadores compram cartas
    private Carta[] cartas; // vetor que guarda as cartas do baralho
    private int quantidade; // quantas posições do vetor estão ocupadas

    public Baralho() { // construtor: cria e preenche as 108 cartas
        cartas = new Carta[108]; // cria o vetor com espaço para 108 cartas
        String[] cores = {"Vermelho", "Amarelo", "Verde", "Azul"}; // as quatro cores do jogo
        for (String cor : cores) { // repete o processo para cada cor
            adicionar(cor, "0"); // só uma carta 0 por cor
            for (int i = 0; i < 2; i++) { // as demais cartas existem em duas cópias por cor
                for (int n = 1; n <= 9; n++) { // percorre os números de 1 a 9
                    adicionar(cor, String.valueOf(n)); // adiciona o número convertido em texto
                } // fim do laço dos números
                adicionar(cor, "Bloqueio"); // adiciona um Bloqueio da cor
                adicionar(cor, "Inverter"); // adiciona um Inverter da cor
                adicionar(cor, "+2"); // adiciona um +2 da cor
            } // fim do laço das duas cópias
        } // fim do laço das cores
        for (int i = 0; i < 4; i++) { // quatro de cada coringa
            adicionar("Sem cor", "Coringa"); // adiciona um Coringa
            adicionar("Sem cor", "Coringa +4"); // adiciona um Coringa +4
        } // fim do laço dos coringas
    } // fim do construtor

    public void adicionar(String cor, String valor) { // cria a carta certa conforme o valor e a coloca no baralho
        Carta carta; // variável do tipo da classe mãe (permite polimorfismo)
        if (valor.equals("Bloqueio")) carta = new CartaBloqueio(cor); // valor Bloqueio cria a subclasse CartaBloqueio
        else if (valor.equals("Inverter")) carta = new CartaInverter(cor); // valor Inverter cria CartaInverter
        else if (valor.equals("+2")) carta = new CartaMaisDois(cor); // valor +2 cria CartaMaisDois
        else if (valor.equals("Coringa")) carta = new CartaCoringa(); // valor Coringa cria CartaCoringa
        else if (valor.equals("Coringa +4")) carta = new CartaMaisQuatro(); // valor Coringa +4 cria CartaMaisQuatro
        else carta = new Carta(cor, valor); // qualquer outro valor é número e usa a classe Carta
        receberCarta(carta); // coloca a carta criada na próxima posição livre
    } // fim do método

    public void receberCarta(Carta carta) { // adiciona ao baralho uma carta que já existe
        if (carta != null && quantidade < cartas.length) { // só adiciona se a carta existir e houver espaço
            cartas[quantidade] = carta; // coloca a carta na primeira posição livre
            quantidade++; // aumenta a quantidade de cartas
        } // fim do if
    } // fim do método

    public void embaralhar() { // embaralha trocando cartas de posição com números sorteados
        for (int i = quantidade - 1; i > 0; i--) { // percorre da última carta até a segunda
            int j = (int) (Math.random() * (i + 1)); // sorteia uma posição entre 0 e i
            Carta temp = cartas[i]; // guarda a carta da posição i
            cartas[i] = cartas[j]; // coloca em i a carta sorteada
            cartas[j] = temp; // coloca em j a carta guardada, completando a troca
        } // fim do laço
    } // fim do método

    public Carta comprar() { // retira e devolve a última carta do baralho
        if (quantidade == 0) return null; // baralho vazio: não há o que devolver
        quantidade--; // diminui a quantidade, apontando para a última carta
        Carta carta = cartas[quantidade]; // pega a última carta
        cartas[quantidade] = null; // limpa a posição no vetor
        return carta; // devolve a carta retirada
    } // fim do método

    public int getQuantidade() { return quantidade; } // devolve quantas cartas restam
} // fim da classe Baralho
