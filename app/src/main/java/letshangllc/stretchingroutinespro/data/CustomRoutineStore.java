package letshangllc.stretchingroutinespro.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;

import java.util.ArrayList;
import java.util.List;

import letshangllc.stretchingroutinespro.JavaObjects.RoutineItem;
import letshangllc.stretchingroutinespro.JavaObjects.Stretch;
import letshangllc.stretchingroutinespro.helpers.DbBitmapUtility;

/**
 * Reads/writes user custom routines in the legacy SQLite schema so upgrades keep data.
 */
public final class CustomRoutineStore {
    private final StretchesDBHelper helper;

    public CustomRoutineStore(Context context) {
        this.helper = new StretchesDBHelper(context);
    }

    public List<RoutineItem> loadCustomRoutines() {
        List<RoutineItem> items = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(
                DBTableConstants.ROUTINE_TABLE_NAME,
                new String[]{
                        DBTableConstants.ROUTINE_ID,
                        DBTableConstants.ROUTINE_NAME,
                        DBTableConstants.ROUTINE_IMAGE
                },
                null, null, null, null, null);
        try {
            while (c.moveToNext()) {
                int id = c.getInt(0);
                String name = c.getString(1);
                byte[] bytes = c.getBlob(2);
                if (bytes == null) {
                    items.add(new RoutineItem(id, name, null, null, true));
                } else {
                    Bitmap bitmap = DbBitmapUtility.getImage(bytes);
                    RoutineItem item = new RoutineItem(id, bitmap, name);
                    items.add(item);
                }
            }
        } finally {
            c.close();
            db.close();
        }
        return items;
    }

    public List<Stretch> loadStretchesForRoutine(int routineId) {
        List<Stretch> stretches = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT " + DBTableConstants.STRETCH_TABLE_NAME + ".* FROM "
                + DBTableConstants.STRETCH_TABLE_NAME
                + " INNER JOIN " + DBTableConstants.ROUTINE_STRETCH_TABLE
                + " ON " + DBTableConstants.STRETCH_TABLE_NAME + "." + DBTableConstants.STRETCH_ID
                + " = " + DBTableConstants.ROUTINE_STRETCH_TABLE + "." + DBTableConstants.STRETCH_ID
                + " WHERE " + DBTableConstants.ROUTINE_STRETCH_TABLE + "." + DBTableConstants.ROUTINE_ID
                + " = ?";
        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(routineId)});
        try {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow(DBTableConstants.STRETCH_ID));
                String name = c.getString(c.getColumnIndexOrThrow(DBTableConstants.STRETCH_NAME));
                int duration = c.getInt(c.getColumnIndexOrThrow(DBTableConstants.STRETCH_DURATION));
                String instruction = c.getString(c.getColumnIndexOrThrow(DBTableConstants.STRETCH_INSTRUCTION));
                byte[] bytes = c.getBlob(c.getColumnIndexOrThrow(DBTableConstants.STRETCH_IMAGE));
                Bitmap bitmap = bytes == null ? null : DbBitmapUtility.getImage(bytes);
                stretches.add(new Stretch(name, instruction, duration, bitmap, id));
            }
        } finally {
            c.close();
            db.close();
        }
        return stretches;
    }

    public void deleteRoutine(int routineId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete(DBTableConstants.ROUTINE_STRETCH_TABLE,
                    DBTableConstants.ROUTINE_ID + " = ?",
                    new String[]{String.valueOf(routineId)});
            // Stretch rows are not shared across routines in this schema historically;
            // leave orphan stretch rows to avoid accidental mass deletes of unrelated data.
            db.delete(DBTableConstants.ROUTINE_TABLE_NAME,
                    DBTableConstants.ROUTINE_ID + " = ?",
                    new String[]{String.valueOf(routineId)});
        } finally {
            db.close();
        }
    }
}
