package hackathon.naver.domain.model

data class User(
    val id: String = "",
    val email: String = "",
    val fullName: String = "",
    val mode: UserMode? = null
    )
enum class UserMode(val title: String, val description: String, val emoji: String) {
    STUDENT(
        title = "Student Mode",
        description = "Balance classes, study, and group projects.",
        emoji = "🎓"
    ),
    WORK(
        title = "Work Mode",
        description = "Stay productive from 9–5 with side projects included.",
        emoji = "💼"
    ),
    NIGHT_OWL(
        title = "Night Owl",
        description = "Boost focus and creativity during late-night hours.",
        emoji = "🦉"
    ),
    CUSTOM(
        title = "Custom Mode",
        description = "Build your own routine that matches your lifestyle.",
        emoji = "🎨"
    )
}