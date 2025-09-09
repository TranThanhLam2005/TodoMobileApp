package hackathon.naver.presentation.onboarding


import androidx.annotation.DrawableRes
import hackathon.naver.R

sealed class OnboardingModel (
    @DrawableRes val painter: Int,
    val title: String,
    val description: String
) {
    data object FirstPages: OnboardingModel(
        painter = R.drawable.onboarding1,
        title = "Welcome to Your Smart Study Buddy",
        description = "Life as a student is busy—classes, group work, part-time jobs, and everything in between. We’ll help you organize it all in one place."
    )
    data object SecondPages: OnboardingModel(
        painter = R.drawable.onboarding2,
        title = "No Extra Work Needed",
        description = "Forget complicated planners. Just start a session—we’ll track your study time automatically."
    )
    data object ThirdPages: OnboardingModel(
        painter = R.drawable.onboarding3,
        title = "Stay on Track with Tasks",
        description = "Turn assignments into focus sessions. Link your study time to real tasks, so you’ll always know what you’re working on—and how close you are to finishing."
    )
    data object FourthPages: OnboardingModel(
        painter = R.drawable.onboarding4,
        title = "Smarter Insights for You",
        description = "See where your time really goes: hours on classes, projects, or even downtime. Get adaptive feedback and tips to balance your routine."
    )
}