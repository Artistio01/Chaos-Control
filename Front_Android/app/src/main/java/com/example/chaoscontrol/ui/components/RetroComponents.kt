package com.example.chaoscontrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.ui.theme.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.chaoscontrol.R


@Composable
fun ChaosLogo() {
    Image(
        painter = painterResource(id = R.drawable.ic_logo_chaos),
        contentDescription = "Chaos Control Logo",
        modifier = Modifier.fillMaxWidth(0.8f)
    )
}


@Composable
fun RetroTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = UndertaleFont,
                color = Color.Gray,
                fontSize = 15.sp
            )
        },
        textStyle = TextStyle(
            fontFamily = UndertaleFont,
            color = Color.White,
            fontSize = 15.sp
        ),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true,
        shape = RectangleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = FieldBgColor,
            unfocusedContainerColor = FieldBgColor,
            focusedBorderColor = CyanAccent,
            unfocusedBorderColor = FieldBorderColor,
            cursorColor = CyanAccent
        )
    )
}

@Composable
fun EnterButton(
    onClick: () -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier.height(46.dp),
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = CyanAccent,
            contentColor = Color.Black,
            disabledContainerColor = CyanAccent.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = 28.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.Black,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = "ENTER",
                fontFamily = MonsterFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun UnderlinedLink(
    text: String,
    onClick: () -> Unit,
    fontSize: Int = 14
) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            fontFamily = UndertaleFont,
            color = Color.White,
            fontSize = fontSize.sp,
            textDecoration = TextDecoration.Underline
        )
    }
}
