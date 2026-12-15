package com.example.a00_projeto

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


@Composable
fun EcraInicial(
        irParaRegisto: () -> Unit,
        irParaLogin: () -> Unit,
        fecharAplicacao: () -> Unit,
        modifier: Modifier = Modifier)
{
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text( "Bem-vindo", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = irParaRegisto, modifier =Modifier.fillMaxWidth()) {
            Text("Criar Conta")
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = irParaLogin, modifier =Modifier.fillMaxWidth()) {
            Text("Entrar")
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = fecharAplicacao) {
            Text("Fechar Aplicação")
        }
    }
}
@Preview(showBackground = true)
@Composable
fun HomePreview() {
    EcraInicial(irParaRegisto = {}, irParaLogin = {}, fecharAplicacao = {})
}