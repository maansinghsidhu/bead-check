package com.northfield.beadcheck.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BeadCheckDao {
    @Query("SELECT * FROM welder_machines ORDER BY isActive DESC, updatedAtMs DESC")
    fun observeMachines(): Flow<List<WelderMachineEntity>>

    @Query("SELECT * FROM welder_machines ORDER BY isActive DESC, updatedAtMs DESC")
    suspend fun getMachinesOnce(): List<WelderMachineEntity>

    @Upsert
    suspend fun upsertMachine(machine: WelderMachineEntity)

    @Query("UPDATE welder_machines SET isActive = (id = :activeId)")
    suspend fun setActiveMachine(activeId: String)

    @Query("DELETE FROM welder_machines WHERE id = :id")
    suspend fun deleteMachine(id: String)

    @Query("SELECT * FROM weld_recipes ORDER BY createdAtMs DESC")
    fun observeRecipes(): Flow<List<WeldRecipeEntity>>

    @Query("SELECT * FROM weld_recipes ORDER BY createdAtMs DESC")
    suspend fun getRecipesOnce(): List<WeldRecipeEntity>

    @Upsert
    suspend fun upsertRecipe(recipe: WeldRecipeEntity)

    @Upsert
    suspend fun upsertRecipes(recipes: List<WeldRecipeEntity>)

    @Query("DELETE FROM weld_recipes WHERE id = :id")
    suspend fun deleteRecipe(id: String)

    @Query("SELECT * FROM bead_audits ORDER BY createdAtMs DESC")
    fun observeAudits(): Flow<List<BeadAuditEntity>>

    @Query("SELECT * FROM bead_audits ORDER BY createdAtMs DESC")
    suspend fun getAuditsOnce(): List<BeadAuditEntity>

    @Upsert
    suspend fun upsertAudit(audit: BeadAuditEntity)

    @Query("UPDATE bead_audits SET passed = :passed WHERE id = :id")
    suspend fun setAuditPassed(id: String, passed: Boolean)
}
