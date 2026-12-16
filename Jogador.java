public class Jogador { // participante da partida, humano ou NPC, com sua própria mão
    private String nome; // nome mostrado na tela
    private boolean npc; // true se for controlado pelo computador
    private Carta[] mao; // vetor com as cartas da mão
    private int quantidadeMao; // quantas cartas há na mão

    public Jogador(String nome, boolean npc) { // construtor
        this.nome = nome; // guarda o nome
        this.npc = npc; // guarda se é NPC
        mao = new Carta[108]; // cria a mão vazia com espaço para 108 cartas
        quantidadeMao = 0; // começa sem cartas
    } // fim do construtor

    public void adicionarCarta(Carta carta) { // coloca uma carta na mão
        if (carta != null && quantidadeMao < mao.length) { // só se a carta existir e houver espaço
            mao[quantidadeMao] = carta; // grava na primeira posição livre
            quantidadeMao++; // aumenta a quantidade
        } // fim do if
    } // fim do método

    public Carta removerCarta(int indice) { // remove e devolve a carta da posição indicada
        if (indice < 0 || indice >= quantidadeMao) return null; // índice inválido: devolve null
        Carta carta = mao[indice]; // guarda a carta que será removida
        for (int i = indice; i < quantidadeMao - 1; i++) { // percorre da posição removida até o fim
            mao[i] = mao[i + 1]; // puxa a carta seguinte para fechar o espaço
        } // fim do laço
        quantidadeMao--; // diminui a quantidade
        mao[quantidadeMao] = null; // limpa a última posição, que ficou repetida
        return carta; // devolve a carta removida
    } // fim do método

    public Carta getCarta(int indice) { // consulta uma carta sem retirá-la
        if (indice < 0 || indice >= quantidadeMao) return null; // índice inválido: devolve null
        return mao[indice]; // devolve a carta da posição
    } // fim do método

    public int getQuantidadeMao() { return quantidadeMao; } // devolve quantas cartas o jogador tem
    public String getNome() { return nome; } // devolve o nome
    public boolean isNpc() { return npc; } // informa se é NPC

    public int primeiraCartaValida(Jogo jogo) { // estratégia do NPC: primeira carta jogável
        for (int i = 0; i < quantidadeMao; i++) { // percorre a mão desde o índice zero
            if (jogo.podeJogar(this, mao[i])) return i; // achou uma jogada válida: devolve o índice
        } // fim do laço
        return -1; // nenhuma carta serve
    } // fim do método

    public String escolherCor() { // escolha de cor do NPC após um coringa
        for (int i = 0; i < quantidadeMao; i++) { // percorre a mão
            if (!mao[i].getCor().equals("Sem cor")) return mao[i].getCor(); // devolve a cor da primeira carta colorida
        } // fim do laço
        String[] cores = {"Vermelho", "Amarelo", "Verde", "Azul"}; // sem carta colorida: sorteia entre as quatro cores
        return cores[(int) (Math.random() * cores.length)]; // devolve uma cor aleatória
    } // fim do método
} // fim da classe Jogador
