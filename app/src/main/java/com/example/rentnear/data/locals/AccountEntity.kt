package com.example.rentnear.data.locals

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts",
    indices = [
        Index(value = ["email"], unique = true)
])
data class AccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0 ,
    val name: String,
    @ColumnInfo(name = "email", collate = ColumnInfo.NOCASE)
    val email: String,
    val password: String
)
