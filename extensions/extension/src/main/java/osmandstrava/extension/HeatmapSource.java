package osmandstrava.extension;

import java.util.Locale;

/** The heatmap variants Strava offers. The same choices as in the JOSM Strava Heatmap plugin. */
final class HeatmapSource {

    enum Sport {
        ALL("All"), RIDE("Ride"), RUN("Run, walk, hike"), WATER("Water"), WINTER("Winter");

        private final String label;

        Sport(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    enum Color {
        HOT("Hot"), BLUE("Blue"), PURPLE("Purple"), GRAY("Gray"), BLUERED("Blue-red"), ORANGE("Orange");

        private final String label;

        Color(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private HeatmapSource() {
    }

    /** OsmAnd stores tiles by source name, so it must differ for each sport and color. */
    static String name(Sport sport, Color color) {
        return "Strava Heatmap (" + key(sport) + ", " + key(color) + ")";
    }

    static String urlTemplate(Sport sport, Color color) {
        return StravaCookies.TILES + "identified/globalheat/" + key(sport) + "/" + key(color)
                + "/{0}/{1}/{2}.png?v=19";
    }

    private static String key(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT);
    }
}
