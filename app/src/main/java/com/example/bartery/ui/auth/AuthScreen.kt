package com.example.bartery.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.bartery.R
import com.example.bartery.ui.components.NetworkError
import com.example.bartery.ui.components.NetworkErrorCompact
import com.example.bartery.ui.theme.BarteryBg
import com.example.bartery.ui.theme.BarteryBorder
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryOnGreen
import com.example.bartery.ui.theme.BarteryTabBg
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val state = viewModel.state
    var passwordVisible by remember { mutableStateOf(false) }

    val bg = BarteryBg
    val textPrimary = BarteryTextPrimary
    val textMuted = BarteryTextMuted
    val border = BarteryBorder
    val green = BarteryGreen
    val tabBg = BarteryTabBg
    val onGreen = BarteryOnGreen

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bg, bg))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 448.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                // Link/logo
                Row(
                    modifier = Modifier
                        .height(36.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(green, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_bartery_logo),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = "Bartery",
                        color = textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                // Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, border, RoundedCornerShape(16.dp)),
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 40.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        // Tablist
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tabBg, RoundedCornerShape(12.dp))
                                .padding(3.dp),
                        ) {
                            AuthTab(
                                selected = state.mode == AuthViewModel.Mode.Login,
                                label = "Вход",
                                onClick = { viewModel.setMode(AuthViewModel.Mode.Login) },
                                bg = bg,
                                textPrimary = textPrimary,
                            )
                            AuthTab(
                                selected = state.mode == AuthViewModel.Mode.Register,
                                label = "Регистрация",
                                onClick = { viewModel.setMode(AuthViewModel.Mode.Register) },
                                bg = bg,
                                textPrimary = textPrimary,
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            if (state.mode == AuthViewModel.Mode.Register) {
                                LabeledField(
                                    label = "Username",
                                    value = state.username,
                                    onValueChange = viewModel::onUsernameChange,
                                    placeholder = "username",
                                    leadingIcon = { Icon(Icons.Default.Person, null, tint = textMuted) },
                                    border = border,
                                    textMuted = textMuted,
                                )
                                LabeledField(
                                    label = "Полное имя",
                                    value = state.fullName,
                                    onValueChange = viewModel::onFullNameChange,
                                    placeholder = "Иван Петров",
                                    leadingIcon = { Icon(Icons.Default.Person, null, tint = textMuted) },
                                    border = border,
                                    textMuted = textMuted,
                                )
                            }

                            LabeledField(
                                label = "Email",
                                value = state.email,
                                onValueChange = viewModel::onEmailChange,
                                placeholder = "your@email.com",
                                leadingIcon = { Icon(Icons.Default.AlternateEmail, null, tint = textMuted) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                border = border,
                                textMuted = textMuted,
                            )

                            LabeledField(
                                label = "Пароль",
                                value = state.password,
                                onValueChange = viewModel::onPasswordChange,
                                placeholder = "••••••••",
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = textMuted) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = textMuted,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { passwordVisible = !passwordVisible },
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                border = border,
                                textMuted = textMuted,
                            )

                            if (state.mode == AuthViewModel.Mode.Register) {
                                LabeledField(
                                    label = "О себе",
                                    value = state.bio,
                                    onValueChange = viewModel::onBioChange,
                                    placeholder = "Расскажите немного о себе...",
                                    leadingIcon = { Icon(Icons.Default.Info, null, tint = textMuted) },
                                    border = border,
                                    textMuted = textMuted,
                                    singleLine = false,
                                    minHeight = 80,
                                )
                            }

                            if (!state.error.isNullOrBlank()) {
                                NetworkErrorCompact(
                                    message = state.error,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            Button(
                                onClick = viewModel::submit,
                                enabled = !state.loading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = green,
                                    contentColor = onGreen,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp),
                            ) {
                                if (state.loading) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp),
                                        color = onGreen,
                                    )
                                } else {
                                    Text(
                                        text = if (state.mode == AuthViewModel.Mode.Login) "Войти" else "Зарегистрироваться",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }

            }
        }
    }

    LaunchedEffect(Unit) {
        // reserved for future screen-level side effects
    }
}

@Composable
private fun RowScope.AuthTab(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    bg: Color,
    textPrimary: Color,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .weight(1f)
            .height(29.dp)
            .then(
                if (selected) {
                    Modifier
                        .shadow(elevation = 4.dp, shape = shape, clip = false)
                        .background(bg, shape)
                } else {
                    Modifier.background(Color.Transparent, shape)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textPrimary,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    border: Color,
    textMuted: Color,
    singleLine: Boolean = true,
    minHeight: Int = 36,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            color = Color(0xFF020713),
            style = MaterialTheme.typography.labelLarge,
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = textMuted) },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = with(LocalDensity.current) { minHeight.toDp() }),
            singleLine = singleLine,
            textStyle = TextStyle.Default.copy(color = Color(0xFF020713)),
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = border,
                focusedBorderColor = border,
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
            ),
        )
    }
}

