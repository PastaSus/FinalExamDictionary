package com.example.finalexamdictionary.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.paging.PagingDataAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalexamdictionary.R;
import com.example.finalexamdictionary.data.entity.TermEntity;

import java.util.HashSet;
import java.util.Set;

/**
 * RecyclerView Adapter for displaying dictionary terms.
 * Uses PagingDataAdapter with DiffUtil for efficient list updates and lazy loading.
 */
public class TermAdapter extends PagingDataAdapter<TermEntity, TermAdapter.TermViewHolder> {

    private OnItemClickListener listener;
    private final Set<Integer> expandedPositions = new HashSet<>();

    public TermAdapter() {
        super(new TermDiffCallback());
    }

    @NonNull
    @Override
    public TermViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_term, parent, false);
        return new TermViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TermViewHolder holder, int position) {
        TermEntity currentTerm = getItem(position);
        if (currentTerm != null) {
            boolean isExpanded = expandedPositions.contains(position);
            holder.bind(currentTerm, isExpanded, () -> {
                if (expandedPositions.contains(position)) {
                    expandedPositions.remove(position);
                } else {
                    expandedPositions.add(position);
                }
                notifyItemChanged(position);
            });
        }
    }

    /**
     * Set click listener for items.
     * @param listener The click listener
     */
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    /**
     * Interface for item click callbacks.
     */
    public interface OnItemClickListener {
        void onItemClick(TermEntity term);
    }

    /**
     * ViewHolder for term items.
     */
    class TermViewHolder extends RecyclerView.ViewHolder {
        private final TextView textTerm;
        private final TextView textCategory;
        private final TextView textDefinition;
        private final ImageButton btnCopy;
        private final TextView btnExpand;

        TermViewHolder(@NonNull View itemView) {
            super(itemView);
            textTerm = itemView.findViewById(R.id.text_term);
            textCategory = itemView.findViewById(R.id.text_category);
            textDefinition = itemView.findViewById(R.id.text_definition);
            btnCopy = itemView.findViewById(R.id.btn_copy);
            btnExpand = itemView.findViewById(R.id.btn_expand);

            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    TermEntity term = getItem(position);
                    if (term != null) {
                        listener.onItemClick(term);
                    }
                }
            });
        }

        void bind(TermEntity term, boolean isExpanded, Runnable onToggle) {
            textTerm.setText(term.getTerm());
            textCategory.setText(term.getCategory());
            textDefinition.setText(term.getDefinition());

            // Handle expand/collapse
            if (isExpanded) {
                textDefinition.setMaxLines(Integer.MAX_VALUE);
                textDefinition.setEllipsize(null);
                btnExpand.setText(R.string.show_less);
            } else {
                textDefinition.setMaxLines(3);
                textDefinition.setEllipsize(android.text.TextUtils.TruncateAt.END);
                btnExpand.setText(R.string.read_more);
            }

            // Toggle on click
            btnExpand.setOnClickListener(v -> onToggle.run());

            // Copy button click
            btnCopy.setOnClickListener(v -> {
                android.content.ClipboardManager clipboard = 
                    (android.content.ClipboardManager) itemView.getContext()
                        .getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText(
                    "Definition", term.getTerm() + ": " + term.getDefinition());
                if (clipboard != null) {
                    clipboard.setPrimaryClip(clip);
                    android.widget.Toast.makeText(itemView.getContext(), 
                        R.string.copied_to_clipboard, android.widget.Toast.LENGTH_SHORT).show();
                }
            });

            // Hide expand button if definition is short (3 lines or less)
            textDefinition.post(() -> {
                int lineCount = textDefinition.getLineCount();
                if (lineCount <= 3 && !isExpanded) {
                    btnExpand.setVisibility(View.GONE);
                } else {
                    btnExpand.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    /**
     * DiffUtil callback for efficient list updates.
     */
    static class TermDiffCallback extends DiffUtil.ItemCallback<TermEntity> {
        @Override
        public boolean areItemsTheSame(@NonNull TermEntity oldItem, @NonNull TermEntity newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull TermEntity oldItem, @NonNull TermEntity newItem) {
            return oldItem.getTerm().equals(newItem.getTerm()) &&
                    oldItem.getDefinition().equals(newItem.getDefinition()) &&
                    oldItem.getCategory().equals(newItem.getCategory());
        }
    }
}
