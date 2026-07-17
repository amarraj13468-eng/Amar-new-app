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
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

@Entity(tableName = "teachers")
data class TeacherEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val subjects: String, // Comma separated, e.g., "Maths (SSC/Railway), Reasoning"
  val qualification: String,
  val experience: Int,
  val fee: Int,
  val area: String,
  val distance: Double,
  val rating: Double,
  val verified: Boolean,
  val bio: String,
  val premium: Boolean,
  val category: String = "Competitive Exams"
)

@Entity(tableName = "bookings")
data class BookingEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val teacherId: Int,
  val teacherName: String,
  val teacherSubjects: String,
  val studentPhone: String,
  val bookingDate: String,
  val timestamp: Long = System.currentTimeMillis(),
  val status: String // "Pending", "Approved", "Rejected"
)

@Entity(tableName = "chats")
data class ChatMessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val teacherId: Int,
  val senderRole: String, // "student" or "teacher"
  val messageText: String,
  val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface TutorDao {
  @Query("SELECT * FROM teachers ORDER BY premium DESC, distance ASC")
  fun getAllTeachers(): Flow<List<TeacherEntity>>

  @Query("SELECT * FROM teachers WHERE id = :id")
  fun getTeacherById(id: Int): Flow<TeacherEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTeacher(teacher: TeacherEntity): Long

  @Update
  suspend fun updateTeacher(teacher: TeacherEntity)

  @Query("SELECT * FROM bookings ORDER BY timestamp DESC")
  fun getAllBookings(): Flow<List<BookingEntity>>

  @Query("SELECT * FROM bookings WHERE studentPhone = :phone ORDER BY timestamp DESC")
  fun getBookingsForStudent(phone: String): Flow<List<BookingEntity>>

  @Query("SELECT * FROM bookings WHERE teacherId = :teacherId ORDER BY timestamp DESC")
  fun getBookingsForTeacher(teacherId: Int): Flow<List<BookingEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBooking(booking: BookingEntity): Long

  @Update
  suspend fun updateBooking(booking: BookingEntity)

  @Query("SELECT * FROM chats WHERE teacherId = :teacherId ORDER BY timestamp ASC")
  fun getChatsForTeacher(teacherId: Int): Flow<List<ChatMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertChatMessage(message: ChatMessageEntity): Long
}

@Database(entities = [TeacherEntity::class, BookingEntity::class, ChatMessageEntity::class], version = 1, exportSchema = false)
abstract class TutorDatabase : RoomDatabase() {
  abstract fun tutorDao(): TutorDao

  companion object {
    @Volatile
    private var INSTANCE: TutorDatabase? = null

    fun getDatabase(context: Context): TutorDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          TutorDatabase::class.java,
          "tutor_database"
        ).fallbackToDestructiveMigration().build()
        INSTANCE = instance
        instance
      }
    }
  }
}

class TutorRepository(private val tutorDao: TutorDao) {
  val allTeachers: Flow<List<TeacherEntity>> = tutorDao.getAllTeachers()

  fun getTeacherById(id: Int): Flow<TeacherEntity?> = tutorDao.getTeacherById(id)

  fun getBookingsForStudent(phone: String): Flow<List<BookingEntity>> = tutorDao.getBookingsForStudent(phone)

  fun getBookingsForTeacher(teacherId: Int): Flow<List<BookingEntity>> = tutorDao.getBookingsForTeacher(teacherId)

  fun getChatsForTeacher(teacherId: Int): Flow<List<ChatMessageEntity>> = tutorDao.getChatsForTeacher(teacherId)

  suspend fun insertTeacher(teacher: TeacherEntity): Long = tutorDao.insertTeacher(teacher)

  suspend fun updateTeacher(teacher: TeacherEntity) = tutorDao.updateTeacher(teacher)

  suspend fun insertBooking(booking: BookingEntity): Long = tutorDao.insertBooking(booking)

  suspend fun updateBooking(booking: BookingEntity) = tutorDao.updateBooking(booking)

  suspend fun insertChatMessage(message: ChatMessageEntity): Long = tutorDao.insertChatMessage(message)

