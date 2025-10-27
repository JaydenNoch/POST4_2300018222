package com.zaidan222.post4

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WargaDao {
    @Insert
    suspend fun insert(warga: Warga)

    @Query("SELECT * FROM warga")
    suspend fun getAllWarga(): List<Warga>

    @Query("DELETE FROM warga")
    suspend fun deleteAll()
}
