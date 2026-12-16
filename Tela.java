import java.awt.*; // classes de layout, cores e dimensões
import javax.swing.*; // componentes de janela (JFrame, JButton, JLabel...)

public class Tela { // interface gráfica do jogo
    private Jogo jogo; // objeto que controla as regras
    private JFrame janela; // janela principal
    private JPanel painelCentro; // área central: baralho, pilha, estado, mensagens e cores
    private JPanel painelMao; // botões das cartas do humano
    private JButton botaoBaralho; // botão do baralho (compra uma carta)
    private JLabel textoPilhaJogo; // mostra a carta do topo da pilha
    private JPanel painelNorte; // painel do NPC 2
    private JPanel painelLeste; // painel do NPC 1
    private JPanel painelOeste; // painel do NPC 3
    private JLabel[] textosNPC; // nome e quantidade de cartas de cada NPC
    private JLabel textoEstado; // vez, sentido e cor atual
    private JLabel textoMensagem; // avisos e resultado da partida
    private JPanel painelCores; // painel com os botões de escolha de cor
    private JButton[] botoesCores; // um botão para cada cor

    public Tela() { // construtor: monta a janela
        jogo = new Jogo(); // cria uma nova partida
        janela = new JFrame("Uno"); // cria a janela com o título Uno
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // fechar a janela encerra o programa
        janela.setLayout(new BorderLayout(10, 10)); // organiza a janela em norte, sul, leste, oeste e centro

        botaoBaralho = new JButton(); // cria o botão do baralho
        botaoBaralho.setPreferredSize(new Dimension(150, 90)); // define o tamanho do botão
        botaoBaralho.addActionListener(e -> { // lambda executada ao clicar no baralho
            jogo.comprar(); // humano compra e encerra a vez
            jogo.executarNPCs(); // NPCs jogam até voltar ao humano
            atualizarTela(); // redesenha a tela
        }); // fim da lambda
        textoPilhaJogo = new JLabel("", SwingConstants.CENTER); // rótulo da pilha, texto centralizado
        textoPilhaJogo.setOpaque(true); // permite pintar o fundo do rótulo
        textoPilhaJogo.setPreferredSize(new Dimension(170, 90)); // define o tamanho do rótulo

        JPanel painelCartas = new JPanel(); // painel que junta baralho e pilha
        painelCartas.add(botaoBaralho); // coloca o botão do baralho
        painelCartas.add(textoPilhaJogo); // coloca o topo da pilha ao lado
        textoEstado = new JLabel("", SwingConstants.CENTER); // rótulo do estado da partida
        JPanel painelTopo = new JPanel(new GridLayout(2, 1)); // painel de duas linhas
        painelTopo.setPreferredSize(new Dimension(500, 200)); // altura reservada para as cartas e o estado
        painelTopo.add(painelCartas); // linha 1: baralho e pilha
        painelTopo.add(textoEstado); // linha 2: estado

        textoMensagem = new JLabel("", SwingConstants.CENTER); // rótulo das mensagens

        painelCores = new JPanel(); // painel dos botões de cor
        String[] cores = {"Vermelho", "Amarelo", "Verde", "Azul"}; // nomes das quatro cores
        botoesCores = new JButton[4]; // vetor dos quatro botões
        for (int i = 0; i < 4; i++) { // cria um botão por cor
            String cor = cores[i]; // cor deste botão (variável própria para a lambda)
            botoesCores[i] = new JButton(cor); // cria o botão com o nome da cor
            pintar(botoesCores[i], cor); // pinta o botão com a cor
            botoesCores[i].addActionListener(e -> { // lambda executada ao clicar na cor
                jogo.escolherCor(cor); // informa a cor escolhida ao jogo
                jogo.executarNPCs(); // NPCs jogam até voltar ao humano
                atualizarTela(); // redesenha a tela
            }); // fim da lambda
            painelCores.add(botoesCores[i]); // coloca o botão no painel
        } // fim do laço

        painelCentro = new JPanel(new BorderLayout()); // painel central com layout próprio
        painelCentro.add(painelTopo, BorderLayout.NORTH); // cartas e estado no alto
        painelCentro.add(new JScrollPane(textoMensagem), BorderLayout.CENTER); // mensagens com barra de rolagem
        painelCentro.add(painelCores, BorderLayout.SOUTH); // botões de cor embaixo

        textosNPC = new JLabel[3]; // vetor dos rótulos dos três NPCs
        for (int i = 0; i < 3; i++) { // cria cada rótulo
            textosNPC[i] = new JLabel("", SwingConstants.CENTER); // rótulo centralizado
            textosNPC[i].setPreferredSize(new Dimension(130, 50)); // tamanho do rótulo
        } // fim do laço
        painelLeste = new JPanel(new GridBagLayout()); // painel que centraliza o conteúdo
        painelLeste.add(textosNPC[0]); // NPC 1 fica à direita (leste)
        painelNorte = new JPanel(); // painel do norte
        painelNorte.add(textosNPC[1]); // NPC 2 fica em cima (norte)
        painelOeste = new JPanel(new GridBagLayout()); // painel que centraliza o conteúdo
        painelOeste.add(textosNPC[2]); // NPC 3 fica à esquerda (oeste)

        painelMao = new JPanel(); // painel que recebe os botões das cartas
        JScrollPane rolagemMao = new JScrollPane(painelMao); // rolagem para quando a mão ficar grande
        rolagemMao.setPreferredSize(new Dimension(900, 110)); // tamanho da área da mão

        janela.add(painelCentro, BorderLayout.CENTER); // centro: mesa de jogo
        janela.add(rolagemMao, BorderLayout.SOUTH); // sul: mão do humano
        janela.add(painelNorte, BorderLayout.NORTH); // norte: NPC 2
        janela.add(painelLeste, BorderLayout.EAST); // leste: NPC 1
        janela.add(painelOeste, BorderLayout.WEST); // oeste: NPC 3

        atualizarTela(); // preenche a tela com o estado inicial
        janela.setSize(950, 600); // tamanho da janela
        janela.setLocationRelativeTo(null); // centraliza a janela no monitor
        janela.setVisible(true); // mostra a janela
    } // fim do construtor