  suspend fun prepopulateIfEmpty() {
    val teachers = tutorDao.getAllTeachers().first()
    if (teachers.isEmpty()) {
      val initialTeachers = listOf(
        TeacherEntity(
          name = "Rakesh Sir",
          subjects = "Mathematics (SSC, Railway, Banking)",
          qualification = "M.Sc Maths, B.Ed",
          experience = 6,
          fee = 800,
          area = "Bilaspur",
          distance = 1.2,
          rating = 4.8,
          verified = true,
          bio = "6 saal se SSC/Railway aspirants ko Maths padha raha hoon. Custom shortcuts aur formulas ka specialist.",
          premium = true,
          category = "Competitive Exams"
        ),
        TeacherEntity(
          name = "Sunita Ma'am",
          subjects = "All Subjects (Class 1 to 5)",
          qualification = "M.A. Psychology, D.El.Ed",
          experience = 4,
          fee = 450,
          area = "Bilaspur",
          distance = 2.4,
          rating = 4.6,
          verified = true,
          bio = "Primary school basics specialist. Bacho ko khel-khel me numericals aur reading sikhana meri strength hai.",
          premium = false,
          category = "Class 1-5"
        ),
        TeacherEntity(
          name = "Deepak Sir",
          subjects = "Engineering Drawing, Applied Maths",
          qualification = "B.Tech Mechanical, NIT Raipur",
          experience = 5,
          fee = 1200,
          area = "Raipur",
          distance = 4.8,
          rating = 4.9,
          verified = true,
          bio = "Engineering aur Diploma students ke liye specialized coaching. Semesters aur placements prep me help.",
          premium = true,
          category = "Technical & Engineering"
        ),
        TeacherEntity(
          name = "Anita Ma'am",
          subjects = "Science & English (Class 6 to 10)",
          qualification = "M.A. English, B.Ed",
          experience = 3,
          fee = 550,
          area = "Durg",
          distance = 8.5,
          rating = 4.5,
          verified = false,
          bio = "Middle aur High School Board exams special preparation. Visual patterns aur simple methods se learning.",
          premium = false,
          category = "Class 6-10"
        ),
        TeacherEntity(
          name = "Vivek Sir",
          subjects = "GK, History, UPSC GS Paper 1 & 2",
          qualification = "M.A. History, UPSC Mains Qualified",
          experience = 7,
          fee = 950,
          area = "Bilaspur",
          distance = 3.1,
          rating = 4.7,
          verified = true,
          bio = "UPSC aur state PSC aspirants ke liye general studies mentor. Live dynamic news updates and daily quiz.",
          premium = false,
          category = "Competitive Exams"
        ),
        TeacherEntity(
          name = "Dr. Aarav Mehta",
          subjects = "NEET Biology, B.Sc Nursing, GNM Prep",
          qualification = "M.B.B.S, Nursing Entrance Mentor",
          experience = 8,
          fee = 1500,
          area = "Raipur",
          distance = 1.9,
          rating = 4.9,
          verified = true,
          bio = "Top medical exams and nursing coach. Practical diagrams, flashcards, and direct mock-test series.",
          premium = true,
          category = "Medical & Nursing"
        ),
        TeacherEntity(
          name = "Rajesh Kumar",
          subjects = "Physics & Chemistry (Class 11-12, IIT-JEE)",
          qualification = "M.Tech Chemical, IIT Bombay",
          experience = 9,
          fee = 1800,
          area = "Korba",
          distance = 2.1,
          rating = 4.9,
          verified = true,
          bio = "IIT-JEE / NEET mains specialized physics and chemistry conceptual training. Zero-to-hero level batch.",
          premium = true,
          category = "Class 11-12"
        ),
        TeacherEntity(
          name = "Meera Bai",
          subjects = "Anatomy, Physiology & Nursing Basics",
          qualification = "M.Sc Nursing, AIIMS New Delhi",
          experience = 5,
          fee = 1000,
          area = "Champa",
          distance = 5.4,
          rating = 4.8,
          verified = true,
          bio = "Professional nursing curriculum tutor for ANM, GNM, and B.Sc Nursing college exams support.",
          premium = false,
          category = "Medical & Nursing"
        ),
        // West Bengal
        TeacherEntity(
          name = "Sourav Das",
          subjects = "Physics & Mathematics (Class 11-12, IIT-JEE)",
          qualification = "M.Sc Physics, Jadavpur University",
          experience = 7,
          fee = 1400,
          area = "Kolkata",
          distance = 1.5,
          rating = 4.9,
          verified = true,
          bio = "Concept-focused Physics classes in Kolkata. Conceptual clarity aur problem solving techniques pe main focus.",
          premium = true,
          category = "Class 11-12"
        ),
        TeacherEntity(
          name = "Priyanka Sen",
          subjects = "All Subjects (Class 1 to 5)",
          qualification = "B.Ed, Siliguri College",
          experience = 4,
          fee = 500,
          area = "Siliguri",
          distance = 2.8,
          rating = 4.7,
          verified = true,
          bio = "Gentle and personalized teaching approach for young learners. Primary syllabus, reading, and basic maths.",
          premium = false,
          category = "Class 1-5"
        ),
        // Bihar
        TeacherEntity(
          name = "Amit Verma",
          subjects = "Mathematics (SSC, CGL, Railway)",
          qualification = "B.Sc Maths, Patna University",
          experience = 8,
          fee = 750,
          area = "Patna",
          distance = 1.1,
          rating = 4.8,
          verified = true,
          bio = "Super short tricks and rapid calculation formulas for all competitive exam aspirants in Patna.",
          premium = true,
          category = "Competitive Exams"
        ),
        TeacherEntity(
          name = "Sanjay Mishra",
          subjects = "Science & Biology (Class 6 to 10)",
          qualification = "M.Sc Botany, Magadh University",
          experience = 5,
          fee = 600,
          area = "Gaya",
          distance = 3.2,
          rating = 4.6,
          verified = false,
          bio = "Making biology and chemistry easy with interactive diagrams and simple daily-life examples.",
          premium = false,
          category = "Class 6-10"
        ),
        // Jharkhand
        TeacherEntity(
          name = "Shweta Mahto",
          subjects = "General Knowledge & Static GK (JPSC, UPSC)",
          qualification = "M.A. History, Ranchi University",
          experience = 6,
          fee = 900,
          area = "Ranchi",
          distance = 1.8,
          rating = 4.9,
          verified = true,
          bio = "Jharkhand GK and Civil Services GS prep specialist. Focus on deep-dive mapping and regular objective tests.",
          premium = true,
          category = "Competitive Exams"
        ),
        TeacherEntity(
          name = "Rajesh Mahto",
          subjects = "Engineering Maths, Applied Drawing",
          qualification = "B.Tech Mechanical, BIT Mesra",
          experience = 5,
          fee = 1100,
          area = "Jamshedpur",
          distance = 2.5,
          rating = 4.7,
          verified = true,
          bio = "Simplifying core engineering drawing, mechanics, and advanced technical subjects for Jamshedpur pupils.",
          premium = false,
          category = "Technical & Engineering"
        ),
        // Metro Cities
        TeacherEntity(
          name = "Rohit Sharma",
          subjects = "Quantitative Aptitude (CAT, Bank PO)",
          qualification = "MBA, FMS Delhi",
          experience = 9,
          fee = 2000,
          area = "Delhi NCR",
          distance = 0.9,
          rating = 4.9,
          verified = true,
          bio = "Elite-level coaching for CAT and management entrance exams. Special fast-track problem solving.",
          premium = true,
          category = "Competitive Exams"
        ),
        TeacherEntity(
          name = "Vikram Malhotra",
          subjects = "Social Science & English (Class 6 to 10)",
          qualification = "M.A. English, St. Xavier's Mumbai",
          experience = 6,
          fee = 1000,
          area = "Mumbai",
          distance = 2.3,
          rating = 4.8,
          verified = true,
          bio = "Board exam scoring strategies, grammar foundation, and literature analysis. Interactive video learning.",
          premium = true,
          category = "Class 6-10"
        )
      )
      for (teacher in initialTeachers) {
        tutorDao.insertTeacher(teacher)
      }
    }
  }
}
