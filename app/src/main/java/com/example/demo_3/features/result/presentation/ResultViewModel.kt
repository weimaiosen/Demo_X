package com.example.demo_3.features.result.presentation

import androidx.lifecycle.ViewModel
import com.example.demo_3.core.domain.model.*
import com.example.demo_3.core.domain.util.BmiCalculator
import com.example.demo_3.core.domain.util.BmiClassifier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject

data class RecommendedApp(
    val title: String,
    val icon: Int, // Res ID
    val genders: List<Gender>,
    val bmiTypes: List<String> = emptyList() // Empty means all
)

val RECOMMENDED_APPS = listOf(
    RecommendedApp("Weight Loss Workout", 0, listOf(Gender.MALE, Gender.FEMALE), listOf("Overweight", "Obese")),
    RecommendedApp("Muscle Building", 0, listOf(Gender.MALE), listOf("Underweight", "Normal")),
    RecommendedApp("Yoga for Health", 0, listOf(Gender.FEMALE), emptyList()),
    RecommendedApp("Healthy Eating", 0, listOf(Gender.MALE, Gender.FEMALE), emptyList())
)

data class ResultState(
    val bmi: Float = 0f,
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 170f,
    val weightKg: Float = 60f,
    val isNewUser: Boolean = false,
    val showInfoDialog: Boolean = false,
    val recommendedApps: List<RecommendedApp> = emptyList()
)

@HiltViewModel
class ResultViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(ResultState())
    val state = _state.asStateFlow()

    fun init(bmi: Float, age: Int, gender: Gender, heightCm: Float, weightKg: Float, isNewUser: Boolean) {
        val category = BmiClassifier.classify(bmi, age, gender)
        
        // 推荐逻辑：根据性别和分类匹配
        val apps = RECOMMENDED_APPS.filter { 
            it.genders.contains(gender) && (it.bmiTypes.isEmpty() || it.bmiTypes.contains(category.label))
        }.shuffled().take(2)

        _state.value = ResultState(bmi, age, gender, heightCm, weightKg, isNewUser, recommendedApps = apps)
    }

    fun toggleInfoDialog() {
        _state.value = _state.value.copy(showInfoDialog = !_state.value.showInfoDialog)
    }

    fun getCategory(): BmiCategory {
        return BmiClassifier.classify(state.value.bmi, state.value.age, state.value.gender)
    }

    fun getResultDescription(): String {
        val s = state.value
        val category = getCategory()
        
        if (s.age < 21) {
            return "BMI for teenagers ${s.age} years old (${s.gender.name.lowercase().replaceFirstChar { it.uppercase() }})"
        }
        
        return if (category == AdultBmiCategory.NORMAL) {
            category.description
        } else {
            val (min, max) = BmiCalculator.getHealthyWeightRange(s.heightCm)
            "Your Normal Weight range is ${String.format(Locale.US, "%.1f", min)}kg - ${String.format(Locale.US, "%.1f", max)}kg."
        }
    }
}
