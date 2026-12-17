package com.example.a00_projeto

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun EcraHome(
    terminarSessao: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = FirebaseAuth.getInstance().currentUser
    val uid = user?.uid ?: ""
    val email = user?.email ?: ""
    val db = remember { FirebaseFirestore.getInstance() }

    // Estado local sincronizado com o Firestore
    var utilizador by remember(uid) { mutableStateOf(Utilizador(id = uid, email = email)) }
    var novaFuncao by remember(uid) { mutableStateOf("") }
    var aCarregar by remember(uid) { mutableStateOf(true) }
    var erro by remember(uid) { mutableStateOf<String?>(null) }

    // Listener em tempo real para o documento users/{uid}
    DisposableEffect(uid) {
        if (uid.isEmpty()) {
            aCarregar = false
            return@DisposableEffect onDispose {}
        }

        val registration = db.collection("users")
            .document(uid)
            .addSnapshotListener { doc, e ->
                aCarregar = false
                if (e != null) {
                    erro = "Erro ao ler dados do utilizador."
                } else if (doc != null && doc.exists()) {
                    erro = null
                    val funcaoAtual = doc.getString("funcao").orEmpty()
                    utilizador = Utilizador(
                        id = doc.id,
                        email = doc.getString("email") ?: email,
                        funcao = funcaoAtual,
                        ocupado = doc.getBoolean("ocupado") ?: false
                    )
                    if (novaFuncao.isEmpty()) novaFuncao = funcaoAtual
                }
            }

        onDispose { registration.remove() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Olá, $email", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text("ID: ${utilizador.id}", style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(24.dp))

        if (aCarregar) {
            CircularProgressIndicator()
        } else {
            // Alterar estado Ocupado / Livre
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(if (utilizador.ocupado) "Estado: Ocupado" else "Estado: Livre")
                Switch(
                    checked = utilizador.ocupado,
                    onCheckedChange = { novoEstado ->
                        db.collection("users").document(uid)
                            .set(mapOf("ocupado" to novoEstado), SetOptions.merge())
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Campo para definir/atualizar a Função
            OutlinedTextField(
                value = novaFuncao,
                onValueChange = { novaFuncao = it },
                label = { Text("Função") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val dados = mapOf(
                        "id" to uid,
                        "email" to email,
                        "funcao" to novaFuncao.trim(),
                        "ocupado" to utilizador.ocupado
                    )
                    db.collection("users").document(uid)
                        .set(dados, SetOptions.merge())
                        .addOnSuccessListener {
                            erro = null
                        }
                        .addOnFailureListener { e ->
                            erro = "Erro ao guardar: ${e.message}"
                        }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar função")
            }

            if (erro != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(erro!!, color = MaterialTheme.colorScheme.error)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedButton(onClick = terminarSessao) {
            Text("Terminar sessão")
        }
    }
}