package com.example.prathamchikitse.data

import androidx.room.*
import com.example.prathamchikitse.model.HospitalModel
import kotlinx.coroutines.flow.Flow

@Dao
interface HospitalDao {
    @Query("SELECT * FROM hospitals")
    fun getAllHospitals(): Flow<List<HospitalModel>>

    @Query("SELECT * FROM hospitals WHERE district = :district")
    fun getHospitalsByDistrict(district: String): Flow<List<HospitalModel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHospitals(hospitals: List<HospitalModel>)

    @Query("SELECT COUNT(*) FROM hospitals")
    suspend fun getCount(): Int
}
