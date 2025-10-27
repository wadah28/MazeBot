package de.soen.bot;

public sealed interface Direction permits Direction.North, Direction.East, Direction.South, Direction.West {
    public static Direction North = new North();
    public static Direction East = new East();
    public static Direction South = new South();
    public static Direction West = new West();

    public static Direction[] all = new Direction[] {
            East, North, West, South, 
    };

    record North() implements Direction {
        public String toString() {
            return "North";
        }
    }

    record East() implements Direction {
        public String toString() {
            return "East";
        }
    }

    record South() implements Direction {
        public String toString() {
            return "South";
        }
    }

    record West() implements Direction {
        public String toString() {
            return "West";
        }
    }
}
