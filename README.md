# 🃏 Uno em Java (Swing)

Jogo de **Uno** para desktop feito em Java com interface gráfica Swing. Um jogador humano enfrenta **três NPCs** controlados pelo computador, em uma partida completa do início ao fim.

Projeto acadêmico da disciplina de Java (Escola Superior Politécnica / UNINTER), com foco em **orientação a objetos**: encapsulamento, herança e polimorfismo.

---

## ✨ Funcionalidades

- 4 jogadores (1 humano + 3 NPCs), cada um com sua própria mão de 7 cartas iniciais
- Baralho de 108 cartas: 79 no baralho, 28 nas mãos e 1 na pilha de jogo no início
- Controle de vez e de sentido (horário/anti-horário)
- Validação de jogadas: jogada inválida mostra aviso, sem alterar a mão nem passar a vez
- Cartas especiais: **Bloqueio**, **Inverter**, **+2**, **Coringa** e **Coringa +4**
- Escolha de cor do coringa por botões (humano) ou automática (NPC)
- Reposição automática do baralho com a pilha de jogo, preservando a carta do topo
- Fim de partida com anúncio do vencedor e bloqueio de novas ações
- Interface com vez atual, sentido, cor atual, topo da pilha e quantidade de cartas de todos

---

## 📋 Regras adotadas

| Regra | Como funciona |
|---|---|
| Carta inicial | Sempre numérica; especiais retiradas voltam ao baralho, que é reembaralhado |
| Cartas coloridas | Jogáveis se combinam com a **cor atual** ou com o **número/símbolo** do topo |
| Bloqueio | O próximo jogador perde a vez |
| Inverter | Troca o sentido da partida |
| +2 | O próximo compra 2 cartas e perde a vez |
| Coringa | Jogável sobre qualquer carta; quem jogou escolhe a cor |
| Coringa +4 | Só é válido se a mão **não tiver cartas da cor atual**; o próximo compra 4 e perde a vez |
| Compra | Comprar encerra a vez (a carta comprada não é jogada no mesmo turno) |
| Sem acúmulo | Quem recebe +2 ou +4 compra e perde a vez; não pode responder com outra carta de compra |
| Vitória | Quem ficar sem cartas vence, depois de resolvido o efeito da última carta |

A cor escolhida no coringa fica guardada em `Jogo.corAtual`; o coringa continua sendo uma carta **"Sem cor"**.

**NPCs:** jogam a primeira carta válida da mão (percorrendo desde o índice 0). Se não houver, compram uma carta e passam a vez. Após um coringa, escolhem a cor da primeira carta colorida que ainda tiverem (ou sorteiam uma).

> Fora do escopo: pontuação entre partidas, desafio do +4, penalidade por não dizer "UNO", animações e atrasos entre turnos.

---

## 🚀 Como executar

**Requisito:** JDK 8 ou superior.

```bash
# clone o repositório
git clone <url-do-repositorio>
cd <pasta-do-repositorio>

# compile
javac -encoding UTF-8 *.java

# execute
java Main
```

---

## 🎮 Como jogar

1. O humano (**Você**) sempre começa.
2. Clique em uma carta da sua mão para jogá-la. Se for inválida, aparece um aviso.
3. Sem carta jogável? Clique no **Baralho** para comprar uma carta (isso encerra sua vez).
4. Ao jogar um **Coringa** ou **Coringa +4**, clique em um dos quatro botões de cor.
5. Depois da sua ação, os NPCs jogam automaticamente até chegar a sua vez de novo. O que cada um fez aparece na área de mensagens.

---

## 🗂️ Estrutura do projeto

