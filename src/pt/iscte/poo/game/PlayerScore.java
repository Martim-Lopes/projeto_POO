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
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(";");
        if (parts.length != 3) {
            return null;
        }
        try {
            String name = parts[0].trim();
            long seconds = Long.parseLong(parts[1].trim());
            int moves = Integer.parseInt(parts[2].trim());
            if (name.isEmpty() || seconds < 0 || moves < 0) {
                return null;
            }
            return new PlayerScore(name, seconds, moves);
        } catch (NumberFormatException e) {
            return null;
        }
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
