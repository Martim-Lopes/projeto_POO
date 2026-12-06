# Box is Magic

Projeto de Programação Orientada aos Objetos, 2026/2027 (ISCTE-IUL).

**Grupo FG15**

| Nome | Número de aluno |
|---|---|
| João Alves |     138836 |
| Martim Lopes |     138809 |

Versão simplificada do *Baba is You*. O jogador controla a Baba, empurra objetos, forma frases com palavras e tenta chegar ao objetivo de cada nível.

---

## 1. Como executar

- Classe principal: `pt.iscte.poo.game.Main`.
- O diretório de trabalho tem de ser a **raiz do projeto**, onde estão as pastas `images/` e `rooms/`.
- Código em Java (usa `List.of`, `String.isBlank` e `java.time.Instant`, por isso Java 11 ou superior; o projeto está configurado com JavaSE-25).
- As classes `ImageGUI`, `ImageTile`, `Point2D`, `Vector2D`, `Direction` e o padrão Observer são os fornecidos pelos docentes e **não foram alterados**.

### Controlos

| Tecla | Ação |
|---|---|
| Setas | mover a Baba |
| R | reiniciar o nível atual (os movimentos feitos nesse nível deixam de contar para o total) |

A barra de estado mostra: `Level | Movimentos (do nível) | Total | Tempo`.

---

## 2. Estrutura do código

```
src/
├── objects/                 modelo do jogo (objetos e interfaces)
├── pt/iscte/poo/game/       motor de jogo, regras e pontuações
└── pt/iscte/poo/{gui,observer,utils}/   código fornecido (não alterado)
images/                      imagens dos objetos
rooms/                       níveis (room0.txt ... roomN.txt), win.txt e scores.txt
```

### Hierarquia e interfaces

```
GameObject (abstrata, implementa ImageTile)
 ├─ Baba, Ghost, Monster          personagens
 ├─ Wall, CrackedWall, Dirt, Grass, Hole, BoxInHole, Flag, Button, Plane
 ├─ Rock, Bomb, Acid, Box          objetos empurráveis (implementam Pushable)
 └─ WordObject (abstrata)          palavras
      └─ WordBox, WordIs, WordWin, WordMove, WordStop

Pushable     canBePushed, onPushed, onFallInHole (o que acontece ao cair num buraco)
Interactive  onPlayerEnter (o que acontece quando a Baba entra no objeto)
```

- **`GameObject`** guarda posição, imagem e camada de desenho, e define `isPassable()` (por defeito `true`). Quem bloqueia a passagem sobrepõe-no.
- **`WordObject`** evita repetir o código das 5 palavras e guarda o seu `WordType`.
- **`Pushable`**: o `Room` e o Baba só falam com esta interface, sem saber o tipo concreto. Cada objeto decide o que lhe acontece num buraco (`onFallInHole`).
- **`Interactive`**: o `Hole`, a `Flag`, a `Box` (com `WIN`), o `Ghost`, o `Monster`, `o Acid` e o `Button` decidem sozinhos o que fazem à Baba quando ela os toca.

### Classes do motor (`pt.iscte.poo.game`)

| Classe | Responsabilidade |
|---|---|
| `GameEngine` | Execução do jogo. Teclas, ticks, níveis, vitória, mortes, tempo e pontuações |
| `Room` | Sala de um nível: lista de objetos, leitura do ficheiro, colisões, interações, ticks |
| `Rules` | Interpreta as frases `BOX IS ...` e diz que propriedades estão ativas e se há contradição |
| `MapElements` | *Enum* dos caracteres do mapa (`X`, `x`, `H`, `g`), cada constante cria o seu objeto |
| `RoomObjects` | *Enum* dos nomes dos objetos do ficheiro (`rock`, `wordBox`, ...), cada constante cria o seu objeto |
| `PlayerScore` | Uma pontuação (nome, segundos, movimentos); implementa `Comparable` |

---

## 3. Formato dos níveis

```
<colunas>,<linhas>
<mapa: exatamente <linhas> linhas com <colunas> caracteres>
(linha em branco)
<objetos, um por linha>
```

- **Mapa:** `X` parede, `x` parede rachada, `H` buraco, `g` erva (decorativa) e espaço para chão. O chão (`dirt`) é colocado em todas as células primeiro.
- **Objetos:** `nome,x,y`. A Baba e o fantasma levam ainda a direção inicial: `baba,x,y,r` (`u`, `d`, `l` ou `r`).
- **Nomes:** `baba`, `ghost`, `rock`, `bomb`, `box`, `flag`, `acid`, `monster`, `plane`, `button`, `wordBox`, `wordIs`, `wordWin`, `wordMove`, `wordStop`.
- Os níveis são `room0.txt`, `room1.txt`, ... e o jogo começa sempre em `room0`. Passa-se ao seguinte ao atingir o objetivo. Depois do último nível carrega-se `win.txt` (ecrã final) e mostra-se a tabela de pontuações.