| Arquivo | Responsabilidade |
|---|---|
| `Main.java` | Ponto de entrada; abre a `Tela` |
| `Tela.java` | Interface gráfica (Swing, `BorderLayout`); os cliques chamam métodos de `Jogo` |
| `Jogo.java` | Regras da partida: vez, sentido, cor atual, compras, reposição do baralho e vitória |
| `Jogador.java` | Participante (humano ou NPC) com mão própria e estratégia de NPC |
| `Baralho.java` | As 108 cartas; criação, embaralhamento e compra |
| `Pilha.java` | Pilha de jogo (cartas já jogadas) |
| `Carta.java` | Carta numérica e classe mãe das especiais |
| `CartaBloqueio.java` | Efeito do Bloqueio |
| `CartaInverter.java` | Efeito do Inverter |
| `CartaMaisDois.java` | Efeito do +2 |
| `CartaCoringa.java` | Efeito do Coringa |
| `CartaMaisQuatro.java` | Efeito do Coringa +4 |

### Diagrama de classes

```mermaid
classDiagram
    class Carta {
        -String cor
        -String valor
        +getCor() String
        +getValor() String
        +mostrar() String
        +aplicarEfeito(Jogo jogo)
    }
    Carta <|-- CartaBloqueio
    Carta <|-- CartaInverter
    Carta <|-- CartaMaisDois
    Carta <|-- CartaCoringa
    Carta <|-- CartaMaisQuatro

    class Jogo {
        -Baralho baralho
        -Pilha pilhaJogo
        -Jogador[] jogadores
        -int jogadorAtual
        -int sentido
        -String corAtual
        +jogar(int indice)
        +comprar()
        +executarNPCs()
    }
    class Jogador {
        -String nome
        -boolean npc
        -Carta[] mao
    }
    class Baralho
    class Pilha
    class Tela

    Jogo o-- Baralho
    Jogo o-- Pilha
    Jogo o-- "4" Jogador
    Jogador o-- "*" Carta
    Baralho o-- "*" Carta
    Pilha o-- "*" Carta
    Tela --> Jogo
```

---

## 🧠 Polimorfismo na prática

O `Jogo` **não** usa uma sequência de `if` por símbolo para aplicar efeitos. Ele apenas chama:

```java
carta.aplicarEfeito(this);
```

Como os vetores são `Carta[]` mas guardam objetos das subclasses, o Java executa o `aplicarEfeito` da classe real da carta:

| Classe | Efeito |
|---|---|
| `Carta` (numérica) | Nenhum |
| `CartaBloqueio` | `jogo.pularProximo()` |
| `CartaInverter` | `jogo.inverterSentido()` |
| `CartaMaisDois` | `jogo.comprarParaProximo(2)` + `jogo.pularProximo()` |
| `CartaCoringa` | `jogo.solicitarCor()` |
| `CartaMaisQuatro` | `jogo.comprarParaProximo(4)` + `jogo.pularProximo()` + `jogo.solicitarCor()` |

Os cinco tipos especiais são criados em `Baralho.adicionar`, conforme o valor recebido.

---

## 🔁 Fluxo de uma jogada

1. **Validar** com `podeJogar`, antes de remover a carta da mão.
2. **Remover** a carta da mão e **empilhá-la** na pilha de jogo.
3. **Atualizar** `corAtual` se a carta tiver cor.
4. **Aplicar o efeito** (uma única vez) via `aplicarEfeito`.
5. **Finalizar**: se há escolha de cor pendente, devolve o controle à tela; senão verifica a vitória e passa a vez.

A escolha de cor do humano **não usa laço de espera**: `aguardandoCor = true` devolve o controle à tela, e o clique no botão de cor chama `escolherCor`, que retoma a jogada.

---

## ✅ Testes

Além do uso manual pela interface, o jogo foi validado com uma simulação sem janela de **5.000 partidas completas**, conferindo a cada rodada que a soma de cartas (baralho + pilha + 4 mãos) permanece **108**. Todas as partidas chegaram ao fim.

---

## 🛠️ Tecnologias

- Java 8+
- Swing (`javax.swing`, `java.awt`)

---

## 👤 Autor

Seu Nome — [@seu-usuario](https://github.com/seu-usuario)

> Projeto desenvolvido para fins educacionais.
