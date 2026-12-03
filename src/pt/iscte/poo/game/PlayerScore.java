package pt.iscte.poo.game;

import java.sql.Time;

public class PlayerScore implements Comparable<PlayerScore>{

    private final String name;
    private final long seconds;
    private final int moves;

    public PlayerScore(String name, long seconds, int moves) {
        this.name = name;
        this.seconds = seconds;
        this.moves = moves;
    }

    //transforma uma linha num playerScore
    public static PlayerScore fromLine(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            return null;
        }
        return new PlayerScore(parts[0].trim(), Long.parseLong(parts[1].trim()), Integer.parseInt(parts[2].trim()));
    }

    // funcao para escrevermos um playerScore no ficheiro
    public String toFileLine() {
        return name + ";" + seconds + ";" + moves;
    }

    // comprarar 2 scores
    @Override
    public int compareTo(PlayerScore other) {
        int comp = Long.compare(this.seconds, other.seconds);
        if (comp != 0) {
            return comp;
        }
        return Integer.compare(this.moves, other.moves);
    }

    @Override
    public String toString() {
        return name + " - " + seconds + "s (" + moves + " movimentos)";
    }
}
