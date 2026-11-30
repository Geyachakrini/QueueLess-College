package com.queueless.college.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.queueless.college.data.local.entity.AdminServiceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminServiceDao {
    @Query("SELECT * FROM admin_services ORDER BY serviceName ASC")
    fun observeAllServices(): Flow<List<AdminServiceEntity>>

    @Query("SELECT * FROM admin_services WHERE serviceId = :serviceId LIMIT 1")
    suspend fun getServiceById(serviceId: String): AdminServiceEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(services: List<AdminServiceEntity>)

    @Query("UPDATE admin_services SET isCounterOpen = :isOpen WHERE serviceId = :serviceId")
    suspend fun setCounterOpen(serviceId: String, isOpen: Boolean)

    @Query("SELECT COUNT(*) FROM admin_services")
    suspend fun countServices(): Int
}
