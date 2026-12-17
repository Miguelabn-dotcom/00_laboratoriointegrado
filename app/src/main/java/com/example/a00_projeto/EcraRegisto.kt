package com.example.a00_projeto

import android.util.Patterns
import android.widget.Toast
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a00_projeto.ui.theme._00_projetoTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun EcraRegisto(
    registoComSucesso: () -> Unit,
    irParaLogin: () -> Unit,
    modifier:Modifier = Modifier) {

    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val auth = remember {
        if (!isPreview) FirebaseAuth.getInstance() else null
    }

    var nome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    var nomeErrado by rememberSaveable { mutableStateOf<String?>(null) }
    var emailErrado by rememberSaveable { mutableStateOf<String?>(null) }//bugs devido à rotação da tela
    var passwordErrada by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmPasswordErrada by rememberSaveable { mutableStateOf<String?>(null) }

    var passwordVisivel by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisivel by rememberSaveable { mutableStateOf(false) }

    var mostrarpopup by rememberSaveable { mutableStateOf(false) }
    var acarregar by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),//preenchimento da coluna
        horizontalAlignment = Alignment.CenterHorizontally,//alinhamento horizontal
        verticalArrangement = Arrangement.Center//alinhamento vertical
    ) {
        Surface(//criar o icone da imagem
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
            text = "Criar Conta",
            style = MaterialTheme.typography.headlineMedium//aumentar o tamanho da letra
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Preencher campos abaixo para criar um novo registo",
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
                    value = nome,
                    onValueChange = {
                        nome = it
                        nomeErrado =
                            if (it.trim().length < 3) "O nome deve ter pelo menos 3 caracteres"//para igonorar os espaços trim
                            else null
                    },
                    label = { Text("Nome") },
                    isError = nomeErrado != null,//boarda vermelha
                    supportingText = { if (nomeErrado != null) Text(nomeErrado!!) },//o texto pequeno por baixo do campo. Só desenha algo quando há erro.
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium//criar um canto arredondado
                )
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
                            "A password deve ter pelo menos 8 caracteres" else null
                        confirmPasswordErrada =
                            if (confirmPassword.isNotEmpty() && confirmPassword != password) {
                                "As passwords não coincidem"
                            } else null
                    },
                    label = { Text("Password") },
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
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        //confirmar palavra se for diferente da anterior
                        confirmPasswordErrada =
                            if (confirmPassword.isNotEmpty() && confirmPassword != password)
                                "As passwords não coincidem" else null
                    },
                    label = { Text("Confirmar Senha") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Key, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisivel = !confirmPasswordVisivel }) {
                            Icon(
                                imageVector = if (confirmPasswordVisivel) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (confirmPasswordVisivel) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = confirmPasswordErrada != null,
                    supportingText = { if (confirmPasswordErrada != null) Text(confirmPasswordErrada!!) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    enabled = !acarregar,
                    onClick = {
                        // validar os dados
                        nomeErrado =
                            if (nome.trim().length < 3) "O nome deve ter pelo menos 3 caracteres" else null
                        emailErrado = if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email)
                                .matches()
                        ) "O email não é válido" else null
                        passwordErrada =
                            if (password.isEmpty() || password.length < 8) "A password deve ter pelo menos 8 caracteres" else null
                        confirmPasswordErrada =
                            if (confirmPassword.isEmpty() || confirmPassword != password) "As passwords não coincidem" else null

                        val dadosValidos =
                            nomeErrado == null && emailErrado == null && passwordErrada == null && confirmPasswordErrada == null

                        if (dadosValidos && auth != null) {
                            acarregar = true
                            // criar conta no firebase
                            auth.createUserWithEmailAndPassword(email, password)
                                .addOnSuccessListener { resultado ->
                                    val uid = resultado.user?.uid
                                    if (uid == null) {
                                        acarregar = false
                                        return@addOnSuccessListener
                                    }

                                    val novoUtilizador = mapOf(
                                        "id" to uid,
                                        "nome" to nome.trim(),
                                        "email" to email,
                                        "funcao" to "Sem função",
                                        "ocupado" to false
                                    )

                                    FirebaseFirestore.getInstance()
                                        .collection("users")
                                        .document(uid)
                                        .set(novoUtilizador)
                                        .addOnSuccessListener {
                                            acarregar = false
                                            mostrarpopup = true
                                        }
                                        .addOnFailureListener { erro ->
                                            acarregar = false
                                            Toast.makeText(
                                                context,
                                                "Erro ao guardar dados: ${erro.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }
                                .addOnFailureListener { erro ->
                                    acarregar = false
                                    Toast.makeText(
                                        context,
                                        "Erro ao criar conta: ${erro.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = if (acarregar) "A criar conta..." else "Criar Conta")
                }


                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = irParaLogin) {
                    Text(text = "Já tenho uma conta! Entrar")
                }

            }

            if (mostrarpopup) {
                AlertDialog(
                    onDismissRequest = { mostrarpopup = false },
                    title = { Text(text = "Conta Criada") },
                    text = { Text(text = "A sua conta foi criada com sucesso!") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                mostrarpopup = false
                                registoComSucesso()
                            }

                        ) {
                            Text(text = "OK")
                        }
                    }
                )
            }

        }
    }
}



@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    _00_projetoTheme {
        EcraRegisto(
            registoComSucesso = {},
            irParaLogin = {}
        )
    }
}