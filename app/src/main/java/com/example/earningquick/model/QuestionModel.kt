package com.example.earningquick.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class QuestionModel(
    val question: String,
    val options: List<String>,
    val answer: String
) : Parcelable
