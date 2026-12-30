package com.example.suitmedia_assignment.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.suitmedia_assignment.ui.components.SuitmediaPrimaryButton
import com.example.suitmedia_assignment.ui.components.SuitmediaTopBar
import com.example.suitmedia_assignment.ui.theme.PoppinsFontFamily
import com.example.suitmedia_assignment.ui.theme.PrimaryText
import com.example.suitmedia_assignment.ui.theme.Suitmedia_assignmentTheme
import com.example.suitmedia_assignment.ui.theme.White

@Composable
fun SecondScreen(
    userName: String,
    selectedUserName: String?,
    onBackClick: () -> Unit,
    onChooseUserClick: () -> Unit
) {
    Scaffold(
        containerColor = White,
        topBar = {
            SuitmediaTopBar(
                title = "Second Screen",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp)
            ) {
                Text(
                    text = "Welcome",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = PrimaryText
                )
                Text(
                    text = userName,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = PrimaryText
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = selectedUserName ?: "Selected User Name",
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    color = PrimaryText,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 32.dp, end = 32.dp, bottom = 32.dp, top = 16.dp)
            ) {
                SuitmediaPrimaryButton(
                    text = "Choose a User",
                    onClick = onChooseUserClick
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SecondScreenPreview() {
    Suitmedia_assignmentTheme {
        SecondScreen(
            userName = "John Doe",
            selectedUserName = null,
            onBackClick = {},
            onChooseUserClick = {}
        )
    }
}
