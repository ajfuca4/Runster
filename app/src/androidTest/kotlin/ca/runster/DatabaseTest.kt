package ca.runster

import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.runster.data.DataSeeder
import ca.runster.data.dao.*
import ca.runster.domain.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Before
import kotlinx.datetime.*


//database integration tests using test database instance 
@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private val runnerDao = RunnerDao()
    private val activityDao = ActivityDao()
    private val goalDao = GoalDao()
    private val friendsDao = FriendsDao()
    private val avatarDao = AvatarDao()
    private val streakDao = StreakDao()

    @Before
    fun setUp() {
        //ensure database is seeded before tests
        runBlocking {
            DataSeeder.seedDatabase()
        }
    }

    @Test
    fun testRunnerDaoGet() = runBlocking {
        //test getting a runner 
        val result = runnerDao.get("user1")
        assertTrue(result.isSuccess)
        val runner = result.getOrNull()
        assertNotNull(runner)
        assertNotNull(runner?.displayName)
        assertTrue(runner?.weeklyGoalKm ?: 0.0 > 0)
    }

    @Test
    fun testRunnerDaoGetAll() = runBlocking {
        //test getting all dunners 
        val result = runnerDao.getAll()
        assertTrue(result.isSuccess)
        val runners = result.getOrNull()
        assertNotNull(runners)
    }

    @Test
    fun testRunnerDaoUpsert() = runBlocking {
        //test updating an existing runner
        val existing = runnerDao.get("user1").getOrNull()
        assertNotNull(existing)

        val updated = existing!!.copy(weeklyGoalKm = 25.0)
        val upsertResult = runnerDao.upsert(updated)
        assertTrue(upsertResult.isSuccess)
        
        //verify the update
        val retrieved = runnerDao.get("user1").getOrNull()
        assertNotNull(retrieved)
        assertTrue(retrieved?.weeklyGoalKm == 25.0)
    }

    @Test
    fun testActivityDaoGetAllByUser() = runBlocking {
        //test getting activities for a seeded user
        val result = activityDao.getAllByUser("user1")
        assertTrue(result.isSuccess)
        val activities = result.getOrNull()
        assertNotNull(activities)
        assertTrue(activities!!.isNotEmpty()) 
    }

    @Test
    fun testActivityDaoAddAndGet() = runBlocking {
        //test adding and retrieving an activity 
        val testId = "test_activity_${System.currentTimeMillis()}"
        val now = Clock.System.now()
        
        val newActivity = RunActivity(
            id = testId,
            userId = "user1",
            source = ActivitySource.STRAVA,
            startTimeUtc = now,
            distanceKm = 5.5,
            movingTimeMin = 30
        )
        
        val addResult = activityDao.add(newActivity)
        assertTrue(addResult.isSuccess)
        
        val getResult = activityDao.getById(testId)
        assertTrue(getResult.isSuccess)
        val retrieved = getResult.getOrNull()
        assertNotNull(retrieved)
        assertTrue(retrieved?.distanceKm == 5.5)
        assertTrue(retrieved?.userId == "user1")
    }

    @Test
    fun testGoalDaoGet() = runBlocking {
        val now = Clock.System.now()
        val today = now.toLocalDateTime(TimeZone.UTC).date
        val weekStart = today.minus(DatePeriod(days = today.dayOfWeek.value - 1))

        val testGoal = WeeklyGoal(
            userId = "user1",
            weekStart = weekStart,
            targetKm = 20.0,
            completedKm = 5.0,
            status = GoalStatus.ON_TRACK
        )
        goalDao.upsert(testGoal)
        
        val result = goalDao.get("user1", weekStart)
        assertTrue("GoalDao.get should succeed", result.isSuccess)
    }

    @Test
    fun testGoalDaoUpsert() = runBlocking {
        val now = Clock.System.now()
        val today = now.toLocalDateTime(TimeZone.UTC).date
        val weekStart = today.minus(DatePeriod(days = today.dayOfWeek.value - 1))
        
        val testGoal = WeeklyGoal(
            userId = "user1",
            weekStart = weekStart,
            targetKm = 35.0,
            completedKm = 10.0,
            status = GoalStatus.ON_TRACK
        )
        
        val upsertResult = goalDao.upsert(testGoal)
        assertTrue("GoalDao.upsert should succeed", upsertResult.isSuccess)
        
        val retrieved = goalDao.get("user1", weekStart).getOrNull()
        assertNotNull("Retrieved goal should not be null", retrieved)
        assertTrue("Target km should be 35.0", retrieved?.targetKm == 35.0)
    }

    @Test
    fun testFriendsDaoGetFriendship() = runBlocking {
        //test getting frienship 
        //user1 should be friends with user2
        val result = friendsDao.getFriendship("user1", "user2")
        assertTrue(result.isSuccess)
        val friendship = result.getOrNull()
        assertNotNull(friendship)
    }

    @Test
    fun testFriendsDaoGetFriendshipsAsUserA() = runBlocking {
        //test getting friendships where user1 is user_a
        val result = friendsDao.getFriendshipsAsUserA("user1")
        assertTrue(result.isSuccess)
        val friendships = result.getOrNull()
        assertNotNull(friendships)
        assertTrue(friendships!!.isNotEmpty()) // user1 should have friendships
    }

    @Test
    fun testFriendsDaoGetFriendshipsAsUserB() = runBlocking {
        //test getting friendships where user2 is user_b
        val result = friendsDao.getFriendshipsAsUserB("user2")
        assertTrue(result.isSuccess)
        val friendships = result.getOrNull()
        assertNotNull(friendships)
    }

    @Test
    fun testAvatarDaoGet() = runBlocking {
        //test getting an avatar for a seeded user
        val result = avatarDao.get("user1")
        assertTrue(result.isSuccess)
        val avatar = result.getOrNull()
        assertNotNull(avatar)
        assertNotNull(avatar?.userId)
        assertNotNull(avatar?.level)
        assertNotNull(avatar?.happiness)
    }

    @Test
    fun testAvatarDaoUpsert() = runBlocking {
        //test updating an existing avatar
        val existing = avatarDao.get("user1").getOrNull()
        assertNotNull(existing)
        
        val updated = existing!!.copy(
            level = 5,
            happiness = 80f,
            mood = AvatarMood.HAPPY
        )
        val upsertResult = avatarDao.upsert(updated)
        assertTrue(upsertResult.isSuccess)
        
        //verify the update
        val retrieved = avatarDao.get("user1").getOrNull()
        assertNotNull(retrieved)
        assertTrue(retrieved?.level == 5)
        assertTrue(retrieved?.happiness == 80f)
        assertTrue(retrieved?.mood == AvatarMood.HAPPY)
    }

    @Test
    fun testStreakDaoGet() = runBlocking {
        //test getting a streak for a seeded user
        val result = streakDao.get("user1")
        assertTrue(result.isSuccess)
        val streak = result.getOrNull()
        assertNotNull(streak)
        assertNotNull(streak?.userId)
        assertNotNull(streak?.currentDays)
        assertNotNull(streak?.longestDays)
    }

    @Test
    fun testStreakDaoUpsert() = runBlocking {
        //test updating an existing streak
        val existing = streakDao.get("user1").getOrNull()
        assertNotNull(existing)
        
        val now = Clock.System.now()
        val today = now.toLocalDateTime(TimeZone.UTC).date
        
        val updated = existing!!.copy(
            currentDays = 10,
            longestDays = 15,
            lastRunDate = today
        )
        val upsertResult = streakDao.upsert(updated)
        assertTrue(upsertResult.isSuccess)
        
        //verify the update
        val retrieved = streakDao.get("user1").getOrNull()
        assertNotNull(retrieved)
        assertTrue(retrieved?.currentDays == 10)
        assertTrue(retrieved?.longestDays == 15)
        assertNotNull(retrieved?.lastRunDate)
    }
}
