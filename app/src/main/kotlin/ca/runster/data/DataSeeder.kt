package ca.runster.data

import ca.runster.data.dao.*
import ca.runster.domain.*
import kotlinx.datetime.*
import kotlin.random.Random


object DataSeeder {
    // creates dummy test data for development, only runs in debug builds
    private val runnerDao = RunnerDao()
    private val avatarDao = AvatarDao()
    private val activityDao = ActivityDao()
    private val goalDao = GoalDao()
    private val streakDao = StreakDao()
    private val friendsDao = FriendsDao() 
    

    //seeds the database with dummy data
    suspend fun seedDatabase() {
        // Create test users
        val existingUsers = runnerDao.getAll().getOrNull() 
        if(!existingUsers.isNullOrEmpty()) {
            android.util.Log.d("DataSeeder", "Database already seeded")
            return
        }


        val userIds = listOf("user1", "user2", "user3", "user4", "user5")
        
        //Seed runners
        seedRunners(userIds)
        
        //Seed avatars
        seedAvatars(userIds)
        
        //Seed activities 
        seedActivities(userIds)
        
        //Seed weekly goals
        seedWeeklyGoals(userIds)
        
        //Seed streaks
        seedStreaks(userIds)

        //Seed friends 
        seedFriends(userIds) 
    }
    
    private suspend fun seedRunners(userIds: List<String>) {
        val names = listOf("Alice Runner", "Bob Jogger", "Charlie Sprinter", "Diana Marathoner", "Eve Trailblazer")
        
        userIds.forEachIndexed { index, userId ->
            val runner = Runner(
                id = userId,
                displayName = names[index],
                stravaAthleteId = (1000000L + index).takeIf { Random.nextBoolean() },
                weeklyGoalKm = listOf(10.0, 15.0, 20.0, 25.0, 30.0)[index]
            )
            runnerDao.upsert(runner).getOrElse {
                android.util.Log.e("DataSeeder", "Failed to seed runner $userId: ${it.message}")
            }
        }
    }
    
//creates random avatars with varying levels and stats
    private suspend fun seedAvatars(userIds: List<String>) {
        val now = Clock.System.now()
        
        userIds.forEachIndexed { index, userId ->
            val avatar = Avatar(
                userId = userId,
                level = Random.nextInt(1, 10),
                xp = Random.nextInt(0, 900),
                happiness = Random.nextFloat() * 100f,
                mood = AvatarMood.entries.random(),
                lastUpdated = now,
                avatarNumber = Random.nextInt(1, 5)
            )
            avatarDao.upsert(avatar).getOrElse {
                android.util.Log.e("DataSeeder", "Failed to seed avatar $userId: ${it.message}")
            }
        }
    }
    
