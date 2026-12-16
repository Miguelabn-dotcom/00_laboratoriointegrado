package com.example.a00_projeto

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a00_projeto.ui.theme._00_projetoTheme
import com.google.firebase.auth.FirebaseAuth

@Composable
fun EcraLogin(
    loginComSucesso: () -> Unit,
    irParaRegisto: () -> Unit,
    modifier: Modifier = Modifier) {

    val preview = LocalInspectionMode.current
    val auth = remember {
        if(!preview) FirebaseAuth.getInstance() else null }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    var emailErrado by rememberSaveable() { mutableStateOf<String?>(null) }
    var passwordErrada by rememberSaveable() { mutableStateOf<String?>(null) }
    var erroFireBase by remember { mutableStateOf<String?>(null) }

    var passwordVisivel by rememberSaveable() { mutableStateOf(false) }
    var acarregar by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),//preenchimento da coluna
        horizontalAlignment = Alignment.CenterHorizontally,//alinhamento horizontal
        verticalArrangement = Arrangement.Center//alinhamento vertical
    ) {
        Surface(//criar o sombreado da imagem
            modifier = Modifier.size(80.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(50.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Login",
            style = MaterialTheme.typography.headlineMedium//aumentar o tamanho da letra
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Preencher campos abaixo para fazer o login",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

// desenha um “cartão” com sombra
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            )

        ) {
            Column( //alinha em coluna
                modifier = Modifier
                    .padding(24.dp) //cria espaçamento laterial x e y
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it.filterNot { it.isWhitespace() }//remover espaços em branco
                        emailErrado =
                        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email)
                                .matches()
                        ) "O email não é válido"
                        else null
                    },
                    label = { Text("Email") },
                    isError = emailErrado != null,
                    supportingText = { if (emailErrado != null) Text(emailErrado!!) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Email, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordErrada = if (password.isNotEmpty() && it.length < 8)
                            "A password deve ter pelo menos 8 caracteres" else null},
                    label = { Text("Senha")},
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Key, contentDescription = null)
                    },
                    trailingIcon = {//criar um icone de olho
                        IconButton(onClick = { passwordVisivel = !passwordVisivel }) {
                            Icon(
                                imageVector = if (passwordVisivel) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (passwordVisivel) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = passwordErrada != null,
                    supportingText = { if (passwordErrada != null) Text(passwordErrada!!) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                //falha comunicação com o firebase mostra mensagem de erro
                if (erroFireBase != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = erroFireBase!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    enabled = !acarregar,
                    onClick = {
                        //validar os dados,
                        emailErrado = if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email)
                                .matches()
                        ) "O email não é válido" else null
                        passwordErrada = if (password.length < 8)
                            "A password deve ter pelo menos 8 caracteres" else null
                        //se tudo estiver certo fazer login
                        val dadosValidos = emailErrado == null && passwordErrada == null

                        if(dadosValidos && auth != null) {
                            acarregar = true
                            erroFireBase = null
                            auth.signInWithEmailAndPassword(email, password)
                                .addOnSuccessListener {
                                    loginComSucesso()
                                }
                                .addOnFailureListener { erro ->
                                    erroFireBase = "Erro: ${erro.message}"
                                    acarregar = false
                                }
                        }

                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text =
                        if (acarregar) "A entrar..." else "Entrar")
                    }
                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = irParaRegisto) {
                    Text(text = "Não tenho uma conta! Registar")
                }

            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    _00_projetoTheme {
        EcraLogin(
            loginComSucesso = {},
            irParaRegisto = {}
        )
    }
}

