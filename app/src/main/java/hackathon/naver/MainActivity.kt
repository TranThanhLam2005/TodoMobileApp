package hackathon.naver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import hackathon.naver.navigation.AppNavHost
import hackathon.naver.navigation.AppNavigationBar
import hackathon.naver.navigation.Navigation
import hackathon.naver.presentation.onboarding.OnboardingScreen
import hackathon.naver.presentation.onboarding.OnboardingUtils
import hackathon.naver.ui.theme.TemplateandroidTheme
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val onboardingUtils by lazy { OnboardingUtils(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            if(onboardingUtils.isOnboardingCompleted()){
                Navigation()
            } else{
                ShowOnboardingScreen()
            }
        }
    }

    @Composable
    fun ShowOnboardingScreen() {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        OnboardingScreen {
            onboardingUtils.setOnboardingCompleted()
            scope.launch {}
            setContent {
                Navigation()
            }
        }

    }
}


