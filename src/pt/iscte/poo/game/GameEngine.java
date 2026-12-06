package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

import objects.Baba;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;

public class GameEngine implements Observer {

    private static GameEngine INSTANCE = new GameEngine();
    private static final String ROOMS_DIRECTORY = "rooms";

    private Room currentRoom;
    private int lastTickProcessed = 0;
    private int level = 0;
    private int totalMoves = 0;
    private int moves = 0;
    private boolean gameWon = false;
    private Instant start;



    private GameEngine() {
        start = Instant.now();
        loadLevel(this.level);
    }

    public static GameEngine getInstance() {
        return INSTANCE;
    }

    public void loadLevel(int level) {
        File file = new File(ROOMS_DIRECTORY + "/room" + level + ".txt");
        currentRoom = Room.readRoom(file);
        moves=0;
        // o monster assim nao acumula movimentos enquanto o nivel esta a carregar
        lastTickProcessed = ImageGUI.getInstance().getTicks();
        updateGUI();
        updateStatusMessage();
    }

    @Override
    public void update(Observed source) {

        if (currentRoom == null || getPlayer() == null) {
            return;
        }

        if (ImageGUI.getInstance().wasKeyPressed()) {
            int k = ImageGUI.getInstance().keyPressed();

            if (k == KeyEvent.VK_R) {
                // ao carregar no R tiramos os moves feitos nesse nivel
                totalMoves = totalMoves - moves;
                restart("", "", false);
            }

            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN) {
                Direction d = Direction.directionFor(k);
                if (getPlayer().move(d, currentRoom)) {
                    totalMoves++;
                    moves++;
                    currentRoom.moveGhosts(d);
                    if (currentRoom.hasContradiction()) {
                        //ver se as regras das palavras são contraditorias ou se estao repetidas
                        restart("Regra contraditoria", "Nao e permitido ter duas condicoes em simultaneo!", true);
                    } else if (!gameWon) {
                        handleVictory();
                    }
                }
            }
        }
        int t = ImageGUI.getInstance().getTicks();
        while (lastTickProcessed < t) {
            processTick();
            //atualizar os objetos que atualizam a cada tick
            if (!gameWon && currentRoom != null) {
                currentRoom.onTick();
            }
        }
        // ver se e preciso atualizar
        if (currentRoom != null && currentRoom.needsGuiUpdate()) {
            updateGUI();
        }
        // reinicar quando o jogador morre
        if (currentRoom != null && !getPlayer().isAlive()) {
            restart("Morreste", "Tem mais cuidado para a proxima!", true);
        }
        if (!gameWon) {
            updateStatusMessage();
        }
        ImageGUI.getInstance().update();
    }

    private void processTick() {
        lastTickProcessed++;
    }

    // da update ao que vemos no mapa
    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI.getInstance().clearImages();
            ImageGUI.getInstance().addImages(currentRoom.getObjects());
            currentRoom.clearGuiUpdate();
        }
    }

    // da update a mensagem que aparece em cima na janela do jogo
    private void updateStatusMessage() {
        long seconds = Duration.between(start, Instant.now()).getSeconds();
        ImageGUI.getInstance().setStatusMessage("Level " + level + " | Movimentos: " + moves + " | Total: " + totalMoves + " | R: reiniciar | Tempo: " + seconds);
    }

    public Baba getPlayer() {
        return currentRoom.getPlayer();
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    // reinicia um nivel e imprime ou nao uma mensagem com um aviso, por exemplo que morreste
    public void restart(String messageTitle, String message, boolean printMsg) {
        if (printMsg) {
            updateGUI();
            ImageGUI.getInstance().update();
            ImageGUI.getInstance().showMessage(messageTitle, message);
        }
        if (gameWon) {
            level = 0;
            totalMoves = 0;
            start = Instant.now();
            gameWon = false;
        }
        loadLevel(this.level);
    }

    // faz o registo do tempo no ficheiro dos scores
    private void registTime() {
        long seconds = Duration.between(start, Instant.now()).getSeconds();
        String nome = ImageGUI.getInstance().askUser("Insira o seu nome:");
        if (nome == null || nome.trim().isEmpty()) {
            // se o player nao colocar nome fia anonimo
            nome = "Anonimo";
        } else {
            // tirar o ; do nome porque da confusao depois
            nome = nome.replace(";", "").trim();
        }
        List<PlayerScore> scores = new ArrayList<>();
        File file = new File(ROOMS_DIRECTORY + "/scores.txt");
        if (file.exists()) {
            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    PlayerScore s = PlayerScore.fromLine(sc.nextLine());
                    if (s != null) {
                        scores.add(s);
                    }
                }
            } catch (FileNotFoundException e) {
                ImageGUI.getInstance().showMessage("Erro", "Erro ao ler o ficheiro de pontuacoes.");
            }
        }
        scores.add(new PlayerScore(nome, seconds, totalMoves));
        Collections.sort(scores);
        // so apresentar os 10 players com maior score
        if (scores.size() > 10) {
            // lista dos top 10
            scores = new ArrayList<>(scores.subList(0, 10));
        }
        try (PrintWriter p = new PrintWriter(file)) {
            for (PlayerScore s : scores) {
                // escrever no ficheiro o top 10
                p.println(s.toFileLine());
            }
        } catch (FileNotFoundException e) {
            ImageGUI.getInstance().showMessage("Erro", "Erro ao gravar o ficheiro de pontuacoes.");
        }
        StringBuilder sb = new StringBuilder("Top 10 Highscores:\n\n");
        for (int i = 0; i < scores.size(); i++) {
            sb.append(i + 1).append(". ").append(scores.get(i)).append("\n");
        }
        ImageGUI.getInstance().showMessage("Highscores", sb.toString());
        lastTickProcessed = ImageGUI.getInstance().getTicks();
    }

    // da conta da vitoria
    private void handleVictory() {
        if (!currentRoom.isWin()) {
            return;
        }
        File nextRoom = new File(ROOMS_DIRECTORY + "/room" + (level + 1) + ".txt");
        if (nextRoom.exists()) {
            level++;
            loadLevel(level);
        } else {
            File winFile = new File(ROOMS_DIRECTORY + "/win.txt");
            if (winFile.exists()) {
                currentRoom = Room.readRoom(winFile);
                updateGUI();
            }
            gameWon = true;
            ImageGUI.getInstance().setStatusMessage("Parabens chegaste ao final do jogo | Prime R para reiniciar");
            registTime();
        }
    }
}
