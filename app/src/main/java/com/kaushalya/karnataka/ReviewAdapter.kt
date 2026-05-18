package com.kaushalya.karnataka

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReviewAdapter(
    private var reviews: MutableList<Review>
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    inner class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName    : TextView  = itemView.findViewById(R.id.tvReviewerName)
        val tvComment : TextView  = itemView.findViewById(R.id.tvReviewComment)
        val tvTime    : TextView  = itemView.findViewById(R.id.tvReviewTime)
        val ratingBar : RatingBar = itemView.findViewById(R.id.ratingBarReview)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviews[position]
        holder.tvName.text    = review.reviewerName
        holder.tvComment.text = review.comment
        holder.tvTime.text    = review.timestamp
        holder.ratingBar.rating = review.rating
    }

    override fun getItemCount() = reviews.size

    fun addReview(review: Review) {
        reviews.add(0, review)
        notifyItemInserted(0)
    }
}