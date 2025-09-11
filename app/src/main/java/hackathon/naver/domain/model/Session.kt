package hackathon.naver.domain.model

data class Session(
    val id: String = "",
    val session: String = "",
    val description: String = "",
    val tasks: List<Task> = emptyList()
)