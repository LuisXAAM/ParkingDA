package edu.unicda.parkingda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.unicda.parkingda.ui.theme.ParkingDATheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.ExperimentalMaterial3Api

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParkingDATheme {
                val navController = rememberNavController()
                // Instancia compartida del ViewModel
                val parqueoViewModel: ParqueoViewModel = viewModel()
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.Start
                ) {
                    composable(NavRoutes.Start) {
                        StartScreen(
                            onAdminClick = { navController.navigate(NavRoutes.Admin) },
                            onVisitorClick = { navController.navigate(NavRoutes.Visitor) }
                        )
                    }
                    composable(NavRoutes.Admin) {
                        AdminScreen(
                            onBack = { navController.popBackStack() },
                            viewModel = parqueoViewModel
                        )
                    }
                    composable(NavRoutes.Visitor) {
                        VisitorScreen(
                            onBack = { navController.popBackStack() },
                            viewModel = parqueoViewModel
                        )
                    }
                }
            }
        }
    }
}

