## 1. DESCRIPTION

# Runster

Runster is an application that helps runners of all skill levels stay motivated and consistent in their fitness journey. Users connect their Strava account, and Runster transforms their logged runs into progress for a digital monster companion that grows, evolves, and unlocks new abilities as they achieve milestones. The application makes running more engaging by turning every Kilometre into an adventure, and it encourages friendly competition and collaboration by allowing runners to share their monsters and achievements with friends.

## Team Members & Contact Information
* Anthony Fuca (<ajfuca@uwaterloo.ca>)
* Gurjot Kooner (<gs3koone@uwaterloo.ca>)
* Henil Desai (<hp2desai@uwaterloo.ca>)
* Satya Patel (<s59patel@uwaterloo.ca>)

## Main Screen
![Main Screen](Main_Screen.png)
## Project Showcase
<https://youtube.com/shorts/3yvHnL-aLGU?feature=share>

## Acknoweledgments
Backend & Database
Supabase (v3.0.0) — https://supabase.com/
Backend-as-a-service for database, authentication, and realtime features
Networking

Retrofit (v2.11.0) — https://square.github.io/retrofit/
Type-safe HTTP client for Android (used for Strava API integration)

Gson Converter (v2.11.0) — https://github.com/google/gson
JSON serialization/deserialization for Retrofit

Ktor Client (v3.1.3) — https://ktor.io/
Asynchronous HTTP client (used with Supabase)

Kotlin Extensions
Kotlinx Coroutines (v1.9.0) — https://github.com/Kotlin/kotlinx.coroutines
Asynchronous programming support

Kotlinx Serialization (v1.7.1) — https://github.com/Kotlin/kotlinx.serialization
JSON serialization

Kotlinx DateTime (v0.6.0) — https://github.com/Kotlin/kotlinx-datetime
Multiplatform date/time handling

UI Framework
Jetpack Compose (BOM 2024.09.00) — https://developer.android.com/jetpack/compose
Modern Android UI toolkit

Material 3 — https://m3.material.io/
Material Design components
Material Icons Extended — Icon library for Compose

Testing
JUnit (v4.13.2) — https://junit.org/junit4/
Unit testing framework

MockK (v1.13.8) — https://mockk.io/
Mocking library for Kotlin

Espresso (v3.5.1) — https://developer.android.com/training/testing/espresso
UI testing

External APIs

Strava API — https://developers.strava.com/
Fitness activity data integration

Groq API — https://groq.com/
AI/LLM for generating monster messages


Android Developers Documentation -> https://developer.android.com/docs
Jetpack Compose Samples -> https://github.com/android/compose-samples
Supabase Kotlin Documentation -> https://supabase.com/docs/reference/kotlin/introduction
Strava API Documentation -> https://developers.strava.com/docs/reference/
Kotlin Language Documentation -> https://kotlinlang.org/docs/home.html
Material Design 3 Guidelines -> https://m3.material.io/develop/android/jetpack-compose

## Releases

## 2. Project Information

