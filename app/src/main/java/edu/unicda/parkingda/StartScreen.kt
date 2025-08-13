package edu.unicda.parkingda

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.unicda.parkingda.ui.theme.bluepowder
import edu.unicda.parkingda.ui.theme.blueuni
import edu.unicda.parkingda.ui.theme.reduni

@Composable
fun StartScreen(
    onAdminClick: () -> Unit,
    onVisitorClick: () -> Unit
) {
    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(bluepowder)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally

        ) {
            // Logo de la universidad
            Image(
                painter = painterResource(id = R.drawable.logo_unicda),
                contentDescription = "Logo UNICDA",
                modifier = Modifier
                    .size(180.dp)
                    .padding(bottom = 32.dp)
            )
            // Título
            Text(
                text = "Sistema de Parqueo UNICDA",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = reduni,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            // Botón Personal Administrativo
            Button(
                onClick = onAdminClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(blueuni),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text("Personal Administrativo", fontSize = 18.sp, color = Color.White)
            }
            // Botón Visitantes/Estudiantes
            Button(
                onClick = onVisitorClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Visitantes / Estudiantes", fontSize = 18.sp, color = Color.White)
            }

        }

    }

}

@Preview(showBackground = true, name = "Start Screen Preview")
@Composable
fun PreviewStartScreen() {
    StartScreen(onAdminClick = {}, onVisitorClick = {})
}