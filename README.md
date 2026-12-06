# Baba Is You — Projeto de Programação Orientada a Objetos (2025/2026)

Implementação em Java do jogo de puzzles **Baba Is You**, desenvolvida no âmbito da unidade curricular de **Programação Orientada a Objetos (POO)** do ISCTE-IUL.

## Autores — Grupo FG15
* **João Alves**
* **Martim Lopes**

---

## Sobre o Jogo

O jogador controla o **Baba** numa grelha bidimensional com o objetivo de alcançar a condição de vitória (`WIN`) em cada nível. O funcionamento do mundo pode ser alterado dinamicamente empurrando blocos de palavras (`BOX`, `IS`, `MOVE`, `STOP`, `WIN`) para formar ou desfazer regras na horizontal ou na vertical.

### Controlos
| Tecla | Ação |
| :--- | :--- |
| **Setas direcionais** (`↑`, `↓`, `←`, `→`) | Mover o Baba e empurrar objetos/palavras |
| **`R`** | Reiniciar o nível atual (ou reiniciar o jogo após vitória) |

---

## Elementos e Mecânicas Implementadas

### Elementos Base e Regras Dinâmicas
* **Baba (`baba`):** Personagem controlada pelo jogador; empurra cadeias de objetos movíveis (limitado a 1 bloco de palavra consecutivo por empurrão).
* **Palavras (`wordBox`, `wordIs`, `wordMove`, `wordStop`, `wordWin`):** Avaliadas pela classe `Rules` a cada jogada. Formar regras contraditórias em simultâneo (ex.: `BOX IS STOP` e `BOX IS MOVE`, ou `BOX IS STOP` e `BOX IS WIN`) provoca a derrota imediata e o reinício do nível.
* **Caixa (`box`):** Comporta-se de acordo com as regras ativas (`STOP`, `MOVE`, `WIN`). É o único objeto capaz de preencher buracos (`Hole`), transformando-se em `BoxInHole`.
* **Bandeira (`flag`):** Define o objetivo padrão de vitória (`WIN`).
* **Paredes (`Wall`, `CrackedWall`), Relva (`Grass`), Terra (`Dirt`) e Buracos (`Hole`):** Elementos estruturais e de terreno.

### Elementos Especiais e Extra
* **Bomba (`Bomb`):** Quando empurrada diretamente pelo Baba, acende o rastilho e explode ao fim de **10 ticks**, destruindo os objetos nas 8 posições adjacentes e convertendo `Wall` em `CrackedWall`.
* **Ácido (`Acid`):** Mata o Baba se for empurrado diretamente ou pisado. Ao entrar em contacto com uma `Rock` (empurrada contra o ácido ou vice-versa), dissolve a pedra.
* **Fantasma (`Ghost`):** Move-se por turnos na direção oposta à do Baba, atravessa paredes e empurra objetos sem acender bombas. Morre ao cair num buraco e elimina o Baba ao tocar-lhe.
* **Monstro (`Monster`):** Persegue o Baba em tempo real (a cada *tick* de 500 ms), escolhendo a casa vizinha mais próxima em linha reta sem inverter a marcha (exceto em becos sem saída).
* **Botão (`Button`) e Avião (`Plane`):** Ao pisar o botão no nível 3, o avião ativa-se e atravessa o mapa largando bombas acesas a cada 3 passos para abrir passagem nas paredes.

### Sistema de Pontuações (*Highscores*)
Ao concluir todos os níveis (`win.txt`), o jogador regista o seu nome e o sistema guarda o **Top 10** ordenado por menor tempo total (e menor número de movimentos em caso de empate) em `rooms/scores.txt`.

---

## Estrutura do Projeto

```text
├── rooms/                  # Ficheiros de configuração dos níveis e pontuações
│   ├── room0.txt           # Nível 0 (Introdução às regras e buracos)
│   ├── room1.txt           # Nível 1 (Bombas, ácido e fantasma)
│   ├── room2.txt           # Nível 2 (Combinação de regras e vitória por caixa)
│   ├── room3.txt           # Nível 3 (Botão, avião bombardeiro e monstro)
│   ├── win.txt             # Sala final de vitória
│   └── scores.txt          # Registo persistente do Top 10 Highscores
├── images/                 # Sprites (.png / .gif) usados pela ImageGUI
├── UsoAI.txt               # Relatório de utilização de ferramentas de IA
└── src/
    ├── objects/            # Entidades do jogo (GameObject, Baba, Box, Bomb, Ghost, Monster, Plane, etc.)
    └── pt/iscte/poo/
        ├── game/           # Motor e gestão de estado (Main, GameEngine, Room, Rules, RoomObjects, MapElements, PlayerScore)
        ├── gui/            # Interface gráfica fornecida (ImageGUI, ImageTile)
        ├── observer/       # Padrão Observer (Observed, Observer)
        └── utils/          # Utilitários geométricos (Point2D, Vector2D, Direction)
