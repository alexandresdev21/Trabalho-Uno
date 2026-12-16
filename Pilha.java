public class Pilha { // pilha de jogo: guarda as cartas jogadas
    private Carta[] cartas; // vetor com as cartas da pilha
    private int quantidade; // quantas cartas estão na pilha

    public Pilha() { // construtor
        cartas = new Carta[108]; // cria o vetor com espaço para 108 cartas
        quantidade = 0; // começa vazia
    } // fim do construtor

    public void empilhar(Carta carta) { // coloca uma carta no topo
        if (quantidade < cartas.length) { // só se ainda houver espaço
            cartas[quantidade] = carta; // grava a carta na primeira posição livre (o topo)
            quantidade++; // aumenta a quantidade
        } // fim do if
    } // fim do método

    public Carta desempilhar() { // retira e devolve a carta do topo
        if (quantidade == 0) return null; // pilha vazia: devolve null
        quantidade--; // diminui a quantidade
        Carta carta = cartas[quantidade]; // pega a carta do topo
        cartas[quantidade] = null; // limpa a posição
        return carta; // devolve a carta retirada
    } // fim do método

    public Carta verTopo() { // olha a carta do topo sem retirá-la
        if (quantidade == 0) return null; // pilha vazia: devolve null
        return cartas[quantidade - 1]; // devolve a última carta colocada
    } // fim do método

    public int getQuantidade() { return quantidade; } // devolve quantas cartas há na pilha
} // fim da classe Pilha
