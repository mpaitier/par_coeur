package com.mpaitier.parcoeur.core.di

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.core.content.edit
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.storage.FirebaseStorage
import com.mpaitier.parcoeur.BuildConfig
import com.mpaitier.parcoeur.core.firebase.FirestoreListStore
import com.mpaitier.parcoeur.core.session.FirebaseUserSession
import com.mpaitier.parcoeur.core.session.UserSession
import com.mpaitier.parcoeur.core.storage.FloatingButtonsStore
import com.mpaitier.parcoeur.core.storage.SharedPreferencesListStore
import com.mpaitier.parcoeur.features.account.data.datasources.FirestoreProfileDataSource
import com.mpaitier.parcoeur.features.account.data.datasources.FirestoreSchoolDataSource
import com.mpaitier.parcoeur.features.account.data.datasources.UserDataDataSource
import com.mpaitier.parcoeur.features.account.data.repositories.ProfileRepositoryImpl
import com.mpaitier.parcoeur.features.account.data.repositories.SchoolRepositoryImpl
import com.mpaitier.parcoeur.features.account.data.repositories.UserDataRepositoryImpl
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import com.mpaitier.parcoeur.features.account.domain.repositories.SchoolRepository
import com.mpaitier.parcoeur.features.account.domain.repositories.UserDataRepository
import com.mpaitier.parcoeur.features.auth.data.datasources.FirebaseAuthDataSource
import com.mpaitier.parcoeur.features.auth.data.repositories.AuthRepositoryImpl
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository
import com.mpaitier.parcoeur.features.backup.data.repositories.BackupRepositoryImpl
import com.mpaitier.parcoeur.features.backup.domain.repositories.BackupRepository
import com.mpaitier.parcoeur.features.backup.domain.usecases.BuildBackupUseCase
import com.mpaitier.parcoeur.features.backup.domain.usecases.ExportBackupUseCase
import com.mpaitier.parcoeur.features.backup.domain.usecases.ImportBackupUseCase
import com.mpaitier.parcoeur.features.changelog.data.repositories.AssetChangelogRepository
import com.mpaitier.parcoeur.features.changelog.data.repositories.NewsAnnouncementRepositoryImpl
import com.mpaitier.parcoeur.features.changelog.domain.repositories.ChangelogRepository
import com.mpaitier.parcoeur.features.changelog.domain.repositories.NewsAnnouncementRepository
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.data.repositories.FoldedTeacherGroupsRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.chapter.domain.repositories.FoldedTeacherGroupsRepository
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.color.data.repositories.RecentColorRepositoryImpl
import com.mpaitier.parcoeur.features.color.domain.repositories.RecentColorRepository
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetDeadlineDetailsUseCase
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetUpcomingRemindersUseCase
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionWithProgressDataSource
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionTextModel
import com.mpaitier.parcoeur.features.definition.data.models.ProgressModel
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.feedback.data.models.FeedbackModel
import com.mpaitier.parcoeur.features.feedback.data.repositories.FeedbackRepositoryImpl
import com.mpaitier.parcoeur.features.feedback.domain.entities.DeviceInfo
import com.mpaitier.parcoeur.features.feedback.domain.repositories.FeedbackRepository
import com.mpaitier.parcoeur.features.flashcard.data.datasources.FlashcardWithProgressDataSource
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardProgressModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardSortModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardTextModel
import com.mpaitier.parcoeur.features.flashcard.data.repositories.FlashcardRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.data.repositories.FlashcardSortRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardSortRepository
import com.mpaitier.parcoeur.features.image.data.datasources.FirestoreImageUsageDataSource
import com.mpaitier.parcoeur.features.image.data.datasources.ImageCompressor
import com.mpaitier.parcoeur.features.image.data.datasources.StorageImageDataSource
import com.mpaitier.parcoeur.features.image.data.repositories.ImageRepositoryImpl
import com.mpaitier.parcoeur.features.image.data.repositories.ImageUsageRepositoryImpl
import com.mpaitier.parcoeur.features.image.data.sync.ImageCleanup
import com.mpaitier.parcoeur.features.image.data.sync.ImageCleanupDatesImpl
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageRepository
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageUsageRepository
import com.mpaitier.parcoeur.features.image.domain.usecases.CleanUpImagesUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.ObserveImageQuotaUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.PrepareImagesUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.ReleaseImagesUseCase
import com.mpaitier.parcoeur.features.library.data.datasources.LibraryDataSource
import com.mpaitier.parcoeur.features.library.data.models.FollowModel
import com.mpaitier.parcoeur.features.library.data.models.LibraryEntryModel
import com.mpaitier.parcoeur.features.library.data.repositories.FollowRepositoryImpl
import com.mpaitier.parcoeur.features.library.data.repositories.LibraryRepositoryImpl
import com.mpaitier.parcoeur.features.library.data.sync.LibrarySync
import com.mpaitier.parcoeur.features.library.domain.repositories.FollowRepository
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import com.mpaitier.parcoeur.features.moderation.data.datasources.FirestoreTermsDataSource
import com.mpaitier.parcoeur.features.moderation.data.models.BlockModel
import com.mpaitier.parcoeur.features.moderation.data.models.ReportModel
import com.mpaitier.parcoeur.features.moderation.data.repositories.BlockRepositoryImpl
import com.mpaitier.parcoeur.features.moderation.data.repositories.ReportRepositoryImpl
import com.mpaitier.parcoeur.features.moderation.data.repositories.TermsRepositoryImpl
import com.mpaitier.parcoeur.features.moderation.domain.repositories.BlockRepository
import com.mpaitier.parcoeur.features.moderation.domain.repositories.ReportRepository
import com.mpaitier.parcoeur.features.moderation.domain.repositories.TermsRepository
import com.mpaitier.parcoeur.features.network.data.repositories.AndroidNetworkRepository
import com.mpaitier.parcoeur.features.network.domain.repositories.NetworkRepository
import com.mpaitier.parcoeur.features.network.domain.usecases.ObserveNetworkUseCase
import com.mpaitier.parcoeur.features.settings.data.models.SettingsModel
import com.mpaitier.parcoeur.features.settings.data.repositories.SettingsRepositoryImpl
import com.mpaitier.parcoeur.features.settings.domain.repositories.SettingsRepository
import com.mpaitier.parcoeur.features.transfer.data.repositories.TransferRepositoryImpl
import com.mpaitier.parcoeur.features.transfer.domain.repositories.TransferRepository
import com.mpaitier.parcoeur.features.update.data.repositories.AppVersionRepositoryImpl
import com.mpaitier.parcoeur.features.update.domain.repositories.AppVersionRepository
import com.mpaitier.parcoeur.features.year.data.models.YearModel
import com.mpaitier.parcoeur.features.year.data.repositories.LastPlaceRepositoryImpl
import com.mpaitier.parcoeur.features.year.data.repositories.YearRepositoryImpl
import com.mpaitier.parcoeur.features.year.domain.repositories.LastPlaceRepository
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import com.mpaitier.parcoeur.features.year.domain.usecases.DeleteYearUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.serializer

