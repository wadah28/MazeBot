package de.soen.bot.maze;

public record Floor() implements Cell {
    @Override public boolean canTraverse() { return true; }
    
    @Override public String toString() {
        return "Floor";
    }
}
