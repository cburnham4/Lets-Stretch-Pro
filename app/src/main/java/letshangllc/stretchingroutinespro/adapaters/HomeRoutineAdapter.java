package letshangllc.stretchingroutinespro.adapaters;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import letshangllc.stretchingroutinespro.JavaObjects.RoutineItem;
import letshangllc.stretchingroutinespro.R;
import letshangllc.stretchingroutinespro.content.ContentImages;

public class HomeRoutineAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ROUTINE = 1;

    public interface Listener {
        void onRoutineClick(RoutineItem item);

        void onRoutineLongClick(RoutineItem item, View anchor);
    }

    private final List<Object> rows = new ArrayList<>();
    private final Listener listener;

    public HomeRoutineAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<RoutineItem> builtIn, List<RoutineItem> custom) {
        rows.clear();
        if (builtIn != null && !builtIn.isEmpty()) {
            rows.add(new Header(R.string.built_in_routines_header));
            rows.addAll(builtIn);
        }
        if (custom != null && !custom.isEmpty()) {
            rows.add(new Header(R.string.custom_routines_header));
            rows.addAll(custom);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof Header ? TYPE_HEADER : TYPE_ROUTINE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderVH(inflater.inflate(R.layout.item_section_header, parent, false));
        }
        return new RoutineVH(inflater.inflate(R.layout.item_routine_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).bind((Header) row);
            return;
        }
        RoutineItem item = (RoutineItem) row;
        RoutineVH vh = (RoutineVH) holder;
        vh.name.setText(item.name);
        vh.badge.setVisibility(item.custom ? View.VISIBLE : View.GONE);

        if (item.bitmap != null) {
            vh.image.setImageBitmap(item.bitmap);
        } else if (item.drawableRes != null) {
            vh.image.setImageResource(item.drawableRes);
        } else {
            vh.image.setImageResource(R.drawable.standing_yoga_stretch);
        }

        if (!item.custom && item.imageUrl != null && !item.imageUrl.isEmpty()) {
            ContentImages.load(vh.image.getContext(), vh.image, item.imageUrl, item.drawableRes);
        }

        vh.itemView.setOnClickListener(v -> listener.onRoutineClick(item));
        vh.itemView.setOnLongClickListener(v -> {
            if (item.custom) {
                listener.onRoutineLongClick(item, v);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    private static final class Header {
        final int titleRes;

        Header(int titleRes) {
            this.titleRes = titleRes;
        }
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        final TextView title;

        HeaderVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvSection);
        }

        void bind(Header header) {
            title.setText(header.titleRes);
        }
    }

    static class RoutineVH extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name;
        final TextView badge;

        RoutineVH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.imgRoutine);
            name = itemView.findViewById(R.id.tvRoutineName);
            badge = itemView.findViewById(R.id.tvCustomBadge);
        }
    }
}
