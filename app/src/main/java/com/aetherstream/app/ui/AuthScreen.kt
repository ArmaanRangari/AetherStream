package com.aetherstream.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherstream.app.BuildConfig
import com.aetherstream.app.tdlib.TgAuthState

@Composable
fun AuthScreen(isTv: Boolean, authState: TgAuthState, vm: AetherViewModel) {
    var phone by rememberSaveable { mutableStateOf("+") }
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var preferPhoneOnTv by rememberSaveable { mutableStateOf(false) }
    val primaryFocus = remember { FocusRequester() }

    LaunchedEffect(isTv, authState, preferPhoneOnTv) {
        if (authState is TgAuthState.Idle) {
            vm.startSession(com.aetherstream.app.security.TgCreds.apiId().toString(), com.aetherstream.app.security.TgCreds.apiHash())
        } else if (isTv && !preferPhoneOnTv && authState is TgAuthState.WaitPhone) {
            vm.requestQr()
        }
    }

    LaunchedEffect(isTv, authState) {
        if (isTv && (authState is TgAuthState.WaitQr || authState is TgAuthState.Error)) {
            runCatching { primaryFocus.requestFocus() }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Palette.Text,
        unfocusedTextColor = Palette.Text,
        focusedBorderColor = Palette.PillWhite,
        unfocusedBorderColor = Palette.Border,
        focusedLabelColor = Palette.PillWhite,
        unfocusedLabelColor = Palette.Muted,
        cursorColor = Palette.PillWhite,
    )

    AetherGlassBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(horizontal = if (isTv) 28.dp else 20.dp, vertical = 16.dp),
        ) {
            if (isTv && authState is TgAuthState.WaitQr) {
                val bmp = remember(authState.link) { makeQrBitmap(authState.link) }
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .glassFloatingBar(RoundedCornerShape(28.dp))
                        .padding(horizontal = 32.dp, vertical = 26.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF4F6EF7), Color(0xFF8AA2FF)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                        Text("Welcome to Aether Stream", color = Palette.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Open Telegram on your phone:\nSettings -> Devices -> Link Desktop Device\nand scan this QR code.",
                            color = Palette.Muted,
                            fontSize = 13.5.sp,
                        )
                        Button(
                            onClick = { vm.requestQr() },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                            shape = RoundedCornerShape(26.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .focusRequester(primaryFocus)
                                .tvFocusRing(RoundedCornerShape(26.dp)),
                        ) { Text("Refresh QR", color = Palette.PillDarkText, fontWeight = FontWeight.SemiBold) }
                    }

                    Box(
                        modifier = Modifier
                            .size(216.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (bmp != null) {
                            Image(bmp, contentDescription = "QR", modifier = Modifier.fillMaxSize())
                        } else {
                            CircularProgressIndicator(color = Palette.PillDarkText)
                        }
                    }
                }
                return@Box
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 410.dp)
                    .fillMaxWidth()
                    .glassFloatingBar(RoundedCornerShape(26.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF4F6EF7), Color(0xFF8AA2FF)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }

                Text(
                    "Welcome to Aether Stream",
                    color = Palette.Text,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                when (authState) {
                    is TgAuthState.Idle, is TgAuthState.Connecting, is TgAuthState.Ready -> {
                        CircularProgressIndicator(color = Palette.PillWhite)
                        Text("Connecting to Telegram...", color = Palette.Muted, fontSize = 13.sp)
                    }
                    is TgAuthState.Error -> {
                        Text(authState.message, color = Palette.Danger, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Button(
                            onClick = { vm.startSession(com.aetherstream.app.security.TgCreds.apiId().toString(), com.aetherstream.app.security.TgCreds.apiHash()) },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .focusRequester(primaryFocus)
                                .tvFocusRing(RoundedCornerShape(24.dp)),
                        ) { Text("Retry", color = Palette.PillDarkText, fontWeight = FontWeight.SemiBold) }
                    }
                    is TgAuthState.WaitPhone -> {
                        Text(
                            "Enter your phone number with country code to connect your Telegram account",
                            color = Palette.Muted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number (e.g., +919876543210)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { if (phone.isNotBlank()) vm.submitPhone(phone) },
                            ),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = { vm.submitPhone(phone) },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.CardElevated),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).tvFocusRing(RoundedCornerShape(24.dp)),
                        ) { Text("Continue", color = Palette.Text, fontWeight = FontWeight.SemiBold) }

                        Button(
                            onClick = {
                                preferPhoneOnTv = false
                                vm.requestQr()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).tvFocusRing(RoundedCornerShape(24.dp)),
                        ) { Text("Login with QR Code", color = Palette.PillDarkText, fontWeight = FontWeight.SemiBold) }
                    }
                    is TgAuthState.WaitQr -> {
                        val bmp = remember(authState.link) { makeQrBitmap(authState.link) }
                        Text("Scan in Telegram -> Settings -> Devices -> Link Desktop", color = Palette.Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                        if (bmp != null) {
                            Box(Modifier.clip(RoundedCornerShape(18.dp)).background(Color.White).padding(12.dp)) {
                                Image(bmp, contentDescription = "QR", modifier = Modifier.size(210.dp))
                            }
                        } else {
                            CircularProgressIndicator(color = Palette.PillWhite)
                        }
                        Button(
                            onClick = { vm.requestQr() },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).tvFocusRing(RoundedCornerShape(24.dp)),
                        ) { Text("Refresh QR", color = Palette.PillDarkText, fontWeight = FontWeight.SemiBold) }
                    }
                    is TgAuthState.WaitCode -> {
                        Text("Enter the verification code sent to your Telegram account", color = Palette.Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            label = { Text("Verification code") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { if (code.isNotBlank()) vm.submitCode(code) },
                            ),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = { vm.submitCode(code) },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).tvFocusRing(RoundedCornerShape(24.dp)),
                        ) { Text("Verify", color = Palette.PillDarkText, fontWeight = FontWeight.SemiBold) }
                    }
                    is TgAuthState.WaitPassword -> {
                        Text(
                            "Two-Factor Authentication\nEnter your 2FA password to continue",
                            color = Palette.Muted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { if (password.isNotBlank()) vm.submitPassword(password) },
                            ),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = { vm.submitPassword(password) },
                            colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).tvFocusRing(RoundedCornerShape(24.dp)),
                        ) { Text("Continue", color = Palette.PillDarkText, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }
}