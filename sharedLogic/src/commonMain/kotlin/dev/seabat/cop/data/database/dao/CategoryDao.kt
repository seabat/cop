package dev.seabat.cop.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.seabat.cop.data.database.entity.CategoryEntity
import dev.seabat.cop.domain.model.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity): Int

    @Query("UPDATE sweets SET categoryId = ${Category.OTHER_ID} WHERE categoryId = :categoryId")
    suspend fun moveSweetsToOther(categoryId: Long)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** 種類を削除し、使っていたスイーツを「その他」に移す */
    @Transaction
    suspend fun delete(id: Long) {
        moveSweetsToOther(id)
        deleteById(id)
    }

    @Query("SELECT * FROM categories WHERE name = :name")
    suspend fun findByName(name: String): CategoryEntity?

    /** 登録順に流す。「その他」は最後にする */
    @Query("SELECT * FROM categories ORDER BY id = ${Category.OTHER_ID}, id")
    fun observeAll(): Flow<List<CategoryEntity>>
}