// Manual dependency injection: one instance of each repository for the whole app.
// Courses, chapters, definitions, flashcards and deadlines are in Firestore, one document
// per item, owned by the signed-in user. The images sent from the phone are files in
// Firebase Storage. Settings and recent colors belong to the phone and stay in SharedPreferences.
object AppContainer {
    private const val PREFERENCES_NAME = "par_coeur_data"

    // Keys where the alpha saved the data now in Firestore
    private val ALPHA_DATA_KEYS = listOf("courses", "chapters", "definitions", "deadlines")

    // Firestore collections: one document per item, with the id of its owner
    private const val COURSES = "courses"
    private const val CHAPTERS = "chapters"
    private const val DEFINITIONS = "definitions"
    private const val PROGRESS = "progress"
    private const val FLASHCARDS = "flashcards"
    private const val FLASHCARD_PROGRESS = "flashcardProgress"
    private const val DEADLINES = "deadlines"
    private const val YEARS = "years"

    // Shared items, readable by every signed-in user
    private const val LIBRARY = "library"

    // One profile per user, whose document id is the user id
    private const val USERS = "users"

    // Reserved usernames, one document per username holding the id of its owner
    private const val USERNAMES = "usernames"
    private const val SCHOOLS = "schools"

    // Library items and users reported, reviewed from the Firebase console
    private const val REPORTS = "reports"

    // Authors each user blocked, private like the deadlines
    private const val BLOCKS = "blocks"

    // Users each user follows, private like the blocks
    private const val FOLLOWS = "follows"

