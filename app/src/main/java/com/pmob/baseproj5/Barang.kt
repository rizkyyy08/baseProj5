package com.pmob.baseproj5

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "barang_table")
data class Barang(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var username: String,
    var caption: String,
    var image: String,
    var profilePic: String
) : Parcelable
