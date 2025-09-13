package hackathon.naver.domain.model

import com.google.firebase.firestore.PropertyName

data class Task(
    var id: String = "",
    var task: String = "",
    @get:PropertyName("isDone") @set:PropertyName("isDone")
    var isDone: Boolean = false
)