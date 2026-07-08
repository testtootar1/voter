package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Voters
    @Query("SELECT * FROM voters ORDER BY id DESC")
    fun getAllVoters(): Flow<List<Voter>>

    @Query("SELECT * FROM voters WHERE id = :id LIMIT 1")
    fun getVoterById(id: Int): Flow<Voter?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoter(voter: Voter): Long

    @Update
    suspend fun updateVoter(voter: Voter)

    @Delete
    suspend fun deleteVoter(voter: Voter)

    // Issues
    @Query("SELECT * FROM issues ORDER BY id DESC")
    fun getAllIssues(): Flow<List<Issue>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: Issue): Long

    @Update
    suspend fun updateIssue(issue: Issue)

    @Delete
    suspend fun deleteIssue(issue: Issue)

    // Comms Logs
    @Query("SELECT * FROM comms_logs WHERE voterId = :voterId ORDER BY id DESC")
    fun getCommsLogsForVoter(voterId: Int): Flow<List<CommsLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommsLog(log: CommsLog): Long

    // Campaigns
    @Query("SELECT * FROM campaigns ORDER BY id DESC")
    fun getAllCampaigns(): Flow<List<Campaign>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: Campaign): Long

    // App Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<AppSetting?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: AppSetting)
}
