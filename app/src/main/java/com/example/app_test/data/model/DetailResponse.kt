package com.example.app_test.data.model

import com.google.gson.annotations.SerializedName

data class DetailResponse(
    @SerializedName("document_id") val documentId: String,
    val title: String,
    val description: String?,
    @SerializedName("published_date") val publishedDate: String,
    @SerializedName("origin_url") val originUrl: String,
    val publisher: Publisher,
    @SerializedName("template_type") val templateType: String,
    val sections: List<Section>?
)

data class Section(
    @SerializedName("section_type") val sectionType: Int,
    val content: SectionContent?
)

data class SectionContent(
    val text: String?,
    val href: String?,
    val caption: String?,
    @SerializedName("main_color") val mainColor: String?,
    val duration: Int?,
    @SerializedName("original_width") val originalWidth: Int?,
    @SerializedName("original_height") val originalHeight: Int?,
    @SerializedName("preview_image") val previewImage: ImageInfo?,
    val markups: List<Markup>?
)

data class Markup(
    @SerializedName("markup_type") val markupType: Int,
    val start: Int,
    val end: Int,
    val href: String?
)
