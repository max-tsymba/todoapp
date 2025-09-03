package com.example.bytestory.todo;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class ItemAdapter extends BaseAdapter implements Filterable {

    private final Context context;
    // Текущий (возможо отфильтрованный) список
    private ArrayList<DataModel> arrayList;
    // Полный исходный список для фильтра
    private ArrayList<DataModel> originalList;

    public ItemAdapter(Context context, ArrayList<DataModel> arrayList) {
        super();
        this.context = context;
        // копии, чтобы фильтр не портил исходные данные
        this.arrayList = new ArrayList<>(arrayList);
        this.originalList = new ArrayList<>(arrayList);
    }

    @Override
    public int getCount() {
        return this.arrayList.size();
    }

    @Override
    public Object getItem(int position) {
        return arrayList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, final ViewGroup parent) {
        // корректный reuse convertView
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.row_item, parent, false);
        }

        TextView titleTextView = convertView.findViewById(R.id.title);
        TextView dateTextView  = convertView.findViewById(R.id.dateTitle);
        TextView timeTextView  = convertView.findViewById(R.id.timeTitle);
        final ImageView delImageView  = convertView.findViewById(R.id.delete);
        final ImageView editImageView = convertView.findViewById(R.id.ivEdit);

        final DataModel dataModel = arrayList.get(position);

        titleTextView.setText(dataModel.getTitle());
        dateTextView.setText(dataModel.getDate());
        timeTextView.setText(dataModel.getTime());

        // Удаление
        View finalConvertView = convertView;
        delImageView.setOnClickListener(v -> {
            Animation animSlideRight = AnimationUtils.loadAnimation(context, R.anim.slide_out_right);
            animSlideRight.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationRepeat(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    deleteItem(position);
                }
            });
            finalConvertView.startAnimation(animSlideRight);
        });

        // Редактирование
        if (editImageView != null) {
            editImageView.setOnClickListener(v -> showEditDialog(dataModel, position));
        }

        return convertView;
    }

    // === ФИЛЬТР ===
    @Override
    public Filter getFilter() {
        return new Filter() {
            @SuppressWarnings("unchecked")
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();

                if (constraint == null || constraint.length() == 0) {
                    // пустой запрос — вернуть весь список
                    results.values = new ArrayList<>(originalList);
                    results.count = originalList.size();
                } else {
                    String query = constraint.toString().toLowerCase(Locale.getDefault());
                    ArrayList<DataModel> filtered = new ArrayList<>();
                    for (DataModel item : originalList) {
                        if (item.getTitle() != null &&
                                item.getTitle().toLowerCase(Locale.getDefault()).contains(query)) {
                            filtered.add(item);
                        }
                    }
                    results.values = filtered;
                    results.count = filtered.size();
                }
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                arrayList = (ArrayList<DataModel>) results.values;
                notifyDataSetChanged();
            }
        };
    }

    /**
     * Обновить данные адаптера извне (после загрузки из БД, добавления/удаления и т.п.)
     */
    public void refreshData(ArrayList<DataModel> newList) {
        this.originalList = new ArrayList<>(newList);
        this.arrayList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    // === УДАЛЕНИЕ ===
    public void deleteItem(int position) {
        DataModel toDelete = arrayList.get(position);
        deleteItemFromDb(toDelete.getTitle(), toDelete.getDate(), toDelete.getTime());

        // Удаляем из текущего и из оригинального списка
        arrayList.remove(position);
        // найти и убрать тот же элемент из originalList по id (если есть) или по полям
        int idx = indexOfByIdOrFields(originalList, toDelete);
        if (idx >= 0) originalList.remove(idx);

        notifyDataSetChanged();
    }

    private int indexOfByIdOrFields(ArrayList<DataModel> list, DataModel needle) {
        // приоритет — по id
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == needle.getId()) return i;
        }
        // fallback — по title+date+time
        for (int i = 0; i < list.size(); i++) {
            DataModel m = list.get(i);
            if (safeEq(m.getTitle(), needle.getTitle())
                    && safeEq(m.getDate(), needle.getDate())
                    && safeEq(m.getTime(), needle.getTime())) {
                return i;
            }
        }
        return -1;
    }

    private boolean safeEq(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    // === DB delete ===
    public void deleteItemFromDb(String name, String date, String time) {
        DatabaseHelper databaseHelper = new DatabaseHelper(context);
        try {
            databaseHelper.deleteData(name, date, time);
            toastMsg("Deleted Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            toastMsg("Something went wrong");
        }
    }

    // === Toast ===
    public void toastMsg(String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    // === Диалог редактирования ===
    private void showEditDialog(DataModel task, int positionInFiltered) {
        // ВАЖНО: используем контекст вёрстки (Activity), а не application
        View dialogView = LayoutInflater.from(context).inflate(R.layout.custom_dialog, null);

        DatabaseHelper databaseHelper = new DatabaseHelper(context);

        // Обрати внимание: у тебя в custom_dialog EditText с id edit_title
        EditText etTitle = dialogView.findViewById(R.id.edit_title);
        TextView tvDate  = dialogView.findViewById(R.id.date);
        TextView tvTime  = dialogView.findViewById(R.id.time);

        if (etTitle == null || tvDate == null || tvTime == null) {
            toastMsg("Check ids in custom_dialog.xml (edit_title, date, time)");
            return;
        }

        etTitle.setText(task.getTitle());
        tvDate.setText(task.getDate());
        tvTime.setText(task.getTime());

        new AlertDialog.Builder(dialogView.getContext())
                .setTitle("Edit task")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newTitle = etTitle.getText().toString().trim();
                    String newDate  = tvDate.getText().toString().trim();
                    String newTime  = tvTime.getText().toString().trim();

                    if (newTitle.isEmpty()) {
                        toastMsg("Enter title");
                        return;
                    }

                    boolean ok = databaseHelper.updateTask(task.getId(), newTitle, newDate, newTime);
                    if (ok) {
                        // Обновляем элемент в обоих списках
                        task.setTitle(newTitle);
                        task.setDate(newDate);
                        task.setTime(newTime);

                        // обновить запись в originalList
                        int idx = indexOfByIdOrFields(originalList, task);
                        if (idx >= 0) {
                            originalList.set(idx, task);
                        }
                        // и в текущем (фильтрованном) списке тоже на всякий
                        arrayList.set(positionInFiltered, task);

                        notifyDataSetChanged();
                        toastMsg("Saved");
                    } else {
                        toastMsg("Save failed");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
