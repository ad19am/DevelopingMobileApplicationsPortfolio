# Programming Portfolio - Student Application


*Please complete this document to confirm the work that has been done. You will also add your reflective report in the space provided*

Please replace ${\color{green}-- todo}$ with ${\color{blue}-- completed}$ once done.

Include an appropriate screenshot from your application to confirm completion. Screenshots should be added to 
the /images folder in the top-level repo.

PLEASE COMMIT TO THE MAIN BRANCH

---

### Student Application ###
(Please note that all these screens are not required - please add/remove as applicable)

| **Application Screen 1 ${\color{blue}-- completed}$** | **Application Screen 2 ${\color{blue}-- completed}$** | **Application Screen 3 ${\color{blue}-- completed}$** |
|:-----------------------------------------------------:|:-----------------------------------------------------:|:-----------------------------------------------------:|
|      ![application part 1](./images/Screen1.png)      |      ![application part 2](./images/Screen2.png)      |      ![application part 3](./images/Screen3.png)      |


| **Application Screen 4 ${\color{blue}-- completed}$** | **Application Screen 5 ${\color{blue}-- completed}$** | **Application Screen 6 ${\color{blue}-- completed}$** |
|:-----------------------------------------------------:|:-----------------------------------------------------:|:-----------------------------------------------------:|
|      ![application part 4](./images/Screen6.png)      |      ![application part 5](./images/Screen4.png)      |      ![application part 6](./images/Screen5.png)      |


---

# REFLECTIVE REPORT

## Introduction ##
This report reflects on the implementation of a multiple choice quiz application for Android that lets users self-test across four computing topics; Activity & Intent, Jetpack Compose, Kotlin, and ViewModel & Room. The questions are bundled with the application as JSON assets.

The implementation consists of the Minimum requirements (topic list, ten question quiz and restart summary) and extension one (per question colour coded breakdown with correct answer reveal for incorrect responses). As well as extension two (Room history with filtering), however this was scoped out of this report's implementation due to development constraints in order to prioritise the quality of the implementation and reflection.

The structure of this report consists of the architectural decisions taken, the Activity Lifecycle behaviour observed during testing, considerations relevant to running on resource constrained devices, and a critical reflection on what could be achieved with more allocated development time.

## Architectural Overview ##
The student application uses one Activity (MainActivity.kt) which delegates to a Compose NavHost. This is the modern Android recommended pattern (Android Developers,2024), and removes the complexity of multi-activity transitions, back stack management across activity boundaries, and the IPC overhead of starting new components.

Each screen has a Composable (View), backed by a ViewModel, reading from a single shared QuestionRepository (data layer). The composables describe what the UI looks like for a given state, and the ViewModels decide how state transitions take place. Furthermore, the repository owns where the data is derived from.

Moreover, each ViewModel exposes a single StateFlow<UiState> that the composable observes via collectAsStateWithLifecycle. The withLifecycle part is particularly significant as Flow collection pauses when the screen is not in the foreground. Which has both correctness and battery implications revisited in the lifecycle section.

The repository is instantiated inside each ViewModel using the Application context. A larger codebase would benefit from a dependency injection framework like Hilt, but for four screens and one repository, manual instantiation is easier to read and does not introduce a code generation phase that would slow incremental builds.

The topics are derived from filenames in assets/. Each JSON file is one topic; the filename without extension becomes the display name. Questions inside the JSON are parsed by kotlinx.serialization into the supplied Question and QuestionList models.

Quiz results are held in a process scoped singleton (QuizResultsHolder) which bridges the Quiz screen and the Summary screen because passing a list of answers through navigation arguments would require serialising the entire question payload on every navigation. This decision means the data does not need to outlive the process as a result.

## Declarative User Interface ##
Jetpack Compose is declarative, this means the developer describes what the UI should look like for the current state and the framework interprets what to draw. The outgoing View system was imperative as it held references to widgets and pushed updates into them.

Recomposition is when a piece of state a composable reads changes, that composable reexecutes. The framework updates the screen efficiently. Because of this, it is vital to understand what triggers recomposition in order to write Compose UI.

Inside a composable, remember { mutableStateOf() } holds a value across recompositions but loses it on configuration change. rememberSaveable {} also survives configuration changes by saving into the same bundle the system uses for instance state.

On the topics list and the answers breakdown LazyColumn composes only the items currently visible on screen. With four topics or ten breakdown cards it's not necessary, but it is good practice as lists grow. This means composing fewer items uses less memory and less CPU. The key = {} parameter is also significant as it gives each row a stable identity which lets Compose track items correctly when they move or are removed.

