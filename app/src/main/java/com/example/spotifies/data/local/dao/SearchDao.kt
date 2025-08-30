package com.example.spotifies.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.spotifies.data.local.entity.searchData.SearchEntity

@Dao
interface SearchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSearchText(searchEntity: SearchEntity)

    @Query("select * from search_data")
    fun getAllSearchText() : List<SearchEntity>

    @Query("DELETE FROM search_data WHERE id = :id")
    fun deleteById(id: Int)

    @Query("SELECT * FROM search_data")
    fun getAllSearchTextLiveData(): LiveData<List<SearchEntity>>

    @Update
    fun UpdateByPk(searchEntity: SearchEntity)


}