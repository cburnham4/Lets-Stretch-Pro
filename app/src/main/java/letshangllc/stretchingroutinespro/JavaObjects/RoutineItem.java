package letshangllc.stretchingroutinespro.JavaObjects;

import android.graphics.Bitmap;

/**
 * Row model for the home routine list (built-in or custom).
 * Keeps legacy fields used by RoutineListAdapter / older call sites.
 */
public class RoutineItem {
    public final int id;
    public final String name;
    public final boolean custom;
    public Integer drawableRes;
    public Bitmap bitmap;
    public String imageUrl;

    /** Legacy alias used by RoutineListAdapter. */
    public Bitmap icon;
    private int routineIconIndex;

    public RoutineItem(int id, int drawableRes, String name) {
        this.id = id;
        this.drawableRes = drawableRes;
        this.routineIconIndex = drawableRes;
        this.name = name;
        this.custom = false;
    }

    public RoutineItem(int id, Bitmap bitmap, String name) {
        this.id = id;
        this.bitmap = bitmap;
        this.icon = bitmap;
        this.name = name;
        this.custom = true;
    }

    public RoutineItem(int id, String name, String imageUrl, Integer drawableRes, boolean custom) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.drawableRes = drawableRes;
        if (drawableRes != null) {
            this.routineIconIndex = drawableRes;
        }
        this.custom = custom;
    }

    public int getRoutineIconIndex() {
        return routineIconIndex;
    }

    public void setRoutineIconIndex(int routineIconIndex) {
        this.routineIconIndex = routineIconIndex;
        this.drawableRes = routineIconIndex;
    }

    public String getName() {
        return name;
    }
}
