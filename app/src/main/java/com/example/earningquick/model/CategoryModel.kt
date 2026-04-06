package com.example.earningquick.model

import androidx.annotation.Keep
import com.google.firebase.database.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class CategoryModel(
    val id: String = "",
    val image: String = "",
    val categoryName: String = "",
    val time: Long = 0L,
    val questions: List<QuestionModel> = emptyList()
)
