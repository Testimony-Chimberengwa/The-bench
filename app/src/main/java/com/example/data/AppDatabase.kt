package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import java.util.UUID

// ==========================================
// ENTITIES
// ==========================================

@Entity(tableName = "testimonials")
data class Testimonial(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val handle: String,
  val content: String,
  val category: String,
  val approved: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val reactionsCount: Int = 0
)

@Entity(tableName = "advice_posts")
data class AdvicePost(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val title: String,
  val body: String,
  val tag: String,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "volunteer_applications")
data class VolunteerApplication(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val role: String,
  val campus: String,
  val contact: String,
  val bio: String,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "volunteers")
data class Volunteer(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val displayName: String,
  val role: String, // peer | pastor | clinical
  val campus: String,
  val isAvailable: Boolean = true,
  val availabilityStatus: String = "available", // available | busy | offline
  val contactPhone: String,
  val contactWhatsapp: String,
  val contactEmail: String
)

// ==========================================
// DAOS
// ==========================================

@Dao
interface TestimonialDao {
  @Query("SELECT * FROM testimonials WHERE approved = 1 ORDER BY createdAt DESC")
  fun getApprovedTestimonials(): Flow<List<Testimonial>>

  @Query("SELECT * FROM testimonials WHERE approved = 0 ORDER BY createdAt DESC")
  fun getPendingTestimonials(): Flow<List<Testimonial>>

  @Query("SELECT * FROM testimonials ORDER BY createdAt DESC")
  fun getAllTestimonials(): Flow<List<Testimonial>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTestimonial(testimonial: Testimonial)

  @Query("UPDATE testimonials SET approved = 1 WHERE id = :id")
  suspend fun approveTestimonial(id: String)

  @Query("DELETE FROM testimonials WHERE id = :id")
  suspend fun deleteTestimonial(id: String)

  @Query("UPDATE testimonials SET reactionsCount = reactionsCount + 1 WHERE id = :id")
  suspend fun incrementReaction(id: String)
}

@Dao
interface AdvicePostDao {
  @Query("SELECT * FROM advice_posts ORDER BY createdAt DESC")
  fun getAllAdvicePosts(): Flow<List<AdvicePost>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAdvicePost(post: AdvicePost)

  @Query("DELETE FROM advice_posts WHERE id = :id")
  suspend fun deleteAdvicePost(id: String)
}

@Dao
interface VolunteerDao {
  @Query("SELECT * FROM volunteers WHERE isAvailable = 1 ORDER BY displayName ASC")
  fun getAvailableVolunteers(): Flow<List<Volunteer>>

  @Query("SELECT * FROM volunteers ORDER BY displayName ASC")
  fun getAllVolunteers(): Flow<List<Volunteer>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVolunteer(volunteer: Volunteer)

  @Query("UPDATE volunteers SET isAvailable = :isAvailable, availabilityStatus = :status WHERE id = :id")
  suspend fun updateAvailability(id: String, isAvailable: Boolean, status: String)

  @Query("DELETE FROM volunteers WHERE id = :id")
  suspend fun deleteVolunteer(id: String)
}

@Dao
interface VolunteerApplicationDao {
  @Query("SELECT * FROM volunteer_applications ORDER BY createdAt DESC")
  fun getAllApplications(): Flow<List<VolunteerApplication>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertApplication(application: VolunteerApplication)

  @Query("DELETE FROM volunteer_applications WHERE id = :id")
  suspend fun deleteApplication(id: String)

  @Query("SELECT * FROM volunteer_applications WHERE id = :id LIMIT 1")
  suspend fun getApplicationById(id: String): VolunteerApplication?
}

// ==========================================
// ENTITIES
// ==========================================

@Entity(tableName = "chat_sessions")
data class ChatSession(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val session_token: String,
  val volunteer_id: String,
  val created_at: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val session_id: String,
  val sender: String, // student | volunteer
  val content: String,
  val created_at: Long = System.currentTimeMillis()
)

@Dao
interface ChatDao {
  @Query("SELECT * FROM chat_sessions ORDER BY created_at DESC")
  fun getAllSessions(): Flow<List<ChatSession>>

  @Query("SELECT * FROM chat_sessions WHERE id = :id LIMIT 1")
  suspend fun getSessionById(id: String): ChatSession?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSession(session: ChatSession)

  @Query("SELECT * FROM chat_messages WHERE session_id = :id ORDER BY created_at ASC")
  fun getMessagesForSession(id: String): Flow<List<ChatMessage>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMessage(message: ChatMessage)
}

// ==========================================
// DATABASE DEF
// ==========================================

@Database(
  entities = [
    Testimonial::class, 
    AdvicePost::class, 
    Volunteer::class, 
    VolunteerApplication::class,
    ChatSession::class,
    ChatMessage::class
  ],
  version = 2,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun testimonialDao(): TestimonialDao
  abstract fun advicePostDao(): AdvicePostDao
  abstract fun volunteerDao(): VolunteerDao
  abstract fun volunteerApplicationDao(): VolunteerApplicationDao
  abstract fun chatDao(): ChatDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "the_bench_database"
        )
        .fallbackToDestructiveMigration()
        .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
