package com.example.demo_3.features.result.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.demo_3.core.domain.model.*
import com.example.demo_3.core.domain.util.BmiClassifier
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    onBack: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val category = viewModel.getCategory()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Result", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // BMI 仪表盘
            BmiGauge(
                bmi = state.bmi,
                age = state.age,
                gender = state.gender,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            )

            // BMI 数值
            Text(
                text = String.format(Locale.US, "%.1f", state.bmi),
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF333333)
            )

            // 类型展示 (带问号点击或直接显示新用户对照表)
            Card(
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .clickable { if (!state.isNewUser) viewModel.toggleInfoDialog() },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.label,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = category.color
                    )
                    if (!state.isNewUser) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // 动态描述
            Text(
                text = viewModel.getResultDescription(),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (state.isNewUser) {
                // 新用户：直接显示对照表
                Text(
                    if (state.age >= 21) "BMI Table" else "BMI Table for teenagers",
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                BmiTable(age = state.age, gender = state.gender)
            } else {
                // 老用户：显示推荐 App
                if (state.recommendedApps.isNotEmpty()) {
                    Text(
                        "Recommendation for you",
                        modifier = Modifier.fillMaxWidth(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    state.recommendedApps.forEach { app ->
                        RecommendedAppItem(app)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    // 信息弹窗
    if (state.showInfoDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.toggleInfoDialog() },
            title = { Text(category.label) },
            text = { 
                Column {
                    Text(category.description)
                    Spacer(modifier = Modifier.height(16.dp))
                    BmiTable(age = state.age, gender = state.gender)
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.toggleInfoDialog() }) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
fun BmiTable(age: Int, gender: Gender) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF9F9F9), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        if (age >= 21) {
            AdultBmiCategory.entries.forEach { cat ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(cat.label, fontSize = 14.sp, color = cat.color)
                    Text(cat.rangeLabel, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            val t = BmiClassifier.getChildThresholds(age, gender)
            val list = listOf(
                "Underweight" to "< ${t.underweightMax}",
                "Normal" to "${t.underweightMax} - ${t.normalMax}",
                "Overweight" to "${t.normalMax} - ${t.overweightMax}",
                "Obese" to "≥ ${t.overweightMax}"
            )
            list.forEach { (label, range) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, fontSize = 14.sp)
                    Text(range, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun RecommendedAppItem(app: RecommendedApp) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBFB))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.LightGray, RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Health & Fitness", fontSize = 12.sp, color = Color.Gray)
            }
            Button(
                onClick = { /* Open Store */ },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("GET", fontSize = 12.sp)
            }
        }
    }
}
