package ca.runster.ui.Views

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.runster.ui.theme.*
import ca.runster.ui.viewmodels.HomeViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.layout.ContentScale
import ca.runster.ui.viewmodels.MonsterState
import ca.runster.ui.viewmodels.monsterDrawable
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import ca.runster.BuildConfig
import ca.runster.R
import ca.runster.data.UserAuthService
import ca.runster.ui.viewmodels.LoginViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation


// login/signup screen with strava oauth option
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onLoginSuccess: () -> Unit = {},
    viewModel: ca.runster.ui.viewmodels.LoginViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    var userName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showAuthForm by remember { mutableStateOf(false) }
    var isSignUp by remember { mutableStateOf(true) }
    
    val loginResult by viewModel.loginResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
//watches for login result and handles success/error states
    LaunchedEffect(loginResult) {
        loginResult?.let { result ->
            when (result) {
                is ca.runster.ui.viewmodels.LoginResult.Success -> {
                    UserAuthService.setUserId(context, result.userId, isStravaUser = false)
                    UserAuthService.setUserName(context, userName.trim())
                    viewModel.clearResult()
                    onLoginSuccess()
                }
                is ca.runster.ui.viewmodels.LoginResult.Error -> {
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RunsterBackground)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(RunsterCream)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.runster_mascot),
                    contentDescription = "Runster Logo",
                    modifier = Modifier.size(150.dp),
                    contentScale = ContentScale.Fit
                )
                
                Text(
                    text = "Welcome to Runster",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = RunsterOrange
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
            if (!showAuthForm) {
                //strava oauth button - opens strava app or browser
                Button(
                    onClick = { startStravaOAuth(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RunsterOrange
                    )
                ) {
                    Text(
                        text = "Connect to Strava",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        thickness = 1.dp,
                        color = RunsterGray
                    )
                    Text(
                        text = "OR",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = RunsterGray
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        thickness = 1.dp,
                        color = RunsterGray
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isSignUp = true
                            showAuthForm = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = RunsterOrange
                        ),
                        border = BorderStroke(2.dp, RunsterOrange)
                    ) {
                        Text(
                            text = "Sign Up",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                    }
                    
                    OutlinedButton(
                        onClick = {
                            isSignUp = false
                            showAuthForm = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = RunsterOrange
                        ),
                        border = BorderStroke(2.dp, RunsterOrange)
                    ) {
                        Text(
                            text = "Log In",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                    }
                }
            } else {
                Text(
                    text = if (isSignUp) "Create Account" else "Log In",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RunsterOrange
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Your Name/Username") },
                    placeholder = { Text("Enter your name/username") },
                    singleLine = true,
                    enabled = !isLoading,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = RunsterOrange,
                        focusedLabelColor = RunsterOrange
                    )
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Password") },
                    placeholder = { Text("Enter password") },
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = RunsterOrange,
                        focusedLabelColor = RunsterOrange
                    )
                )
                
                if (isSignUp) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Password must be at least 4 characters",
                        fontSize = 12.sp,
                        color = RunsterGray,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                
                // show error card if login failed
                if (loginResult is ca.runster.ui.viewmodels.LoginResult.Error) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        )
                    ) {
                        Text(
                            text = (loginResult as ca.runster.ui.viewmodels.LoginResult.Error).message,
                            modifier = Modifier.padding(12.dp),
                            color = Color(0xFFD32F2F),
                            fontSize = 12.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {
                        if (isSignUp) {
                            viewModel.signUp(userName, password)
                        } else {
                            viewModel.login(userName, password)
                        }
                    },
                    enabled = userName.isNotBlank() && password.isNotBlank() && !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RunsterOrange
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isSignUp) "Sign Up" else "Log In",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                        )
                    }
                }
                
                TextButton(
                    onClick = { 
                        showAuthForm = false
                        userName = ""
                        password = ""
                        showPassword = false
                        viewModel.clearResult()
                    }
                ) {
                    Text("Back")
                }
            }
            }
        }
    }
}

// builds and opens the strava authorization url
fun startStravaOAuth(context: android.content.Context) {
    val intentUri = Uri.parse("https://www.strava.com/oauth/mobile/authorize")
        .buildUpon()
        .appendQueryParameter("client_id", BuildConfig.STRAVA_CLIENT_ID)
        .appendQueryParameter("redirect_uri", "runster://strava-callback")
        .appendQueryParameter("response_type", "code")
        .appendQueryParameter("approval_prompt", "auto")
        .appendQueryParameter("scope", "activity:read_all")
        .build()

    val intent = Intent(Intent.ACTION_VIEW, intentUri)
    context.startActivity(intent)
}