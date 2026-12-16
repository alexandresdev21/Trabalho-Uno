public class Jogo { // controla as regras: cartas, vez, sentido, cor atual e fim da partida
    private Baralho baralho; // cartas disponíveis para compra
    private Pilha pilhaJogo; // cartas já jogadas
    private Jogador[] jogadores; // os quatro jogadores (0 = humano, 1 a 3 = NPCs)
    private int jogadorAtual; // índice de quem está na vez
    private int sentido; // 1 avança pelos índices, -1 anda no sentido inverso
    private String corAtual; // cor válida no momento (inclusive após coringa)
    private int passos; // 1 normalmente, 2 quando o próximo perde a vez
    private boolean aguardandoCor; // true enquanto o humano precisa escolher a cor
    private boolean encerrado; // true quando alguém venceu
    private String mensagem; // avisos e ações mostrados na tela

    public Jogo() { // construtor: prepara a partida
        baralho = new Baralho(); // cria as 108 cartas
        baralho.embaralhar(); // embaralha o baralho
        pilhaJogo = new Pilha(); // cria a pilha de jogo vazia
        jogadores = new Jogador[4]; // cria o vetor dos quatro jogadores
        jogadores[0] = new Jogador("Você", false); // posição 0 é o humano
        for (int i = 1; i < 4; i++) { // posições 1, 2 e 3
            jogadores[i] = new Jogador("NPC " + i, true); // criam os NPCs
        } // fim do laço
        for (int i = 0; i < 4; i++) { // para cada jogador
            comprarCartas(i, 7); // entrega sete cartas iniciais
        } // fim do laço

        // A carta inicial precisa ser numérica; as especiais voltam ao baralho.
        Carta[] especiais = new Carta[108]; // guarda temporariamente as especiais retiradas
        int quantidadeEspeciais = 0; // quantas especiais foram retiradas
        Carta inicial = baralho.comprar(); // retira a primeira candidata a carta inicial
        while (!Character.isDigit(inicial.getValor().charAt(0))) { // enquanto o valor não começar com dígito (não for número)
            especiais[quantidadeEspeciais] = inicial; // guarda a especial retirada
            quantidadeEspeciais++; // conta mais uma especial
            inicial = baralho.comprar(); // retira outra carta
        } // fim do laço
        for (int i = 0; i < quantidadeEspeciais; i++) { // devolve as especiais ao baralho
            baralho.receberCarta(especiais[i]); // reaproveita a mesma carta, sem criar outra
        } // fim do laço
        baralho.embaralhar(); // embaralha de novo
        pilhaJogo.empilhar(inicial); // a carta numérica inicia a pilha de jogo

        jogadorAtual = 0; // o humano começa
        sentido = 1; // sentido inicial: crescente
        passos = 1; // nenhuma vez será pulada
        corAtual = inicial.getCor(); // a cor atual é a da carta inicial
        mensagem = "Partida iniciada. Sua vez!"; // aviso inicial
    } // fim do construtor

    public void comprar() { // jogador atual compra uma carta e encerra a vez
        if (encerrado || aguardandoCor) return; // bloqueia a ação se acabou ou se falta escolher cor
        iniciarAcao(); // zera passos e limpa a mensagem se for o humano
        Jogador jogador = jogadores[jogadorAtual]; // pega quem está na vez
        int antes = jogador.getQuantidadeMao(); // anota quantas cartas tinha
        comprarCartas(jogadorAtual, 1); // tenta comprar uma carta (repõe o baralho se precisar)
        if (jogador.getQuantidadeMao() > antes) { // se a mão aumentou, a compra funcionou
            registrar(jogador.getNome() + " comprou uma carta."); // avisa a compra
        } else { // senão, não havia cartas
            registrar("Não há cartas para comprar. " + jogador.getNome() + " passou a vez."); // avisa que não havia cartas
        } // fim do if/else
        passarVez(); // comprar encerra a vez
    } // fim do método

    public void jogar(int indice) { // jogador atual tenta jogar a carta do índice informado
        if (encerrado || aguardandoCor) return; // bloqueia se a partida acabou ou se falta escolher cor
        Jogador jogador = jogadores[jogadorAtual]; // pega quem está na vez
        Carta carta = jogador.getCarta(indice); // consulta a carta escolhida, sem remover
        if (carta == null) return; // índice inexistente: ignora
        if (!podeJogar(jogador, carta)) { // valida ANTES de remover a carta
            mensagem = "Jogada inválida: " + carta.mostrar(); // mostra o aviso
            return; // não altera a mão nem passa a vez
        } // fim do if
        iniciarAcao(); // zera passos e limpa a mensagem se for o humano
        jogador.removerCarta(indice); // agora sim remove a carta da mão
        pilhaJogo.empilhar(carta); // coloca a carta no topo da pilha
        if (!carta.getCor().equals("Sem cor")) { // se a carta tem cor
            corAtual = carta.getCor(); // a cor dela vira a cor atual
        } // fim do if
        registrar(jogador.getNome() + " jogou " + carta.mostrar() + "."); // registra a jogada
        carta.aplicarEfeito(this); // POLIMORFISMO: executa o efeito da subclasse da carta
        finalizarJogada(); // verifica vitória e passa a vez
    } // fim do método

    // Limpa os avisos quando começa uma nova ação do humano.
    private void iniciarAcao() { // prepara o início de uma ação
        passos = 1; // cada jogada começa com passos = 1
        if (jogadorAtual == 0) mensagem = ""; // limpa a mensagem quando é o humano agindo
    } // fim do método

    private void registrar(String texto) { // acrescenta uma linha à mensagem
        mensagem += (mensagem.isEmpty() ? "" : "\n") + texto; // separa por quebra de linha se já houver texto
    } // fim do método

    public boolean podeJogar(Jogador jogador, Carta carta) { // valida a jogada sem alterar nada
        if (carta.getValor().equals("Coringa")) return true; // Coringa vale sobre qualquer carta
        if (carta.getValor().equals("Coringa +4")) { // o +4 tem restrição
            for (int i = 0; i < jogador.getQuantidadeMao(); i++) { // percorre a mão (antes de remover a carta)
                if (jogador.getCarta(i).getCor().equals(corAtual)) return false; // tem carta da cor atual: +4 proibido
            } // fim do laço
            return true; // não tem nenhuma da cor atual: +4 permitido
        } // fim do if do +4
        return carta.getCor().equals(corAtual) // vale se combina com a cor atual
                || carta.getValor().equals(getTopoJogo().getValor()); // ou com o número/símbolo do topo
    } // fim do método

    public void comprarCartas(int indiceJogador, int quantidade) { // entrega cartas a um jogador sem mudar a vez
        for (int i = 0; i < quantidade; i++) { // repete a quantidade pedida
            if (baralho.getQuantidade() == 0) reporBaralho(); // baralho vazio: repõe com a pilha
            Carta carta = baralho.comprar(); // retira uma carta
            if (carta == null) return; // nem repondo há cartas: entrega só as disponíveis
            jogadores[indiceJogador].adicionarCarta(carta); // coloca a carta na mão do jogador
        } // fim do laço
    } // fim do método

    public void reporBaralho() { // reaproveita as cartas da pilha, preservando o topo
        if (pilhaJogo.getQuantidade() <= 1) return; // só há o topo: nada a repor
        Carta topo = pilhaJogo.desempilhar(); // separa a carta do topo
        while (pilhaJogo.getQuantidade() > 0) { // enquanto sobrarem cartas na pilha
            baralho.receberCarta(pilhaJogo.desempilhar()); // move cada uma para o baralho
        } // fim do laço
        pilhaJogo.empilhar(topo); // devolve o topo à pilha
        baralho.embaralhar(); // embaralha as cartas repostas
    } // fim do método

    public int proximoJogador() { return (jogadorAtual + sentido + 4) % 4; } // vizinho no sentido atual (o +4 evita resultado negativo)
    public void inverterSentido() { sentido = -sentido; } // alterna entre 1 e -1
    public void pularProximo() { passos = 2; } // o próximo será pulado quando a vez avançar

    public void comprarParaProximo(int quantidade) { // penalidade de compra para o próximo
        int proximo = proximoJogador(); // descobre quem é o próximo
        comprarCartas(proximo, quantidade); // ele compra as cartas; jogadorAtual não muda
        registrar(jogadores[proximo].getNome() + " recebeu a penalidade de +" + quantidade + "."); // avisa na tela
    } // fim do método

    public void solicitarCor() { // pede a cor depois de um coringa
        Jogador jogador = jogadores[jogadorAtual]; // quem jogou o coringa
        if (jogador.isNpc()) { // se for NPC
            corAtual = jogador.escolherCor(); // ele escolhe sozinho
            registrar(jogador.getNome() + " escolheu " + corAtual + "."); // avisa a escolha
        } else { // se for o humano
            aguardandoCor = true; // espera o clique em um dos botões de cor
            registrar("Escolha uma cor."); // pede a escolha
        } // fim do if/else
    } // fim do método

    public void escolherCor(String cor) { // recebe a cor escolhida pelo humano
        if (encerrado || !aguardandoCor) return; // só aceita se houver escolha pendente
        if (!cor.equals("Vermelho") && !cor.equals("Amarelo") // rejeita qualquer valor que não seja
                && !cor.equals("Verde") && !cor.equals("Azul")) return; // uma das quatro cores
        corAtual = cor; // atualiza a cor atual
        aguardandoCor = false; // a escolha não está mais pendente
        registrar("Você escolheu " + cor + "."); // avisa a escolha
        finalizarJogada(); // continua a jogada interrompida
    } // fim do método

    public void finalizarJogada() { // fecha a jogada: vitória e troca de vez
        if (aguardandoCor) return; // se falta escolher cor, espera
        verificarVitoria(); // confere se o jogador ficou sem cartas
        if (!encerrado) passarVez(); // se o jogo continua, passa a vez
    } // fim do método

    public void passarVez() { // avança para o próximo jogador
        jogadorAtual = (jogadorAtual + sentido * passos + 8) % 4; // anda 'passos' posições no sentido atual (+8 evita negativos)
        passos = 1; // volta ao normal
    } // fim do método

    public void executarTurnoNPC() { // um turno do NPC atual
        if (encerrado || !jogadores[jogadorAtual].isNpc()) return; // só age se o jogo segue e for vez de NPC
        int indice = jogadores[jogadorAtual].primeiraCartaValida(this); // procura a primeira carta válida
        if (indice >= 0) jogar(indice); // achou: joga
        else comprar(); // não achou: compra e encerra a vez
    } // fim do método

    public void executarNPCs() { // roda os turnos dos NPCs até chegar ao humano
        while (!encerrado && jogadores[jogadorAtual].isNpc()) { // enquanto o jogo segue e a vez é de NPC
            executarTurnoNPC(); // executa o turno dele
        } // fim do laço
    } // fim do método

    public void verificarVitoria() { // confere o vencedor
        if (jogadores[jogadorAtual].getQuantidadeMao() == 0) { // jogador atual ficou sem cartas
            encerrado = true; // a partida termina
            registrar("Fim de jogo! Vencedor: " + jogadores[jogadorAtual].getNome()); // anuncia o vencedor
        } // fim do if
    } // fim do método

    public Carta getCartaMao(int indice) { return jogadores[0].getCarta(indice); } // carta da mão do humano
    public Carta getTopoJogo() { return pilhaJogo.verTopo(); } // carta do topo da pilha
    public int getQuantidadeMao() { return jogadores[0].getQuantidadeMao(); } // quantidade de cartas do humano
    public int getQuantidadeBaralho() { return baralho.getQuantidade(); } // quantidade de cartas no baralho
    public Jogador getJogador(int indice) { return jogadores[indice]; } // jogador da posição informada
    public int getJogadorAtual() { return jogadorAtual; } // índice de quem está na vez
    public int getSentido() { return sentido; } // sentido atual (1 ou -1)
    public String getCorAtual() { return corAtual; } // cor que está valendo
    public String getMensagem() { return mensagem; } // texto para a tela
    public boolean isEncerrado() { return encerrado; } // informa se a partida terminou
    public boolean isAguardandoCor() { return aguardandoCor; } // informa se falta o humano escolher a cor
} // fim da classe Jogo
