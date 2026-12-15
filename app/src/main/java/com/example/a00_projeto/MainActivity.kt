package com.example.a00_projeto

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.activity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a00_projeto.ui.theme._00_projetoTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _00_projetoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    app(modifier = Modifier.padding(innerPadding),)

                }
            }
        }
    }
}

//projetar as rotas
@Composable
fun app(modifier: Modifier = Modifier){

    val navController = rememberNavController()
    val auth = remember { FirebaseAuth.getInstance() }

    val activity = LocalActivity.current as Activity

    //se tiver conta ativa no firebase
    val rotaInicial = if (auth.currentUser != null) "home" else "inicio"

    //mudança das rotas
    NavHost(navController = navController, startDestination = "inicio", modifier = modifier){

        composable(route = "inicio"){
            EcraInicial(
                irParaRegisto = { navController.navigate("registo") },
                irParaLogin = { navController.navigate("login") },
                fecharAplicacao = { activity.finish() }
            )
        }
        //login
        composable(route = "login"){
            EcraLogin(
                loginComSucesso = { navController.navigate("home")
                {popUpTo(0) {inclusive = true}}//apaga steps anteriores
                                  },
                irParaRegisto = { navController.navigate("registo") }
            )
        }
        composable(route = "registo"){
            EcraRegisto(
                registoComSucesso = { navController.navigate("home")
                {popUpTo(0) { inclusive = true }
                }},
                irParaLogin = { navController.navigate("login") }

            )
        }

        composable(route = "home"){//tela apos fazer login
            EcraHome(
                terminarSessao = {
                    auth.signOut() //terminaseção no firebase
                    navController.navigate("login"){
                        popUpTo(0) { inclusive = true }

                    }
                }
            )
        }


    }
}


