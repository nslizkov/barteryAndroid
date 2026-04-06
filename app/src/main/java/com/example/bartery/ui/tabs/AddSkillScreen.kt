package com.example.bartery.ui.tabs

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.widthIn
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryChipBg
import com.example.bartery.ui.theme.BarteryChipText
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryOnGreen
import com.example.bartery.ui.theme.BarteryTextPrimary
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.AppGraph
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.core.network.NetworkResult
import com.example.bartery.data.profile.model.SkillDto
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bartery.ui.tabs.ProfileViewModel
import com.example.bartery.ui.tabs.ProfileViewModelFactory
import kotlinx.coroutines.launch

@Composable
private fun DescriptionDialog(
    skillName: String,
    description: String,
    onDescriptionChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    submitting: Boolean
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить навык") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .widthIn(min = 350.dp, max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Опишите свой опыт с навыком \"$skillName\"",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = BarteryTextPrimary,
                    ),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Распишите свой опыт для навыка $skillName") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 5,
                    maxLines = 8,
                    singleLine = false,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !submitting && description.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (submitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                } else {
                    Text("Добавить")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !submitting
            ) {
                Text("Отмена")
            }
        },
    )
}

@Composable
fun AddSkillScreen(
    onSkillAdded: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(AppGraph.profileRepository, AppGraph.authRepository))
) {
    val selectedSkillState = remember { mutableStateOf<SkillDto?>(null) }
    val selectedTypeState = remember { mutableStateOf("teach") }
    val proficiencyState = remember { mutableStateOf(1) }
    val searchQueryState = remember { mutableStateOf("") }
    val showDescriptionDialog = remember { mutableStateOf(false) }
    val descriptionState = remember { mutableStateOf("") }
    val state = viewModel.state
    val scope = rememberCoroutineScope()

    var skills by remember { mutableStateOf<List<SkillDto>>(emptyList()) }
    var skillsLoading by remember { mutableStateOf(false) }
    var skillsError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        skillsLoading = true
        when (val result = AppGraph.profileRepository.getAllSkills()) {
            is NetworkResult.Success -> {
                skills = result.value
                skillsLoading = false
            }
            is NetworkResult.Error -> {
                skillsError = result.message
                skillsLoading = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BarteryBg)
    ) {
        if (skillsLoading && skills.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.95f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Выберите навык",
                    style = MaterialTheme.typography.titleLarge,
                    color = BarteryTextPrimary,
                    modifier = Modifier.align(Alignment.Start)
                )

                OutlinedTextField(
                    value = searchQueryState.value,
                    onValueChange = { searchQueryState.value = it },
                    label = { Text("Поиск навыков") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = BarteryTextPrimary,
                        unfocusedTextColor = BarteryTextPrimary,
                        focusedBorderColor = BarteryBorder,
                        unfocusedBorderColor = BarteryBorder,
                        focusedLabelColor = BarteryTextMuted,
                        unfocusedLabelColor = BarteryTextMuted
                    )
                )

                if (skillsLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (skillsError != null) {
                    Text(
                        text = "Ошибка загрузки навыков: $skillsError",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    val filteredSkills = skills.filter { skill ->
                        skill.skillName?.contains(searchQueryState.value, ignoreCase = true) == true ||
                        skill.categoryName?.contains(searchQueryState.value, ignoreCase = true) == true
                    }

                    if (filteredSkills.isEmpty()) {
                        Text(
                            text = "Навыки не найдены",
                            color = BarteryTextMuted,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredSkills) { skill ->
                                val isSelected = selectedSkillState.value?.skillId == skill.skillId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) BarteryChipBg else Color.White,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) BarteryChipBg else BarteryBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedSkillState.value = skill }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = skill.skillName ?: "Без названия",
                                                color = if (isSelected) BarteryChipText else BarteryTextPrimary,
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                            if (!skill.categoryName.isNullOrBlank()) {
                                                Text(
                                                    text = skill.categoryName,
                                                    color = if (isSelected) BarteryChipText else BarteryTextMuted,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                )
                                            }
                                        }
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedSkillState.value = skill }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Тип:",
                        color = BarteryTextPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedTypeState.value == "teach",
                            onClick = { selectedTypeState.value = "teach" }
                        )
                        Text(
                            text = "Обучаю",
                            color = BarteryTextPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedTypeState.value == "learn",
                            onClick = { selectedTypeState.value = "learn" }
                        )
                        Text(
                            text = "Хочу научиться",
                            color = BarteryTextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Уровень владения: ${proficiencyState.value}",
                        color = BarteryTextPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = proficiencyState.value.toFloat(),
                        onValueChange = { proficiencyState.value = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = BarteryGreen,
                            activeTrackColor = BarteryGreen,
                            inactiveTrackColor = BarteryBorder
                        )
                    )
                }

                if (state.skillError != null) {
                    Text(
                        text = state.skillError,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = {
                        val skill = selectedSkillState.value
                        Log.d("Bartery-AddSkillScreen", "Add button clicked, selectedSkill: ${skill?.skillName}, skillId: ${skill?.skillId}")
                        if (skill == null) {
                            viewModel.setSkillError("Выберите навык")
                            Log.d("Bartery-AddSkillScreen", "No skill selected, setting error")
                        } else if (skill.skillId == null) {
                            viewModel.setSkillError("Невозможно добавить навык без ID")
                            Log.d("Bartery-AddSkillScreen", "Skill has null ID, cannot add")
                        } else {
                            showDescriptionDialog.value = true
                        }
                    },
                    enabled = !state.addingSkill && selectedSkillState.value != null && selectedSkillState.value?.skillId != null,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BarteryGreen,
                        contentColor = BarteryOnGreen
                    )
                ) {
                    if (state.addingSkill) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = BarteryTextPrimary
                        )
                    } else {
                        Text("Добавить выбранный навык")
                    }
                }
            }

            if (showDescriptionDialog.value) {
                val skill = selectedSkillState.value
                if (skill != null) {
                    DescriptionDialog(
                        skillName = skill.skillName ?: "навык",
                        description = descriptionState.value,
                        onDescriptionChange = { descriptionState.value = it },
                        onConfirm = {
                            if (descriptionState.value.isBlank()) {
                                viewModel.setSkillError("Введите описание")
                                return@DescriptionDialog
                            }
                            viewModel.addSkill(
                                skillId = skill.skillId!!,
                                type = selectedTypeState.value,
                                proficiencyLevel = proficiencyState.value,
                                description = descriptionState.value,
                                onSuccess = {
                                    Log.d("Bartery-AddSkillScreen", "onSuccess callback invoked")
                                    descriptionState.value = ""
                                    showDescriptionDialog.value = false
                                    onSkillAdded()
                                }
                            )
                        },
                        onDismiss = {
                            descriptionState.value = ""
                            showDescriptionDialog.value = false
                            viewModel.setSkillError(null)
                        },
                        submitting = state.addingSkill
                    )
                }
            }
        }
    }
}