    public void atualizarTela() { // redesenha tudo conforme o estado do jogo
        boolean podeAgir = jogo.getJogadorAtual() == 0 // é a vez do humano
                && !jogo.isAguardandoCor() && !jogo.isEncerrado(); // e não há escolha de cor pendente nem fim de jogo

        botaoBaralho.setText("Baralho (" + jogo.getQuantidadeBaralho() + ")"); // mostra quantas cartas há no baralho
        botaoBaralho.setEnabled(podeAgir); // só deixa comprar quando pode agir

        Carta topo = jogo.getTopoJogo(); // carta do topo da pilha
        textoPilhaJogo.setText(topo.mostrar()); // mostra cor e valor do topo
        pintar(textoPilhaJogo, topo.getCor()); // pinta o rótulo com a cor do topo

        for (int i = 0; i < 3; i++) { // atualiza os três NPCs
            Jogador npc = jogo.getJogador(i + 1); // NPCs ficam nas posições 1, 2 e 3
            textosNPC[i].setText("<html><center>" + npc.getNome() + "<br>" // nome do NPC
                    + npc.getQuantidadeMao() + " cartas</center></html>"); // só a quantidade, sem revelar as cartas
        } // fim do laço

        String sentido = jogo.getSentido() == 1 ? "0 → 1 → 2 → 3" : "3 → 2 → 1 → 0"; // texto do sentido atual
        textoEstado.setText("Vez: " + jogo.getJogador(jogo.getJogadorAtual()).getNome() // nome de quem está na vez
                + "  |  Sentido: " + sentido + "  |  Cor atual: " + jogo.getCorAtual() // sentido e cor atual
                + "  |  Suas cartas: " + jogo.getQuantidadeMao()); // quantidade de cartas do humano
        textoMensagem.setText("<html><center>" // abre HTML para permitir várias linhas
                + jogo.getMensagem().replace("\n", "<br>") + "</center></html>"); // troca quebras de linha por <br>

        painelCores.setVisible(jogo.isAguardandoCor()); // mostra os botões de cor só quando há escolha pendente
        for (JButton botao : botoesCores) { // para cada botão de cor
            botao.setEnabled(jogo.isAguardandoCor() && !jogo.isEncerrado()); // habilita só durante a escolha
        } // fim do laço

        painelMao.removeAll(); // remove os botões antigos da mão
        for (int i = 0; i < jogo.getQuantidadeMao(); i++) { // percorre a mão do humano
            adicionarBotaoCarta(i); // cria o botão de cada carta
        } // fim do laço
        painelMao.revalidate(); // recalcula o layout da mão
        painelMao.repaint(); // redesenha a mão
    } // fim do método

    public void adicionarBotaoCarta(int indice) { // cria o botão de uma carta da mão
        Carta carta = jogo.getCartaMao(indice); // carta desse índice
        JButton botao = new JButton("<html><center>" + carta.getCor() + "<br><b>" // texto com a cor
                + carta.getValor() + "</b></center></html>"); // e o valor em negrito
        botao.setPreferredSize(new Dimension(100, 70)); // tamanho do botão
        pintar(botao, carta.getCor()); // pinta com a cor da carta
        botao.setEnabled(jogo.getJogadorAtual() == 0 // só habilita na vez do humano
                && !jogo.isAguardandoCor() && !jogo.isEncerrado()); // sem escolha de cor pendente e sem fim de jogo
        botao.addActionListener(e -> { // lambda executada ao clicar na carta
            jogo.jogar(indice); // tenta jogar a carta
            jogo.executarNPCs(); // NPCs jogam até voltar ao humano
            atualizarTela(); // redesenha a tela
        }); // fim da lambda
        painelMao.add(botao); // coloca o botão na mão
    } // fim do método

    private void pintar(JComponent componente, String cor) { // pinta um componente conforme o nome da cor
        Color fundo = Color.DARK_GRAY; // cinza escuro para "Sem cor"
        if (cor.equals("Vermelho")) fundo = new Color(190, 30, 30); // tom de vermelho
        else if (cor.equals("Amarelo")) fundo = new Color(245, 205, 40); // tom de amarelo
        else if (cor.equals("Verde")) fundo = new Color(30, 125, 55); // tom de verde
        else if (cor.equals("Azul")) fundo = new Color(30, 85, 180); // tom de azul
        componente.setBackground(fundo); // aplica a cor de fundo
        componente.setForeground(cor.equals("Amarelo") ? Color.BLACK : Color.WHITE); // letra preta no amarelo, branca nos demais
        componente.setOpaque(true); // garante que o fundo seja desenhado
    } // fim do método
} // fim da classe Tela
