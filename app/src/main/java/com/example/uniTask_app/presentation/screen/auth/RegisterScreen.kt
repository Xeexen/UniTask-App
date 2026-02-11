package com.example.uniTask_app.presentation.screen.auth

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.uniTask_app.R
import com.example.uniTask_app.data.model.GoogleSignUpRequest
import com.example.uniTask_app.data.model.UserRegisterRequest
import com.example.uniTask_app.data.model.UserRole
import com.example.uniTask_app.presentation.theme.PrimaryPurple
import com.example.uniTask_app.presentation.theme.SecondaryPurple
import com.example.uniTask_app.presentation.viewmodel.AuthViewModel
import com.example.uniTask_app.utils.Resource
import com.example.uniTask_app.utils.ToastHelper
import com.example.uniTask_app.utils.ValidationUtils
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHRDashboard: () -> Unit,
    onNavigateToEmployeeDashboard: () -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(UserRole.ROLE_USER) }

    // Validation states
    var nameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }

    val registerState by viewModel.registerState.collectAsState(initial = null)
    val googleSignUpAuthState by viewModel.googleSignUpAuthState.collectAsState(initial = null)

    val googleSignInClient = remember {
        GoogleSignIn.getClient(
            context,
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.web_client_id)) //public
                .requestEmail()
                .build()
        )
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken != null) {
                    viewModel.signUpWithGoogle(GoogleSignUpRequest(idToken, if (selectedRole == UserRole.ROLE_HR) "ROLE_HR" else "ROLE_USER"))
                } else {
                    ToastHelper.showErrorToast(context, "Google Sign-In failed: idToken is null")
                }
            } catch (e: ApiException) {
                ToastHelper.showErrorToast(context, "Google Sign-In error: ${e.message}")
            }
        }
    }

    // Handle registration result
    LaunchedEffect(registerState) {
        when (val currentState = registerState) {
            is Resource.Success -> {
                if (selectedRole == UserRole.ROLE_USER) {
                    ToastHelper.showSuccessToast(context, "Cuenta creada exitosamente! Ahora puedes unirte a una empresa ingresando el codigo de la compania.")
                } else {
                    ToastHelper.showSuccessToast(context, "¡Cuenta creada exitosamente!")
                }
                delay(500)
                if (currentState.data.user.role == "ROLE_HR") {
                    onNavigateToHRDashboard()
                } else {
                    onNavigateToEmployeeDashboard()
                }
                viewModel.clearRegisterState()
            }
            is Resource.Error -> {
                // Show specific error messages
                when {
                    currentState.message.contains("El email ya existe", ignoreCase = true) ||
                            currentState.message.contains("account with this email", ignoreCase = true) -> {
                        ToastHelper.showErrorToast(context, "Ya existe una cuenta con este email. Por favor usa otro email o inicia sesión.")
                    }
                    currentState.message.contains("network", ignoreCase = true) -> {
                        ToastHelper.showErrorToast(context, "Error de red. Por favor verifica tu conexión e intenta nuevamente.")
                    }
                    else -> {
                        ToastHelper.showErrorToast(context, currentState.message)
                    }
                }
            }
            else -> {}
        }
    }

    LaunchedEffect(googleSignUpAuthState) {
        when (val currentState = googleSignUpAuthState) {
            is Resource.Success -> {
                if (selectedRole == UserRole.ROLE_USER) {
                    ToastHelper.showSuccessToast(context, "Cuenta creada exitosamente con Google! Ahora puedes unirte a una empresa ingresando el codigo de la compania.")
                } else {
                    ToastHelper.showSuccessToast(context, "¡Cuenta creada exitosamente con Google!")
                }
                delay(500)
                if (currentState.data.user.role == "ROLE_HR") {
                    onNavigateToHRDashboard()
                } else {
                    onNavigateToEmployeeDashboard()
                }
                viewModel.clearAuthState()
            }
            is Resource.Error -> {
                ToastHelper.showErrorToast(context, currentState.message)
            }
            else -> {}
        }
    }

    // Real-time validation
    LaunchedEffect(name) {
        if (name.isNotBlank()) {
            val validation = ValidationUtils.validateName(name)
            nameError = if (validation.isValid) "" else validation.errorMessage
        } else {
            nameError = ""
        }
    }

    LaunchedEffect(email) {
        if (email.isNotBlank()) {
            val validation = ValidationUtils.validateEmail(email)
            emailError = if (validation.isValid) "" else validation.errorMessage
        } else {
            emailError = ""
        }
    }

    LaunchedEffect(phone) {
        if (phone.isNotBlank()) {
            val validation = ValidationUtils.validatePhone(phone)
            phoneError = if (validation.isValid) "" else validation.errorMessage
        } else {
            phoneError = ""
        }
    }

    LaunchedEffect(password) {
        if (password.isNotBlank()) {
            val validation = ValidationUtils.validatePassword(password)
            passwordError = if (validation.isValid) "" else validation.errorMessage
        } else {
            passwordError = ""
        }
    }

    fun validateAllFields(): Boolean {
        val nameValidation = ValidationUtils.validateName(name)
        val emailValidation = ValidationUtils.validateEmail(email)
        val phoneValidation = ValidationUtils.validatePhone(phone)
        val passwordValidation = ValidationUtils.validatePassword(password)

        nameError = if (nameValidation.isValid) "" else nameValidation.errorMessage
        emailError = if (emailValidation.isValid) "" else emailValidation.errorMessage
        phoneError = if (phoneValidation.isValid) "" else phoneValidation.errorMessage
        passwordError = if (passwordValidation.isValid) "" else passwordValidation.errorMessage

        val hasErrors = !nameValidation.isValid || !emailValidation.isValid ||
                !phoneValidation.isValid || !passwordValidation.isValid

        if (hasErrors) {
            val firstError = listOfNotNull(
                nameValidation.errorMessage.takeIf { !nameValidation.isValid },
                emailValidation.errorMessage.takeIf { !emailValidation.isValid },
                phoneValidation.errorMessage.takeIf { !phoneValidation.isValid },
                passwordValidation.errorMessage.takeIf { !passwordValidation.isValid }
            ).firstOrNull()

            firstError?.let { ToastHelper.showErrorToast(context, it) }
            return false
        }
        return true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryPurple, SecondaryPurple)
                )
            )
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Crear Cuenta",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Registration Form
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Unete a UniTask",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Role Selection
                    Text(
                        text = "Selecciona un rol",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilterChip(
                            selected = selectedRole == UserRole.ROLE_HR,
                            onClick = { selectedRole = UserRole.ROLE_HR },
                            label = { Text("Director") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple.copy(alpha = 0.2f),
                                selectedLabelColor = PrimaryPurple
                            )
                        )
                        FilterChip(
                            selected = selectedRole == UserRole.ROLE_USER,
                            onClick = { selectedRole = UserRole.ROLE_USER },
                            label = { Text("Desarrollador") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple.copy(alpha = 0.2f),
                                selectedLabelColor = PrimaryPurple
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Name Field
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre Completo") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = nameError.isNotEmpty(),
                        supportingText = if (nameError.isNotEmpty()) {
                            { Text(nameError, color = MaterialTheme.colorScheme.error) }
                        } else null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            focusedLabelColor = PrimaryPurple
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Email Field
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = emailError.isNotEmpty(),
                        supportingText = if (emailError.isNotEmpty()) {
                            { Text(emailError, color = MaterialTheme.colorScheme.error) }
                        } else null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            focusedLabelColor = PrimaryPurple
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Phone Field
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { newValue ->
                            // Only allow digits and limit to 10
                            val digits = newValue.filter { it.isDigit() }
                            if (digits.length <= 10) {
                                phone = digits
                            }
                        },
                        label = { Text("Numero Telefonico") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phoneError.isNotEmpty(),
                        supportingText = if (phoneError.isNotEmpty()) {
                            { Text(phoneError, color = MaterialTheme.colorScheme.error) }
                        } else null,
                        prefix = { Text("+593 ") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            focusedLabelColor = PrimaryPurple
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Field
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = passwordError.isNotEmpty(),
                        supportingText = if (passwordError.isNotEmpty()) {
                            { Text(passwordError, color = MaterialTheme.colorScheme.error) }
                        } else {
                            { Text("Minimo 8 caracteres A-Z, a-z, 0-9") }
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (passwordVisible) "Esconder Contraseña" else "Mostrar Contraseña"
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            focusedLabelColor = PrimaryPurple
                        )
                    )

                    // Info message for employees
                    if (selectedRole == UserRole.ROLE_USER) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = PrimaryPurple.copy(alpha = 0.1f)
                            )
                        ) {
                            Text(
                                text = "💡 Despues de crear tu cuenta podras entrar al sistema entrando el codigo de compania que proveera el director.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryPurple,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    val currentRegisterState = registerState

                    // Register Button
                    Button(
                        onClick = {
                            if (validateAllFields()) {
                                val formattedPhone = ValidationUtils.formatPhoneNumber(phone)
                                viewModel.registerUser(
                                    UserRegisterRequest(
                                        name = name.trim(),
                                        email = email.trim().lowercase(),
                                        phone = formattedPhone,
                                        password = password,
                                        gender = "M",
                                        role = if (selectedRole == UserRole.ROLE_HR) "ROLE_HR" else "ROLE_USER",
                                        companyCode = null // Always null now
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryPurple
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = currentRegisterState !is Resource.Loading
                    ) {
                        if (currentRegisterState is Resource.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "Create Account",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            googleSignInClient.signOut()
                            googleSignInLauncher.launch(googleSignInClient.signInIntent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White
                        ),
                        border = ButtonDefaults.outlinedButtonBorder
                    ) {
                        if(googleSignUpAuthState is Resource.Loading){
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.Black
                            )
                        }
                        else {
                            Icon(
                                painter = painterResource(id = R.drawable.google),
                                contentDescription = "Google",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Registrarse con Google",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}