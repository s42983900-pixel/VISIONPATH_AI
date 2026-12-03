package navassist.model;

/** Built-in demo environment. */
public final class MapFactory {
    private MapFactory() {}

    public static GridMap createDefault() {
        return GridMap.parse(new String[] {
            "####################",
            "#S...P.....#.......#",
            "#.##.......#.#####.#",
            "#.#....V...#.#...#.#",
            "#.#.######...#.#.#.#",
            "#...#....#.....#...#",
            "###.#.HH.#.#####.###",
            "#...#....#.....#...#",
            "#.#####.####.#.#.#.#",
            "#.....o.....#.#...D#",
            "#.##########.#.#####",
            "#o.................#",
        });
    }
}
