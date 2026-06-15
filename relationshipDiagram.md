```mermaid
classDiagram
    %% ============================================
    %% UI LAYER (ViewModels)
    %% ============================================
    
    class HomeViewModel {
        <<ViewModel - Monster Screen>>
        -activityRepository: ActivityRepository
        -challengeRepository: ChallengeRepository
        -avatarRepository: AvatarRepository
        -runnerRepository: RunnerRepository
        -achievementService: AchievementService
        -groqService: GroqService
        -activityModel: ActivityModel
        +loadAvatarFromDatabase()
        +syncRun(km: Float)
        +playWithMonster()
        +feedMonster()
        +performDailyCheckIn()
        +addManualRun()
        +loadAchievements()
        +checkAndUnlockAchievements()
        +generateRunsterMessage()
    }
    
    class ProgressLogViewModel {
        <<ViewModel - Progress Log Screen>>
        -activityRepository: ActivityRepository
        +loadActivities(userId: String)
        +refreshActivities(userId: String)
        +getWeekProgress()
        +calcTotal()
    }
    
    class FriendsViewModel {
        <<ViewModel - Friends Screen>>
        -friendsRepository: FriendsRepository
        -runnerRepository: RunnerRepository
        -avatarRepository: AvatarRepository
        -activityRepository: ActivityRepository
        +loadFriends(userId: String)
        +removeFriend()
        +searchUsers()
        +addFriend()
    }
    
    class ChallengesViewModel {
        <<ViewModel - Challenges Screen>>
        -repository: ChallengeRepository
        +loadChallenges(userId: String)
        +createChallenge()
        +acceptChallenge()
        +declineChallenge()
        +cancelChallenge()
    }
    
    class LoginViewModel {
        <<ViewModel - Login Screen>>
        -runnerRepository: RunnerRepository
        -avatarRepository: AvatarRepository
        +signUp(displayName: String, password: String)
        +login(displayName: String, password: String)
    }
    
    %% ============================================
    %% DOMAIN LAYER - Entities
    %% ============================================
    
    class Runner {
        <<Entity>>
        +id: String
        +displayName: String
        +stravaAthleteId: Long?
        +weeklyGoalKm: Double
        +passwordHash: String?
        +passwordSalt: String?
    }
    
    class RunActivity {
        <<Entity>>
        +id: String
        +userId: String
        +source: ActivitySource
        +startTimeUtc: Instant
        +distanceKm: Double
        +movingTimeMin: Int
    }
    
    class Avatar {
        <<Entity>>
        +userId: String
        +level: Int
        +xp: Int
        +happiness: Float
        +mood: AvatarMood
        +lastUpdated: Instant
        +avatarNumber: Int
        +energy: Int
    }
    
    class WeeklyGoal {
        <<Entity>>
        +userId: String
        +weekStart: LocalDate
        +targetKm: Double
        +completedKm: Double
        +status: GoalStatus
    }
    
    class Streak {
        <<Entity>>
        +userId: String
        +currentDays: Int
        +longestDays: Int
        +lastRunDate: LocalDate?
    }
    
    class Challenge {
        <<Entity>>
        +id: String
        +challengerId: String
        +challengedId: String
        +challengeType: ChallengeType
        +targetValue: Double
        +challengerProgress: Double
        +challengedProgress: Double
        +status: ChallengeStatus
        +winnerId: String?
        +createdAt: Instant
        +startDate: Instant?
        +endDate: Instant?
        +durationDays: Int
    }
    
    class Achievement {
        <<Entity>>
        +id: String
        +name: String
        +description: String
        +iconName: String
        +category: String
        +requirementType: String
        +requirementValue: Double
        +xpReward: Int
        +sortOrder: Int
    }
    
    class UserAchievement {
        <<Entity>>
        +userId: String
        +achievementId: String
        +unlockedAt: Instant
    }
    
    class ProgressSummary {
        <<Entity>>
        +userId: String
        +weekStart: LocalDate
        +totalKm: Double
        +goal: WeeklyGoal
        +streak: Streak
        +level: Int
        +xp: Int
        +mood: AvatarMood
    }
    
    class GameState {
        <<Domain Model>>
        +level: Int
        +xp: Int
        +xpToNextLevel: Int
        +happiness: Float
        +maxHappiness: Int
        +energy: Int
        +mood: AvatarMood
        +weeklyProgressKm: Double
        +weeklyGoalKm: Double
        +runsThisWeek: Int
        +kmToday: Float
        +activeChallengesCount: Int
        +achievementsUnlocked: Int
        +totalAchievements: Int
        +displayName: String
        +weeklyProgressPercentage: Double
        +isWeeklyGoalOnTrack: Boolean
        +isWeeklyGoalAchieved: Boolean
        +xpProgress: Float
    }
    
    class ChallengeUI {
        <<UI Model>>
        +challenge: Challenge
        +isChallenger: Boolean
        +opponentName: String
        +opponentAvatar: Int
        +myProgress: Double
        +opponentProgress: Double
        +progressPercentage: Float
        +opponentProgressPercentage: Float
        +isWinning: Boolean
        +daysRemaining: Int?
        +statusText: String
        +canRespond: Boolean
        +typeLabel: String
        +targetLabel: String
        +myProgressLabel: String
        +opponentProgressLabel: String
    }
    
    class UserStats {
        <<Domain Model>>
        +totalDistanceKm: Double
        +totalRuns: Int
        +currentStreak: Int
        +longestStreak: Int
        +friendsCount: Int
        +challengesCompleted: Int
        +challengesWon: Int
        +monsterLevel: Int
        +monsterHappiness: Float
        +weeklyGoalsCompleted: Int
        +longestSingleRunKm: Double
    }
    
    class AchievementProgress {
        <<Domain Model>>
        +achievement: Achievement
        +isUnlocked: Boolean
        +unlockedAt: Instant?
        +currentProgress: Double
        +progressPercentage: Float
    }
    
    %% ============================================
    %% DOMAIN LAYER - Models 
    %% ============================================
    
    class ActivityModel {
        <<Domain Model>>
        +forUserInWeek(activities, userId, weekStart): List~RunActivity~
        +totalKmInWeek(activities, userId, weekStart): Double
        +sortedByDescendingStartTime(activities): List~RunActivity~
    }
    
    class AvatarModel {
        <<Domain Model>>
        +createDefaultAvatar(userId: String): Avatar
        +applyWeeklyProgress(current, goal, happiness): Avatar
        -levelFor(xp: Int): Int
    }
    
    class GoalModel {
        <<Domain Model>>
        +recomputeGoal(existing, userId, weekStart, completed, defaultTarget): WeeklyGoal
        +createOrUpdateGoal(current, userId, weekStart, targetKm): WeeklyGoal
    }
    
    class StreakModel {
        <<Domain Model>>
        +computeStreak(existing, runs, userId): Streak
        +createDefaultStreak(userId: String): Streak
    }
    
    class RunnerModel {
        <<Domain Model>>
        +setWeeklyGoalForRunner(runner, km: Double): Runner
    }
    
    %% ============================================
    %% DOMAIN LAYER - Services
    %% ============================================
    
    class AchievementService {
        <<Domain Service>>
        -achievementRepository: IAchievementRepository
        -activityDao: IActivityDao
        -streakDao: IStreakDao
        -friendsDao: IFriendsDao
        -challengeDao: IChallengeDao
        -avatarDao: IAvatarDao
        -goalDao: IGoalDao
        +getUserStats(userId: String): UserStats
        +getAchievementProgress(userId: String): List~AchievementProgress~
        +checkAndUnlockAchievements(userId: String): List~Achievement~
        +getUnlockedCount(userId: String): Int
        +getTotalCount(): Int
    }
    
    class FriendsService {
        <<Domain Service>>
        -avatarModel: AvatarModel
        +validateDifferentUsers(a: String, b: String): Boolean
        +normalizeUserIds(a: String, b: String): Pair~String, String~
        +mergeFriendships(friendsAsUserA, friendsAsUserB): Set~String~
        +friendAvatarStatuses(friendIds, friendRunners, friendAvatars): List~FriendAvatarStatus~
    }
    
    %% ============================================
    %% DOMAIN LAYER - Enums
    %% ============================================
    
    class ActivitySource {
        <<enumeration>>
        STRAVA
        MANUAL
    }
    
    class GoalStatus {
        <<enumeration>>
        BEHIND
        ON_TRACK
        ACHIEVED
    }
    
    class AvatarMood {
        <<enumeration>>
        TIRED
        NEUTRAL
        HAPPY
    }
    
    class ChallengeStatus {
        <<enumeration>>
        PENDING
        ACTIVE
        COMPLETED
        DECLINED
        CANCELLED
    }
    
    class ChallengeType {
        <<enumeration>>
        DISTANCE
        DURATION
        RUNS_COUNT
        STREAK
    }
    
    %% ============================================
    %% DATA LAYER - Repositories
    %% ============================================
    
    class ActivityRepository {
        <<Repository>>
        -activityDao: IActivityDao
        -activityModel: ActivityModel
        +addActivity(activity: RunActivity)
        +getActivitiesForWeek(userId, weekStart): List~RunActivity~
        +getTotalKmForWeek(userId, weekStart): Double
        +getActivityById(id: String): RunActivity?
        +getAllActivitiesByUser(userId: String): List~RunActivity~
    }
    
    class AvatarRepository {
        <<Repository>>
        -avatarDao: IAvatarDao
        -avatarModel: AvatarModel
        +getAvatar(userId: String): Avatar
        +saveAvatar(avatar: Avatar)
        +applyWeeklyProgress(userId, goal, happiness)
    }
    
    class ChallengeRepository {
        <<Repository>>
        -challengeDao: IChallengeDao
        +getActiveChallenges(userId: String): List~Challenge~
        +getCompletedChallenges(userId: String): List~Challenge~
        +getPendingChallenges(userId: String): List~Challenge~
        +createChallenge(...): Result~Challenge~
        +acceptChallenge(challengeId: String): Result~Unit~
        +declineChallenge(challengeId: String): Result~Unit~
        +cancelChallenge(challengeId: String): Result~Unit~
        +updateChallengerProgress(challengeId, progress)
        +updateChallengedProgress(challengeId, progress)
    }
    
    class FriendsRepository {
        <<Repository>>
        -friendsDao: IFriendsDao
        -friendsService: FriendsService
        +addFriend(a: String, b: String, mutual: Boolean)
        +removeFriend(a: String, b: String, mutual: Boolean)
        +getFriends(userId: String): Set~String~
        +areFriends(a: String, b: String): Boolean
    }
    
    class GoalRepository {
        <<Repository>>
        -goalDao: IGoalDao
        -activityRepository: IActivityRepository
        -goalModel: GoalModel
        +recomputeGoal(userId, weekStart, defaultTargetKm): WeeklyGoal
        +setGoalTarget(userId, weekStart, targetKm)
        +getGoal(userId, weekStart): WeeklyGoal?
        +getAchievedGoalsCount(userId: String): Int
    }
    
    class RunnerRepository {
        <<Repository>>
        -runnerDao: IRunnerDao
        -runnerModel: RunnerModel
        +getRunner(id: String): Runner?
        +saveRunner(runner: Runner)
        +updateWeeklyGoal(id: String, km: Double)
        +getAllRunners(): List~Runner~
        +searchUsersByName(query: String): List~Runner~
        +findRunnerByDisplayName(exactName: String): Runner?
    }
    
    class StreakRepository {
        <<Repository>>
        -streakDao: IStreakDao
        -activityRepository: IActivityRepository
        -streakModel: StreakModel
        +updateStreak(userId, weekStart): Streak
        +getStreak(userId: String): Streak
    }
    
    class AchievementRepository {
        <<Repository>>
        -achievementDao: IAchievementDao
        +getAchievementProgress(userId, stats): List~AchievementProgress~
        +checkAndUnlockAchievements(userId, stats): List~Achievement~
        +getUnlockedCount(userId: String): Int
        +getTotalCount(): Int
    }
    
    %% ============================================
    %% DATA LAYER - DAOs (Data Access Objects)
    %% ============================================
    
    class IActivityDao {
        <<interface>>
        +getAllByUser(userId: String): Result~List~RunActivity~~~
        +getById(id: String): Result~RunActivity?~
        +add(activity: RunActivity): Result~Unit~
    }
    
    class IAvatarDao {
        <<interface>>
        +get(userId: String): Result~Avatar?~
        +upsert(avatar: Avatar): Result~Unit~
    }
    
    class IChallengeDao {
        <<interface>>
        +getAllByUser(userId: String): Result~List~Challenge~~~
        +getById(id: String): Result~Challenge?~
        +upsert(challenge: Challenge): Result~Unit~
    }
    
    class IFriendsDao {
        <<interface>>
        +addFriendship(userIdA: String, userIdB: String): Result~Unit~
        +removeFriendship(userIdA: String, userIdB: String): Result~Unit~
        +getFriendshipsAsUserA(userId: String): Result~List~Friendship~~~
        +getFriendshipsAsUserB(userId: String): Result~List~Friendship~~~
    }
    
    class IGoalDao {
        <<interface>>
        +get(userId: String, weekStart: LocalDate): Result~WeeklyGoal?~
        +upsert(goal: WeeklyGoal): Result~Unit~
        +getAchievedCount(userId: String): Result~Int~
    }
    
    class IRunnerDao {
        <<interface>>
        +get(id: String): Result~Runner?~
        +upsert(runner: Runner): Result~Unit~
        +getAll(): Result~List~Runner~~~
        +searchByName(query: String): Result~List~Runner~~~
        +findByDisplayName(exactName: String): Result~Runner?~
    }
    
    class IStreakDao {
        <<interface>>
        +get(userId: String): Result~Streak?~
        +upsert(streak: Streak): Result~Unit~
    }
    
    class IAchievementDao {
        <<interface>>
        +getAll(): Result~List~Achievement~~~
        +getById(id: String): Result~Achievement?~
        +getUserAchievements(userId: String): Result~List~UserAchievement~~~
        +addUserAchievement(userAchievement: UserAchievement): Result~Unit~
    }
    
    %% ============================================
    %% DATA LAYER - Data Services
    %% ============================================
    
    class UserAuthService {
        <<Data Service>>
        +getLocalUserId(context: Context): String
        +setUserId(context, userId, isStravaUser)
        +getUserId(context: Context): String?
        +getUserName(context: Context): String?
        +setUserName(context, userName)
        +isStravaUser(context: Context): Boolean
        +isLoggedIn(context: Context): Boolean
        +clearSession(context: Context)
        +createLocalRunner(context, displayName): Runner
        +createDefaultAvatar(userId: String): Avatar
    }
    
    class GroqService {
        <<Data Service>>
        +generateRunsterMessage(gameState: GameState): String?
    }
    
    class PasswordHasher {
        <<Data Service>>
        +generateSalt(): String
        +hashPassword(password: String, salt: String): String
        +verifyPassword(password: String, hash: String, salt: String): Boolean
    }
    
    %% ============================================
    %% RELATIONSHIPS
    %% ============================================
    
    HomeViewModel --> ActivityRepository
    HomeViewModel --> ChallengeRepository
    HomeViewModel --> AvatarRepository
    HomeViewModel --> RunnerRepository
    HomeViewModel --> AchievementService
    HomeViewModel --> GroqService
    HomeViewModel --> ActivityModel
    HomeViewModel --> GameState
    
    ProgressLogViewModel --> ActivityRepository
    
    FriendsViewModel --> FriendsRepository
    FriendsViewModel --> RunnerRepository
    FriendsViewModel --> AvatarRepository
    FriendsViewModel --> ActivityRepository
    
    ChallengesViewModel --> ChallengeRepository
    
    LoginViewModel --> RunnerRepository
    LoginViewModel --> AvatarRepository
    LoginViewModel --> PasswordHasher
    
    ActivityModel --> RunActivity
    AvatarModel --> Avatar
    GoalModel --> WeeklyGoal
    StreakModel --> Streak
    RunnerModel --> Runner
    
    AchievementService --> AchievementRepository
    AchievementService --> UserStats
    AchievementService --> AchievementProgress
    AchievementService --> Achievement
    
    FriendsService --> AvatarModel
    FriendsService --> Runner
    FriendsService --> Avatar
    
    GameState --> AvatarMood
    ChallengeUI --> Challenge
    ProgressSummary --> WeeklyGoal
    ProgressSummary --> Streak
    ProgressSummary --> AvatarMood
    
    RunActivity --> ActivitySource
    WeeklyGoal --> GoalStatus
    Avatar --> AvatarMood
    Challenge --> ChallengeStatus
    Challenge --> ChallengeType
    
    ActivityRepository --> IActivityDao
    ActivityRepository --> ActivityModel
    
    AvatarRepository --> IAvatarDao
    AvatarRepository --> AvatarModel
    
    ChallengeRepository --> IChallengeDao
    
    FriendsRepository --> IFriendsDao
    FriendsRepository --> FriendsService
    
    GoalRepository --> IGoalDao
    GoalRepository --> GoalModel
    GoalRepository --> IActivityRepository
    
    RunnerRepository --> IRunnerDao
    RunnerRepository --> RunnerModel
    
    StreakRepository --> IStreakDao
    StreakRepository --> StreakModel
    StreakRepository --> IActivityRepository
    
    AchievementRepository --> IAchievementDao
    
    UserAuthService --> Runner
    UserAuthService --> Avatar
```