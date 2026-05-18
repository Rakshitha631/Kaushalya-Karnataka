package com.kaushalya.karnataka

import android.content.Context
import android.widget.Toast

object RatingManager {
    fun showRatingDialog(
        context: Context,
        workerId: String,
        onRatingSubmitted: () -> Unit
    ) {
        Toast.makeText(context, "Rating coming soon!", Toast.LENGTH_SHORT).show()
    }
}