package letshangllc.stretchingroutinespro.content;

/**
 * Built-in stretch definition from bundled/network content.json (iOS parity).
 */
public final class StretchContent {
    public final String name;
    public final String instructions;
    public final int durationSeconds;
    public final String imageUrl;

    public StretchContent(String name, String instructions, int durationSeconds, String imageUrl) {
        this.name = name;
        this.instructions = instructions;
        this.durationSeconds = durationSeconds;
        this.imageUrl = imageUrl == null ? "" : imageUrl;
    }
}
