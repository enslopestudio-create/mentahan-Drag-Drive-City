package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AsphaltDark
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboAmber

@Composable
fun CreditsScreen(
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltDark)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("credits_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TurboAmber)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "CREDITS — DRAG DRIVE CITY",
                style = MaterialTheme.typography.headlineMedium,
                color = TurboAmber
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Studio Header & Logo
            Image(
                painter = painterResource(R.drawable.logo_enslope),
                contentDescription = "Enslope Studio Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.onBackground)
                    .padding(6.dp)
            )
            Text(
                text = "by\nenslope studio",
                style = MaterialTheme.typography.titleLarge,
                color = TurboAmber,
                textAlign = TextAlign.Center
            )

            // Core Team Card
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CarbonPanel)
                    .border(1.dp, CarbonBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CreditLine("executive producer & 3D artist & programer", "akhmad fathani")
                CreditLine("sound producer & ui/ux", "nabil zaydan")
                CreditLine("admin server", "aska abbdillah")
                CreditLine("admin support", "M.zainoor ridho")
                CreditLine("server cheker", "hamish")
                CreditLine("beta tester", "azzam, zakki, salim, dika")
            }

            // Tech & Tools Section
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CarbonPanel)
                    .border(1.dp, CarbonBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CreditLine("the programming language that is used", "kotlin")
                CreditLine("kotlin framework compiler", "EGE (enslope game enggine ) IDE")
                CreditLine("sound effects created using", "Audacity and FL Studio and suno ai")
                CreditLine("colab for", "panthera games")
                CreditLine("thanks for", "audacity, suno, panthera game, EGE, FL studio")
            }

            // Partner & Tool Logos Row
            Text(
                text = "POWERED BY & SPECIAL THANKS",
                style = MaterialTheme.typography.labelLarge,
                color = NitroCyan
            )
            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LogoBadge(R.drawable.logo_enslope, "Enslope Studio")
                LogoBadge(R.drawable.logo_ege, "EGE IDE")
                LogoBadge(R.drawable.logo_panthera, "Panthera Games")
                LogoBadge(R.drawable.logo_audacity, "Audacity")
                LogoBadge(R.drawable.logo_fl_studio, "FL Studio")
                LogoBadge(R.drawable.logo_suno, "Suno AI")
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "thank you for playing this game",
                style = MaterialTheme.typography.headlineMedium,
                color = TurboAmber,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CreditLine(role: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = role, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LogoBadge(resId: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CarbonPanel)
            .border(1.dp, CarbonBorder, RoundedCornerShape(14.dp))
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AsphaltDark),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(resId),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
