package com.example.suitmedia_assignment.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.suitmedia_assignment.R
import com.example.suitmedia_assignment.domain.PalindromeChecker
import com.example.suitmedia_assignment.ui.components.SuitmediaPrimaryButton
import com.example.suitmedia_assignment.ui.components.SuitmediaTextField
import com.example.suitmedia_assignment.ui.theme.FirstScreenAvatarTint
import com.example.suitmedia_assignment.ui.theme.PoppinsFontFamily
import com.example.suitmedia_assignment.ui.theme.PrimaryTeal
import com.example.suitmedia_assignment.ui.theme.PrimaryText
import com.example.suitmedia_assignment.ui.theme.Suitmedia_assignmentTheme
import com.example.suitmedia_assignment.ui.theme.White

@Composable
fun FirstScreen(
    name: String,
    palindrome: String,
    onNameChange: (String) -> Unit,
    onPalindromeChange: (String) -> Unit,
    onNextClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var dialogMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_first_screen),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(FirstScreenAvatarTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_person_add),
                    contentDescription = "Profile avatar placeholder",
                    tint = White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(51.dp))

            SuitmediaTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = "Name",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(15.dp))

            SuitmediaTextField(
                value = palindrome,
                onValueChange = onPalindromeChange,
                placeholder = "Palindrome",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
            )

            Spacer(modifier = Modifier.height(45.dp))

            SuitmediaPrimaryButton(
                text = "CHECK",
                onClick = {
                    focusManager.clearFocus()
                    val result = PalindromeChecker.isPalindrome(palindrome)
                    dialogMessage = if (result) "isPalindrome" else "not palindrome"
                }
            )

            Spacer(modifier = Modifier.height(15.dp))

            SuitmediaPrimaryButton(
                text = "NEXT",
                onClick = {
                    focusManager.clearFocus()
                    onNextClick()
                }
            )
        }
    }

    dialogMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            containerColor = White,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Palindrome Check",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = PrimaryText
                )
            },
            text = {
                Text(
                    text = message,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    color = PrimaryText
                )
            },
            confirmButton = {
                TextButton(onClick = { dialogMessage = null }) {
                    Text(
                        text = "OK",
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = PrimaryTeal
                    )
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FirstScreenPreview() {
    Suitmedia_assignmentTheme {
        FirstScreen(
            name = "",
            palindrome = "",
            onNameChange = {},
            onPalindromeChange = {},
            onNextClick = {}
        )
    }
}
