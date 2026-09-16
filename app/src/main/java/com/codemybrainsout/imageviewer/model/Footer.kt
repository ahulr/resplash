package com.codemybrainsout.imageviewer.model

/**
 * Created by ahulr on 10-06-2017.
 */
data class Footer(var type: Type = Type.Photo) : BaseModel {

    enum class Type {
        Collection, Photo
    }
}