    // Bug reports and ideas sent from the settings, read in the console
    private const val FEEDBACK = "feedback"

    // Settings of the whole app written by hand in the console: config/app
    // tells the last version published and the oldest one still allowed
    private const val CONFIG = "config"

    // Offline, a Storage call gives up after this time instead of retrying for minutes
    private const val STORAGE_RETRY_MS = 15_000L

    private lateinit var preferences: SharedPreferences

    // The application context lives as long as the process: keeping it here leaks nothing
    @SuppressLint("StaticFieldLeak")
    private lateinit var appContext: Context

    // Keeps the Firestore listeners running as long as the app process lives
    private val dataScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Called once by ParCoeurApplication, before any screen is shown
    fun init(context: Context) {
        appContext = context.applicationContext
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        // The beta starts from scratch: the data of the alpha is not migrated
        preferences.edit { ALPHA_DATA_KEYS.forEach { remove(it) } }
        dataScope.launch { librarySync.run() }
        dataScope.launch { imageCleanup.run() }
    }

    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance().apply {
            // Everything stays readable offline: the cache is never trimmed.
            // Must be set before the first read or write.
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                        .build()
                )
                .build()
        }
    }

    private val userSession: UserSession by lazy { FirebaseUserSession(FirebaseAuth.getInstance()) }

    private val storage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance().apply {
            maxUploadRetryTimeMillis = STORAGE_RETRY_MS
            maxDownloadRetryTimeMillis = STORAGE_RETRY_MS
            maxOperationRetryTimeMillis = STORAGE_RETRY_MS
        }
    }

    private val storageImageDataSource by lazy { StorageImageDataSource(storage = { storage }, session = userSession) }

    private fun <T> firestoreStore(collection: String, serializer: KSerializer<T>, idOf: (T) -> String) =
        FirestoreListStore(
            collection = firestore.collection(collection),
            serializer = serializer,
            idOf = idOf,
            session = userSession,
            scope = dataScope
        )

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(FirebaseAuthDataSource(FirebaseAuth.getInstance()))
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(
            FirestoreProfileDataSource(
                firestore = firestore,
                usersCollection = USERS,
                usernamesCollection = USERNAMES,
                session = userSession
            )
        )
    }

    // Version of the terms of use accepted, a field of the profile document
    val termsRepository: TermsRepository by lazy {
        TermsRepositoryImpl(
            FirestoreTermsDataSource(firestore = firestore, usersCollection = USERS, session = userSession)
        )
    }

    val reportRepository: ReportRepository by lazy {
        ReportRepositoryImpl(firestoreStore(REPORTS, ReportModel.serializer()) { it.id })
    }

    val blockRepository: BlockRepository by lazy {
        BlockRepositoryImpl(firestoreStore(BLOCKS, BlockModel.serializer()) { it.id })
    }

    val followRepository: FollowRepository by lazy {
        FollowRepositoryImpl(firestoreStore(FOLLOWS, FollowModel.serializer()) { it.id })
    }

    val appVersionRepository: AppVersionRepository by lazy { AppVersionRepositoryImpl(firestore, CONFIG) }

    val feedbackRepository: FeedbackRepository by lazy {
        FeedbackRepositoryImpl(firestoreStore(FEEDBACK, FeedbackModel.serializer()) { it.id })
    }

    // Sent with each feedback, to understand a bug
    val deviceInfo: DeviceInfo by lazy {
        DeviceInfo(
            appVersion = BuildConfig.VERSION_NAME,
            androidVersion = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            device = "${Build.MANUFACTURER} ${Build.MODEL}"
        )
    }

    val schoolRepository: SchoolRepository by lazy {
        SchoolRepositoryImpl(FirestoreSchoolDataSource(firestore.collection(SCHOOLS)))
    }

    val userDataRepository: UserDataRepository by lazy {
        UserDataRepositoryImpl(
            UserDataDataSource(
                firestore = firestore,
                session = userSession,
                ownedCollections = listOf(
                    COURSES,
                    CHAPTERS,
                    DEFINITIONS,
                    PROGRESS,
                    FLASHCARDS,
                    FLASHCARD_PROGRESS,
                    DEADLINES,
                    YEARS,
                    LIBRARY,
                    USERNAMES,
                    REPORTS,
                    BLOCKS,
                    FOLLOWS,
                    FEEDBACK
                ),
                usersCollection = USERS
            ),
            deleteImages = storageImageDataSource::deleteAll
        )
    }

    // The "local" data sources only know a ListStore: here it is backed by Firestore

    private val courseStore by lazy { firestoreStore(COURSES, CourseModel.serializer()) { it.id } }
    private val chapterStore by lazy { firestoreStore(CHAPTERS, ChapterModel.serializer()) { it.id } }
    private val definitionStore by lazy { firestoreStore(DEFINITIONS, DefinitionTextModel.serializer()) { it.id } }
    private val flashcardStore by lazy { firestoreStore(FLASHCARDS, FlashcardTextModel.serializer()) { it.id } }
    private val libraryStore by lazy { firestoreStore(LIBRARY, LibraryEntryModel.serializer()) { it.id } }

    val courseRepository: CourseRepository by lazy {
        CourseRepositoryImpl(CourseLocalDataSource(courseStore))
    }

    val chapterRepository: ChapterRepository by lazy {
        ChapterRepositoryImpl(ChapterLocalDataSource(chapterStore))
    }

    val definitionRepository: DefinitionRepository by lazy {
        DefinitionRepositoryImpl(
            DefinitionWithProgressDataSource(
                texts = definitionStore,
                progress = firestoreStore(PROGRESS, ProgressModel.serializer()) { it.definitionId }
            )
        )
    }

    val flashcardRepository: FlashcardRepository by lazy {
        FlashcardRepositoryImpl(
            FlashcardWithProgressDataSource(
                texts = flashcardStore,
                progress = firestoreStore(FLASHCARD_PROGRESS, FlashcardProgressModel.serializer()) { it.flashcardId }
            )
        )
    }

    val libraryRepository: LibraryRepository by lazy {
        LibraryRepositoryImpl(
            dataSource = LibraryDataSource(
                firestore = firestore,
                libraryCollection = LIBRARY,
                coursesCollection = COURSES,
                chaptersCollection = CHAPTERS,
                definitionsCollection = DEFINITIONS,
                flashcardsCollection = FLASHCARDS
            ),
            session = userSession
        )
    }

    private val librarySync: LibrarySync by lazy {
        LibrarySync(
            dataLoaded = combine(
                listOf(courseStore, chapterStore, definitionStore, flashcardStore, yearStore, libraryStore).map {
                    it.loaded
                }
            ) { flags -> flags.all { it } },
            courses = courseRepository.getCourses(),
            chapters = chapterRepository.getAllChapters(),
            definitions = definitionRepository.getAllDefinitions(),
            years = yearRepository.getYears(),
            flashcards = flashcardRepository.getAllFlashcards(),
            profile = profileRepository.profile,
            library = libraryStore
        )
    }

    val imageRepository: ImageRepository by lazy {
        ImageRepositoryImpl(ImageCompressor(appContext), storageImageDataSource)
    }

    // Images sent this week, two fields of the profile document
    val imageUsageRepository: ImageUsageRepository by lazy {
        ImageUsageRepositoryImpl(
            FirestoreImageUsageDataSource(firestore = firestore, usersCollection = USERS, session = userSession)
        )
    }

    private val imageCleanup: ImageCleanup by lazy {
        ImageCleanup(
            userId = userSession.userId,
            dataLoaded = combine(definitionStore.loaded, flashcardStore.loaded) { definitions, flashcards ->
                definitions && flashcards
            },
            definitions = definitionRepository.getAllDefinitions(),
            flashcards = flashcardRepository.getAllFlashcards(),
            cleanUp = CleanUpImagesUseCase(imageRepository),
            dates = ImageCleanupDatesImpl(preferences)
        )
    }

    private val deadlineStore by lazy { firestoreStore(DEADLINES, DeadlineModel.serializer()) { it.id } }

    val deadlineRepository: DeadlineRepository by lazy {
        DeadlineRepositoryImpl(DeadlineLocalDataSource(deadlineStore))
    }

    private val yearStore by lazy { firestoreStore(YEARS, YearModel.serializer()) { it.id } }

    val yearRepository: YearRepository by lazy { YearRepositoryImpl(yearStore) }

    // Each phone opens on the period it was left on
    val lastPlaceRepository: LastPlaceRepository by lazy { LastPlaceRepositoryImpl(preferences) }

    val floatingButtonsStore: FloatingButtonsStore by lazy { FloatingButtonsStore(preferences) }

    val recentColorRepository: RecentColorRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "recent_colors",
            serializer = Int.serializer()
        )
        RecentColorRepositoryImpl(store)
    }

    // Teacher groups folded in the chapters of each course, on this phone
    val foldedTeacherGroupsRepository: FoldedTeacherGroupsRepository by lazy {
        FoldedTeacherGroupsRepositoryImpl(preferences)
    }

    // Order of the flashcards in a chapter, the same for every chapter of this phone
    val flashcardSortRepository: FlashcardSortRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "flashcard_sort",
            serializer = FlashcardSortModel.serializer()
        )
        FlashcardSortRepositoryImpl(store)
    }

    val settingsRepository: SettingsRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "settings",
            serializer = SettingsModel.serializer()
        )
        SettingsRepositoryImpl(store)
    }

    // Use cases that depend on several repositories

    fun getUpcomingRemindersUseCase(): GetUpcomingRemindersUseCase = GetUpcomingRemindersUseCase(
        GetDeadlineDetailsUseCase(
            deadlineRepository = deadlineRepository,
            courseRepository = courseRepository,
            chapterRepository = chapterRepository
        ),
        settingsRepository = settingsRepository
    )

    fun observeImageQuotaUseCase(): ObserveImageQuotaUseCase =
        ObserveImageQuotaUseCase(definitionRepository, flashcardRepository, imageUsageRepository)

    fun prepareImagesUseCase(): PrepareImagesUseCase =
        PrepareImagesUseCase(imageRepository, imageUsageRepository, observeImageQuotaUseCase())

    fun releaseImagesUseCase(): ReleaseImagesUseCase = ReleaseImagesUseCase(imageRepository)

    val backupRepository: BackupRepository by lazy { BackupRepositoryImpl(appContext) }

    // The CHANGELOG.md copied into the app, for the "Nouveautés" tab
    val changelogRepository: ChangelogRepository by lazy { AssetChangelogRepository(appContext) }

    // Whether the window pointing to the news was shown for this version
    val newsAnnouncementRepository: NewsAnnouncementRepository by lazy { NewsAnnouncementRepositoryImpl(preferences) }

    // Whether the phone can reach the internet, followed for the whole life of the app
    val networkRepository: NetworkRepository by lazy { AndroidNetworkRepository(appContext) }

    fun observeNetworkUseCase(): ObserveNetworkUseCase = ObserveNetworkUseCase(networkRepository)

    // Lists imported into a chapter and exported from a chapter or a course
    val transferRepository: TransferRepository by lazy { TransferRepositoryImpl(appContext) }

    fun exportBackupUseCase(): ExportBackupUseCase = ExportBackupUseCase(
        build = BuildBackupUseCase(
            dataLoaded = combine(
                listOf(courseStore, chapterStore, definitionStore, flashcardStore, yearStore, deadlineStore).map {
                    it.loaded
                }
            ) { flags -> flags.all { it } },
            years = yearRepository,
            courses = courseRepository,
            chapters = chapterRepository,
            definitions = definitionRepository,
            flashcards = flashcardRepository,
            deadlines = deadlineRepository,
            profile = profileRepository
        ),
        repository = backupRepository
    )

    fun importBackupUseCase(): ImportBackupUseCase = ImportBackupUseCase(
        years = yearRepository,
        courses = courseRepository,
        chapters = chapterRepository,
        definitions = definitionRepository,
        flashcards = flashcardRepository,
        deadlines = deadlineRepository,
        images = imageRepository,
        imageUsage = imageUsageRepository,
        observeImageQuota = observeImageQuotaUseCase()
    )

    fun deleteChapterUseCase(): DeleteChapterUseCase = DeleteChapterUseCase(
        chapterRepository = chapterRepository,
        definitionRepository = definitionRepository,
        deadlineRepository = deadlineRepository,
        flashcardRepository = flashcardRepository
    )

    fun deleteCourseUseCase(): DeleteCourseUseCase = DeleteCourseUseCase(
        courseRepository = courseRepository,
        chapterRepository = chapterRepository,
        deadlineRepository = deadlineRepository,
        deleteChapter = deleteChapterUseCase()
    )

    fun deleteYearUseCase(): DeleteYearUseCase = DeleteYearUseCase(
        repository = yearRepository,
        courseRepository = courseRepository,
        deleteCourse = deleteCourseUseCase(),
        lastPlaceRepository = lastPlaceRepository
    )
}