## Team Contract
Here is our [Team Contract](https://git.uwaterloo.ca/ajfuca/project-team-17/-/blob/main/Team_Contract_-_Team_101-17.docx?ref_type=heads) which outlines the expectations, behviours, meeting requirements, communication methods, etc.

## Project Proposal
Here is our [Project Proposal](https://git.uwaterloo.ca/ajfuca/project-team-17/-/wikis/Project-Proposal) which provides more information on users and specific use cases of the application.

# Meeting Minutes
Here is our [Meeting Minutes and Agenda Notes](https://git.uwaterloo.ca/ajfuca/Runster/-/wikis/home)

# Developer Logs
[Anthony Developer Logs](https://git.uwaterloo.ca/ajfuca/Runster/-/wikis/Anthony:-Developer-Journal)
[Henil Developer Logs](https://git.uwaterloo.ca/ajfuca/Runster/-/wikis/Henil:-Development-Journal)
[Satya Developer Logs](https://git.uwaterloo.ca/ajfuca/Runster/-/wikis/Satya-Development-Journal)
[Gurjot Developer Logs](https://git.uwaterloo.ca/ajfuca/Runster/-/wikis/Gurjot-Development-Journal)

# Team Reflections

### Features We Did Not Complete

We originally planned several features that did not make it into the final release:

- Customization options for monsters (hats, items, skins, and other cosmetics)
- A social feed with likes and comments on runs
- In app mapps with custom GPS routes
- Advanced analytics such as pace distribution charts and long term performance trends
- Push notifications for missed goals and streak reminders (We did in app notifications though)

We dropped these features mainly because of scope and time. Once we had Strava integration, the monster progression system, weekly goals, and the challenges system, we saw that building cosmetics, a full social layer, and advanced analytics would stretch the team too thin. As a group, we decided to prioritize reliability of syncing and data storage, the core game loop (monster mood and XP, streaks, challenges), and a polished basic UI. Features that required more backend changes, complex state, or heavy visual work went to the bottom of the list.

### Software Engineering Practices

We tried to follow a few simple but consistent practices:

- Small, vertical slices of work  
  We cut the work into end to end pieces like "Challenge accept flow" instead of broad tasks like "backend" or "UI". This was effective because each slice could be built, tested, and demonstrated independently, and it reduced half finished features.

- Layered architecture  
  We separated domain logic, data access, and UI. Viewmodels handled state and coordination, repositories dealt with Strava and Supabase, and Compose screens focused on presentation. This made it easier to test the important business logic, such as streak calculation, challenge state transitions, and monster mood rules.

- Testing focused on core logic  
  We wrote unit tests for streaks, monster state transitions, progress summaries, and challenge rules. These tests were very effective whenever we refactored internals, because they quickly showed if we had broken any game rules. We were less systematic about UI and end to end tests, so some UX issues were only found by manual testing.

- Encapsulation of external APIs  
  Strava, Supabase, and AI calls were wrapped behind interfaces and repositories. This kept the UI clean and allowed us to swap or mock implementations more easily during testing.

Some practices were less effective:

- Documentation that was uneven  
  We documented complex areas such as challenges and database schemas reasonably well, but many smaller components were left undocumented. 

- Informal agreements on style  
  We had general conventions for naming and structure, but they were not fully written down. Most of the time this was fine, but occasionally it led to small inconsistencies that could have been avoided with a short style guide.


### How the Team Adapted Over Time

At the beginning, we tried to divide the work by technical area. One person focused mostly on Strava, another on Supabase, another on UI, and so on. This created integration problems when components finally came together. Data formats, error handling, and assumptions about state sometimes did not match, taking significant effort to rectify. 

We also improved communication. At the start, we focused a lot on working together in the same location and at the same time, overtime we moved to a asymchronous approach, where we worked on our own time on a set of delegated features, meeting on the couple of days before the sprint deadline to merge all of our changes together and make last minute updates. This was more efficient in terms of developer ours actually spent on our project. 

---

### Technical and Design Challenges

#### Design or solution we are proud of

We are proud of the LLM integration that we did to get the "Runster Messages". This was an interesting way and surprisingly frictionless way to work with a web service. With the Groq API and kotlinx serialization, the integration was not difficult to make into our app, yet improved the user experience significantly. We captured the game state in a data class, and used that to structure input to the LLM to get personalized user messages. Using a dataclass with kotlinx serialization was an easier way than manually manipulating the json. 


#### Hardest technical challenge

The hardest technical challenge was working with the strava API, and converting the ingested data into the models, objects and classes that we were using in our app. We achieved this by creating seperate data classes for strava API responses, and then adding logic to map between them. kotlin serialization handled parsing so we didnt have to worry about that, and mapping functions handled type conersions. This was hard because ... 

---

### What We Would Do Differently Next Time

For a future project, we would:

- Start with an even smaller core feature set, then only add new features after the basic loop is stable and tested.
- Do significant UI testing early, we missed this, and some bugs continued down the pipeline, becoming harder to fix. 
- Come up with more rich and accurate data models, ended up having to add more 
- Consistently document changes and structure for each other, especially early on when key decisions were being made. 
- Set clearer guidelines on documentation to make sure we're all on the same page in terms of how we document our code. 


# 3. User Guide
---

## Getting Started

### Platform Support

**Runster** is an Android application that supports:

- **Device Requirements**: Any Android phone running Android 8.0 or higher
- **Internet Connection**: Required for account creation, Strava integration, and syncing data with the backend

### Installation Instructions
To test in on an Android Virtual Device (or AVD), on android studio, go to the device manager on the right bar -> press `+` -> select `Create Virtual Device` -> Select any of the devices -> Select an android version higher than 8.0 -> and press finish.

Otherwise to test locally, once you receive the APK, installing the app is straightforward. You can transfer the `app-release.apk` file to your phone using a method of your choice and then tap the file to begin installation. You may be prompted to install from unknown sources. After installation Runster will appear and ready for you to launch.

### First Launch

1. **Create an Account**
   - When you first launch Runster, you'll see the Login screen, where you have the option to log in with strava, log in with an existing (non strava) account, or sign up with a non-strava account. User sessions persist until you log out. 

2. **Initial Setup**
   - After logging in, you'll be taken to the Monster screen with default stats populated. 

## Usage Guide

Runster has five main screens accessible via the bottom navigation bar. This guide will walk you through each feature.

### Navigation

The app uses a bottom navigation bar with five tabs:

- **Friends** - Add friends or view your friends statuses 
- **Challenges** - View and create running challenges. You can see completed and active challenges by changing the tab on the top of the screen 
- **Monster** - Interact with your monster companion, feed, play, the monster. Add a run manually, or sync strava activities. Also view your monster's messages. 
- **Progress Log** - View your past activities and stats for runs. 
- **Settings** - App settings (switch to dark mode) and logout 

---

### Monster Screen

The Monster screen is your home base where you interact with your digital running companion.

#### Viewing Your Monster

- **Monster Display**: Your monster appears in the center, showing its current mood (HAPPY, NEUTRAL, or TIRED)
- **Level Progress**: See your monster's current level and progress toward the next level
- **Weekly Goal**: Track your weekly running goal progress
- **Stats**: View your monster's Happiness and Energy levels
- **Runster Message**: Read personalized messages from your monster based on your progress

#### Interacting with Your Monster

**Feed Your Monster**

- Tap the **Feed** button to increase your monster's happiness
- Costs 30 energy points
- Has a 90-minute cooldown period
- Increases happiness by 28 points

**Play with Your Monster**

- Tap the **Play** button to interact with your monster
- Costs 10 energy points
- Increases happiness by 8 points
- Can be used multiple times, but frequent use has diminishing returns

#### Adding Runs

**Manual Run Entry**

- If Strava is not connected, you'll see a "Manual Entry" card
- Tap **Add Run** to manually log a run
- Enter:
  - Distance (in kilometers)
  - Duration (in minutes)
  - Date and time of the run
- Tap **Save** to add the run
- Your monster will gain XP and energy based on the distance

**Strava Integration** (Optional)

- If you've connected your Strava account you can automatically sync runs
- When connected, you'll see a "Strava" card instead of Manual Entry
- Tap **Sync Activities** to fetch your latest runs from Strava
- Runs are automatically converted to XP and energy for your monster

#### Achievements

- Tap the **Achievements** button (trophy icon) in the top-right corner
- View all available achievements and your progress
- Unlock achievements by completing various milestones:
  - Distance milestones
  - Run count milestones
  - Streak achievements
  - Social or Monster-related

#### Daily Check-In

- Your monster automatically performs a daily check-in when you open the app
- Daily check-ins grant:
  - 10 energy points
  - Happiness boost (more if you ran that day)
- Check-ins reset at midnight

---

### Progress Log Screen

View your complete running history and weekly progress.

#### Features

**Activity List**

- Scroll through all your logged runs
- Each entry shows:
  - Date of the run
  - Distance (km)
  - Duration (minutes)
  - Source (Manual or Strava)
  - Estimated happiness and XP gained

**Weekly Progress**

- View your progress for the current week
- See daily breakdown of kilometers run
- Track progress toward your weekly goal
- Total distance for the week is displayed

**Manual Run Entry**

- Tap the **+** button to add a manual run entry
- Same interface as the Monster screen manual entry

---

### Friends Screen

Connect with other Runster users and see their progress.

#### Adding Friends

1. Tap the Add friend button
2. Enter a friend's display name in the search box
3. Select a friend from the search results
4. Tap add friend to send a friend request
5. The friend will appear in your friends list once added

#### Viewing Friends

- Your friends list shows:
  - Friend's display name
  - Their monster's avatar and mood
  - Their current level
  - Total distance run
- Friends are sorted alphabetically

#### Challenging Friends

- Tap on any friend in your list
- You'll be taken to the Challenges screen with that friend pre-selected
- Create a challenge directly from the friend's profile

#### Removing Friends

- Long-press on a friend in your list
- Tap **Remove Friend** to unfriend them

---

### Challenges Screen

Compete with friends in running challenges.

#### Challenge Types

You can create four types of challenges:

- **Distance Challenge**: First to reach a target distance (km)
- **Duration Challenge**: First to reach a target running time (minutes)
- **Runs Count Challenge**: First to complete a target number of runs
- **Streak Challenge**: First to achieve a target consecutive days running

#### Creating a Challenge

1. Navigate to the Challenges screen
2. Tap **Create Challenge** (or select a friend from the Friends screen)
3. Select a friend to challenge
4. Choose the challenge type
5. Set the target value (e.g., 50 km, 10 runs, etc.)
6. Set the duration (number of days)
7. Tap **Create** to send the challenge

#### Challenge Status

Challenges can have different statuses:

- **Pending**: Waiting for the challenged friend to accept
- **Active**: Challenge is ongoing
- **Completed**: Challenge has ended (winner determined)
- **Declined**: Friend declined the challenge
- **Cancelled**: You cancelled the challenge

#### Responding to Challenges

- If you receive a challenge, you'll see it in the "Pending" section
- Tap **Accept** to join the challenge
- Tap **Decline** to reject the challenge

#### Viewing Challenge Progress

- Active challenges show:
  - Your progress vs. opponent's progress
  - Progress bars for both participants
  - Days remaining
  - Who's currently winning
- Completed challenges show the winner

#### Challenge Progress Updates

- Your progress updates automatically when you:
  - Add a manual run
  - Sync Strava activities
- Only runs within the challenge date range count toward progress

---

### Settings Screen

Manage your app preferences and account.

#### Features

**Theme Settings**

- Toggle between Light and Dark mode
- Your preference is saved automatically

**Account Information**

- View your display name
- View your account type (Local or Strava)

**Logout**

- Tap **Logout** to sign out of your account
- You'll be returned to the Login screen
- Your data is saved and will be available when you log back in

---


# 4. Design Documents

# Class Diagrams

The application follows a **Layered Architecture** with three main layers:
1. **UI Layer** - ViewModels that manage UI state
2. **Domain Layer** - Entities, Models, and Services containing business logic
3. **Data Layer** - Repositories and DAOs for data access

# UML Diagram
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


---


### UI Layer
- **HomeViewModel** - Manages Monster Screen state (avatar, achievements, activities)
- **ProgressLogViewModel** - Manages Progress Log Screen state (activities, weekly progress)
- **FriendsViewModel** - Manages Friends Screen state (friend list, search, add/remove)
- **ChallengesViewModel** - Manages Challenges Screen state (active/completed challenges)
- **LoginViewModel** - Manages Login Screen state (authentication)

### Domain Layer

#### Entities
- Core data structures: `Runner`, `RunActivity`, `Avatar`, `WeeklyGoal`, `Streak`, `Challenge`, `Achievement`, `UserAchievement`, `ProgressSummary`

#### Models (Business Logic)
- `ActivityModel` - Activity calculations and filtering
- `AvatarModel` - Avatar creation and XP/level logic
- `GoalModel` - Goal computation and status calculation
- `StreakModel` - Streak calculation logic
- `RunnerModel` - Runner business logic

#### Services
- `AchievementService` - Achievement unlocking and progress tracking
- `FriendsService` - Friend relationship validation and normalization

#### UI/Domain Models
- `GameState` - Aggregated game state for AI message generation
- `ChallengeUI` - UI-friendly challenge representation
- `UserStats` - User statistics aggregation
- `AchievementProgress` - Achievement progress tracking

#### Enums
- `ActivitySource`, `GoalStatus`, `AvatarMood`, `ChallengeStatus`, `ChallengeType`

### Data Layer

#### Repositories
- `ActivityRepository`, `AvatarRepository`, `ChallengeRepository`, `FriendsRepository`, `GoalRepository`, `RunnerRepository`, `StreakRepository`, `AchievementRepository`
- Repositories coordinate between domain models and DAOs

#### DAOs (Data Access Objects)
- Interfaces: `IActivityDao`, `IAvatarDao`, `IChallengeDao`, `IFriendsDao`, `IGoalDao`, `IRunnerDao`, `IStreakDao`, `IAchievementDao`
- DAOs handle direct database access

#### Data Services
- `UserAuthService` - User authentication and session management
- `GroqService` - AI message generation
- `PasswordHasher` - Password hashing and verification

---

## Key Architectural Patterns

1. **Layered Architecture**: Clear separation between UI, Domain, and Data layers
2. **Repository Pattern**: Repositories abstract data access and coordinate with domain models
3. **DAO Pattern**: DAOs provide a clean interface for database operations
4. **Domain Models**: Business logic encapsulated in model classes
5. **MVVM Pattern**: ViewModels manage UI state and coordinate with repositories
6. **Dependency Injection**: ViewModels and repositories receive dependencies via constructor

## ERD Diagram

```mermaid
erDiagram
    RUNNER {
        text id PK
        text display_name
        bigint strava_athlete_id
        double weekly_goal_km
        text password_hash
        text password_salt
    }
    
    AVATAR {
        text user_id PK,FK
        int level
        int xp
        real happiness
        text mood
        timestamptz last_updated
        int avatar_number
        int energy
    }
    
    RUN_ACTIVITY {
        text id PK
        text user_id FK
        text source
        timestamptz start_time_utc
        double distance_km
        int moving_time_min
    }
    
    WEEKLY_GOAL {
        text user_id PK,FK
        date week_start PK
        double target_km
        double completed_km
        text status
    }
    
    STREAK {
        text user_id PK,FK
        int current_days
        int longest_days
        date last_run_date
    }
    
    FRIENDSHIP {
        text user_id_a PK,FK
        text user_id_b PK,FK
    }
    
    CHALLENGE {
        text id PK
        text challenger_id FK
        text challenged_id FK
        text challenge_type
        double target_value
        double challenger_progress
        double challenged_progress
        text status
        text winner_id FK
        timestamptz created_at
        timestamptz start_date
        timestamptz end_date
        int duration_days
        text challenger_name
        text challenged_name
        int challenger_avatar
        int challenged_avatar
    }

    RUNNER ||--|| AVATAR : "has"
    RUNNER ||--|| STREAK : "has"
    RUNNER ||--o{ RUN_ACTIVITY : "logs"
    RUNNER ||--o{ WEEKLY_GOAL : "sets"
    RUNNER ||--o{ FRIENDSHIP : "participates as A"
    RUNNER ||--o{ FRIENDSHIP : "participates as B"
    RUNNER ||--o{ CHALLENGE : "creates as challenger"
    RUNNER ||--o{ CHALLENGE : "receives as challenged"
    RUNNER |o--o{ CHALLENGE : "wins"
  ```

# 5. Grading Instructions
Note: if trying to test with your own strava account, you will not be able to login, since our Strava API registration only has one active account allowed, and we already registered one user when testing the app. However, we showed you the strava features during our demo, and we have the ability for user's to add runs manually. Both activity sources are handled in the app. I.e non-strava users can challenge strava users. 

