package ru.kursu.carsharing.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.model.Review;
import ru.kursu.carsharing.util.FormatUtil;

/** Адаптер списка отзывов об автомобиле. */
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.Holder> {
    private final List<Review> items = new ArrayList<>();

    public void submit(List<Review> reviews) {
        items.clear();
        items.addAll(reviews);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Review r = items.get(position);
        h.author.setText(r.userName);
        h.date.setText(FormatUtil.date(r.createdAt));
        h.rating.setRating(r.rating);
        h.comment.setText(r.comment);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView author;
        final TextView date;
        final RatingBar rating;
        final TextView comment;

        Holder(@NonNull View itemView) {
            super(itemView);
            author = itemView.findViewById(R.id.tvReviewAuthor);
            date = itemView.findViewById(R.id.tvReviewDate);
            rating = itemView.findViewById(R.id.ratingReview);
            comment = itemView.findViewById(R.id.tvReviewComment);
        }
    }
}