This is apparent on the Quiz screen, the user's in progress answer selection is held in rememberSaveable(question.questionText) { mutableStateOf<Int?>(null) }. The question.questionText key means the state is reset when the question changes. Because of this, advancing to the next question automatically clears the previous selection, and rotation preserves a mid-question selection.

## Activity Lifecycle Observations ##
There are three layers of state survival in Android. Recomposition, configuration change (full Activity recreate but ViewModel instances survive), and process death (entire app process is killed and later revived) whereby only SavedStateHandle and persisted storage survive. A robust app architecture handles all three.

The observations made during testing are as follows; during the quiz, on question 6 of 10 with an answer already selected, rotating the emulator device from portrait to landscape, the screen rebuilt but the ViewModel was preserved as a result the question stayed on 6. The selection stayed highlighted and no reload spinner appeared. The same test was conducted on the topics screen in which the already loaded list of four topics stays put and no second trip to assets/.

![Topics screen pre-redesign](./images/Screen4.png)
*Figure 1: Topics list during early development, before the teal and amber theme and
card redesign commits. Test used to verify rotation behaviour.*

![Quiz mid question with selection on rotation](./images/Screen5.png)
*Figure 2: A mid question screen with the user's selection highlighted.
Rotating the device from this state preserved both the question index and
the answer selection; ViewModel survived configuration change and
`rememberSaveable` retained the in progress selection.*

The ViewModel survived due to it being held by the ViewModelStoreOwner. For Compose Navigation, that is the navigation back stack entry. The Activity dies and is rebuilt; the back stack entry persists across the rebuild and the ViewModel inside it persists too.

A simpler but less effective approach is if the quiz state had been held in a remember { mutableStateOf(0) } for currentIndex the rotation would have reset the user back to question 1. This validates why ViewModels exist. 

Despite this, even with a ViewModel, an app can lose state. The operating system (OS) can kill the entire process to reclaim memory when the user is in another app. When the user returns, the system rebuilds the Activity and the ViewModel from the beginning this means the ViewModel's memory state is gone. SavedStateHandle is the layer that survives this because it persists into the same bundle as onSaveInstanceState.

This is demonstrated in this report as QuizViewModel stores the current question index in SavedStateHandle["currentIndex"] on every answer submission. On reload, it restores from there. Which means a mid-quiz process death does not revert the user back to question 1.

The loaded list of questions and the list of answers so far were excluded from the SavedStateHandle. This is because, questions can be reloaded from assets/ easily. The answers so far could in principle be saved, however the bundle has a size limit and full question payloads inside a list could approach that on longer quizzes. A production app would persist answers to a database instead.

When the quiz completes and the user navigates to the summary, the navigation call is navController.navigate(Routes.SUMMARY) { popUpTo(Routes.TOPICS) { inclusive = false } }. This transfers the completed quiz entry off the back stack so the device's Back button from the summary screen returns to topic selection, not back into a completed quiz. In absence of this, the back behaviour and quiz state is in an undefined post completion state.

The lifecycle aware variant pauses Flow collection when the lifecycle drops below STARTED. For instance, when the screen is in the background. This avoids spending CPU cycles on UI updates the user cannot see, and is a small but real example of lifecycle driven optimisation.

## Resource Constrained Devices ##
JSON files are read with bufferedReader().use { it.readText() } so the input stream closes even on exception. The entire file is held in memory while being parsed, which for these question files is only a few kilobytes. For larger payloads, streaming parsing via Json.decodeFromStream() would be more appropriate. LazyColumn keeps the on screen composables proportional to the viewport, not to the total list size, which is more important on greater lists than this app currently has.

In view of battery consumption, the app makes no network calls and runs no background services. Battery cost is reduced to display, CPU during composition, and Flow collection. The lifecycle aware Flow collection is a small contribution here as UI work stops when the user is elsewhere on the device.

The application's only persistent storage is the APK itself and the SharedPreferences/SavedStateHandle bundle. No history is kept, this was deliberately chosen, as discussed in the architecture section. A history feature, which extension two consists of, would require a clear structure for how the database grows as an unbounded user attempt log would eventually consume more storage than is reasonable for a educational tool. As a result, a production version of the application would either cap attempts or require a clear history button.

