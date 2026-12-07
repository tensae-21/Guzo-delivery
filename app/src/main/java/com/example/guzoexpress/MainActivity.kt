package com.example.guzoexpress

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.guzoexpress.ui.MainAppScreen
import com.example.guzoexpress.ui.theme.FoodDelivaryAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodDelivaryAppTheme(darkTheme = false) {
                MainAppScreen()
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainAppScreenPreview() {
    FoodDelivaryAppTheme(darkTheme = false) {
        MainAppScreen()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    FoodDelivaryAppTheme(darkTheme = false) {
        MainAppScreen()
    }
}
