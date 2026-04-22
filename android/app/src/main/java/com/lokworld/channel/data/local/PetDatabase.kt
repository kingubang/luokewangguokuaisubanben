package com.lokworld.channel.data.local

import android.content.Context
import androidx.room.*
import com.lokworld.channel.data.model.Pet
import kotlinx.coroutines.flow.Flow

/**
 * 宠物 DAO
 */
@Dao
interface PetDao {
    @Query("SELECT * FROM pets ORDER BY id DESC")
    fun getAllPets(): Flow<List<Pet>>

    @Query("SELECT * FROM pets WHERE id = :petId")
    suspend fun getPetById(petId: Long): Pet?

    @Query("SELECT * FROM pets WHERE name LIKE '%' || :keyword || '%' ORDER BY id DESC")
    fun searchPets(keyword: String): Flow<List<Pet>>

    @Query("SELECT * FROM pets WHERE rarity = :rarity ORDER BY id DESC")
    fun getPetsByRarity(rarity: String): Flow<List<Pet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPets(pets: List<Pet>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: Pet)

    @Delete
    suspend fun deletePet(pet: Pet)

    @Query("DELETE FROM pets")
    suspend fun deleteAllPets()
}

/**
 * 用户 DAO
 */
@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Long): com.lokworld.channel.data.model.User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: com.lokworld.channel.data.model.User)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}

/**
 * 帖子 DAO
 */
@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<com.lokworld.channel.data.model.Post>>

    @Query("SELECT * FROM posts WHERE id = :postId")
    suspend fun getPostById(postId: Long): com.lokworld.channel.data.model.Post?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<com.lokworld.channel.data.model.Post>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: com.lokworld.channel.data.model.Post)

    @Delete
    suspend fun deletePost(post: com.lokworld.channel.data.model.Post)

    @Query("DELETE FROM posts")
    suspend fun deleteAllPosts()
}

/**
 * 消息 DAO
 */
@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY createdAt ASC")
    fun getAllMessages(): Flow<List<com.lokworld.channel.data.model.ChatMessage>>

    @Query("SELECT * FROM messages WHERE type = 'world' ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentWorldMessages(limit: Int = 50): Flow<List<com.lokworld.channel.data.model.ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<com.lokworld.channel.data.model.ChatMessage>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: com.lokworld.channel.data.model.ChatMessage)

    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()
}

/**
 * Room 数据库
 */
@Database(
    entities = [
        Pet::class,
        com.lokworld.channel.data.model.User::class,
        com.lokworld.channel.data.model.Post::class,
        com.lokworld.channel.data.model.Comment::class,
        com.lokworld.channel.data.model.ChatMessage::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PetDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile
        private var INSTANCE: PetDatabase? = null

        fun getInstance(context: Context): PetDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PetDatabase::class.java,
                    "lok_world_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