LazyColumn's items(, key = { it.fileName }) and items(, key = { it.question.questionText }) give each row a stable identity which means Compose can skip recomposing rows that haven't changed. A common Compose performance trap is reading from large mutable state at the top of a Composable scope, this causes the entire screen to recompose on each change. The ViewModels implemented expose a single StateFlow that the screen reads at the top but the heavy work such as list rendering is inside a separate composable.

Zero network use is a positive on a resource constrained devices as it means no radio wake ups, failed connection retries and works on airplane settings. It is also a purposeful limitation: questions cannot be updated without an app release. A production version would likely sync from a remote source via WiFi, cache locally to Room and degrade offline.

Using the Compose Bill of Materials (BOM) allows developers to pull a single coordinated set of Compose library versions which avoids the kind of version mismatch bugs that bloat APK size and slow build times. By keeping the dependency surface minimal for instance; excluding Hilt it saves a few hundred KB of APK and shorter cold boot times.

## Critical Reflection ##
The Room extension was left out of this report's scope due to development constraints but is conceptually straightforward. It would require several variables such as: an Entity per attempt and per answered question, a Dao with insert and query methods returning Flow<List<>> for reactive updates, a TypeConverter for the LocalDateTime of each attempt, and an AppDatabase via Room.databaseBuilder(). The History list would be another LazyColumn of attempts; the History detail would reuse the existing summary breakdown composable, demonstrating composable reusability.

There were no unit or instrumented tests were written within the development budget. A production version would have unit tests on the QuestionRepository parsing logic, on the QuizViewModel state transitions, and an instrumented test for the end to end flow.

In order to make the application accessible many features could be included like content descriptions which are not present on the topic icons as well as the colour coded summary cards rely on colour alone to convey correctness. This is fine for sighted users, on the other hand problematic for colour blind users. A production version would add an icon alongside the colour and potentially a colour blind scheme mode as well as ensuring all interactive elements have Modifier.semantics or content descriptions.

The current theme deliberately disables dynamicColor because the teal and amber scheme carries semantic meaning, for example the progress bars. A user facing settings screen could let the user toggle this back on if they preferred the device's light/dark settings.

The current error handling shows the underlying exception message via Toast or a screen label. A production application would map exceptions to user friendly messages and offer a retry action.

During development there were many observations made, the rotation test particularly allowed me to establish why ViewModels exist and the role they play. Another instance which provided greater technical understanding was the difference between remember and rememberSaveable. This is because, the difference felt subtle until rotation was tested and physical observation presented the use in a better fashion. To improve the implementation of the application, the ROOM database and history feature of extension two could be added to enhance the app further.

In the implementation phase of this report, the use of AI allowed the development to be more efficient. Specifically the AI assistant (Anthropic's Claude) contributed by aiding in development error explanations, assistance during debugging and explaining technical factors further.

## Conclusion ##
Overall, the implementation of the student application's minimum and extension one were delivered effectively; a four topic quiz with one question per screen flow, a score and restart summary along with colour coded breakdown, UI improvements and application colour scheme. For future work, completing extension two would allow for a greater application and UI. The most significant feature explored in the development of the student app is how Android's lifecycle is structured in layers and not a single mechanism. Each layer; recomposition, configuration change, and process death requires separate handling.

Building and reflecting on this application has given me concrete experience in evaluating mobile development techniques against drawbacks imposed by the platform, in handling complex layered software behaviour that resource constrained devices force a developer to confront and apply software engineering approaches to a real android delivery within a fixed time constraint. 

## References ##
Android Developers (2024a) Guide to app architecture. Available at:
https://developer.android.com/topic/architecture (Accessed: 14 May 2026).

Android Developers (2024b) Lifecycle of composables. Available at:
https://developer.android.com/develop/ui/compose/lifecycle (Accessed: 14 May 2026).

Android Developers (2024e) ViewModel overview. Available at:
https://developer.android.com/topic/libraries/architecture/viewmodel (Accessed: 14 May 2026).


(As a guide, Indicative Content - lifecycle, activity, declarative UI (Compose), LazyLists, Serialization, ROOM, Recomposition, Orientation Changes, ViewModel, Design Patterns - please add to this list as appropriate 🙂 )

Please format with appropriate markdown syntax - the choice of how to present it is up to you, suggestions are; long report, by feature, as a diary, by reference to commit points.

Code snippets and screenshots are encouraged to support your explanation

Remember to include how AI has supported your development and understanding if applicable

Please limit the wordcount to a maximum of 3000 words

Include a bibliography if appropriate - this is excluded from a word count
