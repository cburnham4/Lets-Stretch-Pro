package letshangllc.stretchingroutinespro.content;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Built-in routine from content.json. Stable ids stay in the high 999xx range so
 * they never collide with SQLite AUTOINCREMENT custom routine ids.
 */
public final class RoutineContent {
    public final int id;
    public final String name;
    public final String imageUrl;
    public final List<String> stretchNames;

    public RoutineContent(int id, String name, String imageUrl, List<String> stretchNames) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl == null ? "" : imageUrl;
        this.stretchNames = Collections.unmodifiableList(new ArrayList<>(stretchNames));
    }
}