| Nível | Elementos que testa |
|---|---|
| 0 | caixas, `BOX IS MOVE`, bandeira |
| 1 | pedras, bomba, `BOX IS STOP`, ácido, fantasma |
| 2 | `BOX IS MOVE` / `WIN` / `STOP`, ácido, fantasma |
| 3 | botão, avião, monstro, `BOX IS MOVE` |

---

## 4. Decisões e interpretações do enunciado

### Palavras e regras
- Uma frase é `BOX IS <WIN|MOVE|STOP>`, lida da esquerda para a direita ou de cima para baixo. O mesmo `IS` pode servir uma frase horizontal e outra vertical. As regras são recalculadas do zero depois de cada empurrão.
- **Não se empurram duas palavras seguidas.**
- Estado da `Box` por regra: sem regras é transponível; `STOP` intransponível; `MOVE` empurrável; `WIN` dá a vitória ao entrar nela.
- **Contradições** (reiniciam o nível): `STOP` com `MOVE`, `MOVE` com `WIN` e `STOP` com `WIN`. No último caso, a caixa ficaria intransponível e a vitória por ela inalcançável.

### Buraco
- A Baba morre ao entrar. Qualquer objeto empurrado para lá (pedra, palavra, bomba, ácido) desaparece e o buraco fica.
- A `Box` tapa o buraco e passa a `BoxInHole` (transponível e já não empurrável).

### Bomba
- O rastilho só acende se a Baba a empurrar **diretamente**. Empurrada por outro objeto não acende. Enquanto arde pode continuar a ser empurrada sem recomeçar a contagem.
- Explode ao fim de 10 ticks (um tick = 500 ms). Remove-se a si e todos os objetos nas 8 casas à volta (o chão fica), as `Wall` passam a `CrackedWall` e a Baba morre se estiver nessas casas. Uma bomba vizinha é removida mas não explode.

### Ácido
- Empurrado **diretamente** pela Baba, mata-a. Empurrado por outro objeto, move-se sem a matar.
- Pedra contra o ácido: a pedra desaparece e o ácido fica parado. Ácido contra pedra: a pedra desaparece e o ácido ocupa o lugar dela.
- Desaparece se cair num buraco.

### Fantasma
- Move-se **apenas quando a Baba se move** e na direção **oposta**. Não sai da grelha.
- Atravessa paredes. Não atravessa a `Box` com `BOX IS STOP`.
- Empurra em segurança os objetos empurráveis: não acende bombas nem morre (nem mata) ao empurrar o ácido.
- Objetos empurrados pela Baba passam pelo fantasma.
- Desaparece com uma explosão ou se cair num buraco.
- Mata a Baba se a tocar (ou se ela entrar nele). Interpretámos "ou com a bandeira" como: se o fantasma ficar na casa da bandeira, também mata a Baba.

### Extras do grupo
- **Monstro:** persegue a Baba com a regra de movimento dos fantasmas do Pac-Man. Em cada tick escolhe, entre as casas vizinhas livres, a mais próxima da Baba (distância em linha reta), nunca inverte a marcha exceto num beco sem saída, e desempata por cima, esquerda, baixo, direita. Evita buracos e outros monstros. Mata a Baba ao apanhá-la ou se ela entrar nele.
- **Botão e avião:** quando a Baba pisa o botão, o avião começa a deslocar-se uma casa por tick para a direita e larga uma bomba acesa de 3 em 3 passos. Sai do jogo ao chegar ao limite da grelha.

### Morte, reinício e pontuação
- A morte reinicia automaticamente o nível e mostra um aviso. As contradições fazem o mesmo.
- **Pontuação:** tempo (segundos desde o início do jogo) e total de movimentos até ao fim do último nível. Pede-se o nome (em branco fica "Anonimo") e a tabela mostra os **10 melhores**, ordenados por tempo e, em caso de empate, por movimentos.
- Os resultados ficam em `rooms/scores.txt`, uma linha por jogador no formato `nome;segundos;movimentos`. O `;` é retirado do nome.
- No ecrã final, **R** começa um jogo novo com o tempo e o total repostos.

---

## 5. Limitações e correções conhecidas

- O tempo da pontuação continua a contar enquanto há uma janela de diálogo aberta.
- Os ficheiros de nível exigem linhas do mapa com a largura exata indicada na primeira linha.
- O `Room.onTick` chama diretamente a `Bomb`, o `Monster` e o `Plane`; uma interface `Tickable` tornaria isto mais flexível.
- A lógica de empurrar uma cadeia de objetos existe na `Baba` e, de forma semelhante, no `Ghost`.

## 6. Uso de Inteligência Artificial

Ver o ficheiro `UsoIA`.