    // generates random run activities spread across 4 weeks
    private suspend fun seedActivities(userIds: List<String>) {
        val now = Clock.System.now()
        val timeZone = TimeZone.UTC
        
        userIds.forEach { userId ->
            // Generate activities for the past 4 weeks
            for (weekOffset in 0..3) {
                val weekStart = now.toLocalDateTime(timeZone).date
                    .minus(DatePeriod(days = weekOffset * 7))
                    .minus(DatePeriod(days = now.toLocalDateTime(timeZone).date.dayOfWeek.value - 1))
                
                // Generate 2-5 runs per week
                val numRuns = Random.nextInt(2, 6)
                
                for (dayOffset in 0 until numRuns) {
                    val runDay = weekStart.plus(DatePeriod(days = Random.nextInt(0, 7)))
                    val runTime = runDay.atTime(
                        hour = Random.nextInt(6, 20),
                        minute = Random.nextInt(0, 60)
                    )
                    val startTime = runTime.toInstant(timeZone)
                    
                    val activity = RunActivity(
                        id = "${userId}_${weekOffset}_${dayOffset}_${Random.nextInt(1000, 9999)}",
                        userId = userId,
                        source = ActivitySource.STRAVA,
                        startTimeUtc = startTime,
                        distanceKm = Random.nextDouble(2.0, 15.0),
                        movingTimeMin = Random.nextInt(15, 90)
                    )
                    
                    activityDao.add(activity).getOrElse {
                        android.util.Log.e("DataSeeder", "Failed to seed activity ${activity.id}: ${it.message}")
                    }
                }
            }
        }
    }

// creates weekly goals with varying completion statuses
    private suspend fun seedWeeklyGoals(userIds: List<String>) {
        val now = Clock.System.now()
        val timeZone = TimeZone.UTC
        val today = now.toLocalDateTime(timeZone).date
        
        userIds.forEach { userId ->
            // Get user's weekly goal from runner
            val runner = runnerDao.get(userId).getOrNull()
            val targetKm = runner?.weeklyGoalKm ?: 15.0
            
            // Create goals for current week and past 3 weeks
            for (weekOffset in 0..3) {
                val weekStart = today
                    .minus(DatePeriod(days = weekOffset * 7))
                    .minus(DatePeriod(days = today.dayOfWeek.value - 1))
                
                // Calculate completed km from activities
                val activities = activityDao.getAllByUser(userId).getOrNull() ?: emptyList()
                val weekActivities = activities.filter { activity ->
                    val activityDate = activity.startTimeUtc.toLocalDateTime(timeZone).date
                    val weekEnd = weekStart.plus(DatePeriod(days = 6))
                    activityDate >= weekStart && activityDate <= weekEnd
                }
                val completedKm = weekActivities.sumOf { it.distanceKm }
                
                val status = when {
                    completedKm >= targetKm -> GoalStatus.ACHIEVED
                    completedKm >= targetKm * 0.7 -> GoalStatus.ON_TRACK
                    else -> GoalStatus.BEHIND
                }
                
                val goal = WeeklyGoal(
                    userId = userId,
                    weekStart = weekStart,
                    targetKm = targetKm,
                    completedKm = completedKm,
                    status = status
                )
                
                goalDao.upsert(goal).getOrElse {
                    android.util.Log.e("DataSeeder", "Failed to seed goal for $userId week $weekStart: ${it.message}")
                }
            }
        }
    }

//calculates and seeds streak data based on seeded activities
    private suspend fun seedStreaks(userIds: List<String>) {
        val now = Clock.System.now()
        val timeZone = TimeZone.UTC
        val today = now.toLocalDateTime(timeZone).date
        
        userIds.forEach { userId ->
            // Get activities to calculate streak
            val activities = activityDao.getAllByUser(userId).getOrNull() ?: emptyList()
            
            if (activities.isNotEmpty()) {
                val sortedActivities = activities.sortedByDescending { it.startTimeUtc }
                val lastActivity = sortedActivities.first()
                val lastRunDate = lastActivity.startTimeUtc.toLocalDateTime(timeZone).date
                
                // Calculate current streak (simplified - counts consecutive days with runs)
                var currentStreak = 0
                var checkDate = today
                val activityDates = activities.map { 
                    it.startTimeUtc.toLocalDateTime(timeZone).date 
                }.toSet()
                
                while (activityDates.contains(checkDate)) {
                    currentStreak++
                    checkDate = checkDate.minus(DatePeriod(days = 1))
                }
                
                // Calculate longest streak (simplified)
                val longestStreak = maxOf(currentStreak, Random.nextInt(5, 30))
                
                val streak = Streak(
                    userId = userId,
                    currentDays = currentStreak,
                    longestDays = longestStreak,
                    lastRunDate = lastRunDate
                )
                
                streakDao.upsert(streak).getOrElse {
                    android.util.Log.e("DataSeeder", "Failed to seed streak for $userId: ${it.message}")
                }
            } else {
                // No activities, create default streak
                val streak = Streak(
                    userId = userId,
                    currentDays = 0,
                    longestDays = 0,
                    lastRunDate = null
                )
                streakDao.upsert(streak).getOrElse {
                    android.util.Log.e("DataSeeder", "Failed to seed streak for $userId: ${it.message}")
                }
            }
        }
    }

    //creates a small friend network between test users
    private suspend fun seedFriends(userIds: List<String>) {
        // Create a network of friendships
        // Ensures user_id_a < user_id_b (database constraint)
        
        val friendships = mutableListOf<Pair<String, String>>()
        
        //Create some friendships 
        //user1 friends with user2, user3
        friendships.add(Pair("user1", "user2"))
        friendships.add(Pair("user1", "user3"))
        
        //user2 friends with user4
        friendships.add(Pair("user2", "user4"))
        
        //user3 friends with user4, user5
        friendships.add(Pair("user3", "user4"))
        friendships.add(Pair("user3", "user5"))
        
        //user4 friends with user5
        friendships.add(Pair("user4", "user5"))
        
        //Add all friendships
        friendships.forEach { (userIdA, userIdB) ->
            //we need to ensure a < b for the database constraint
            val (normalizedA, normalizedB) = if (userIdA < userIdB) {
                Pair(userIdA, userIdB)
            } else {
                Pair(userIdB, userIdA)
            }
            
            friendsDao.addFriendship(normalizedA, normalizedB).getOrElse {
                android.util.Log.e("DataSeeder", "Failed to seed friendship $normalizedA-$normalizedB: ${it.message}")
            }
        }
        
        android.util.Log.d("DataSeeder", "Seeded ${friendships.size} friendships")
    }

} 