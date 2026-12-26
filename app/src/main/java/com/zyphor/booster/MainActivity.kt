package com.zyphor.booster

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Bg = Color(0xFF07090C)
private val SurfaceDark = Color(0xFF14191F)
private val SurfaceLight = Color(0xFF1C242C)
private val Cyan = Color(0xFF00E5FF)
private val MainText = Color(0xFFF4F7FA)
private val Muted = Color(0xFF9AA7B3)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BoosterApp() }
    }
}

@Composable
private fun BoosterApp() {
    val context = LocalContext.current
    var selectedProfile by remember { mutableStateOf("Padrão") }
    var notice by remember { mutableStateOf("Seu painel está pronto.") }
    var refresh by remember { mutableIntStateOf(0) }

    val memory = remember(refresh) { readMemory(context) }
    val battery = remember(refresh) { readBattery(context) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = SurfaceDark,
            primary = Cyan,
            onPrimary = Bg,
            onBackground = MainText,
            onSurface = MainText
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    .padding(top = 14.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ZYPhor", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("BOOSTER", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(SurfaceDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Z", color = Cyan, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedLogo()
                        Text("DESEMPENHO SOB CONTROLE", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text("Ferramentas e recomendações para seu dispositivo.", color = Muted, fontSize = 12.sp)
                    }
                }

                SectionTitle("Monitoramento")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("RAM disponível", memory, Modifier.weight(1f))
                    MetricCard("Bateria", battery, Modifier.weight(1f))
                }
                OutlinedButton(
                    onClick = { refresh++ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)
                ) {
                    Text("Atualizar informações")
                }

                SectionTitle("Perfil de uso")
                Text("Escolha um perfil de acordo com o que você precisa.", color = Muted, fontSize = 13.sp)
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf("Massinha", "Suave", "Padrão", "Ultra", "Personalizado").chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            row.forEach { profile ->
                                val active = selectedProfile == profile
                                Button(
                                    onClick = {
                                        selectedProfile = profile
                                        notice = "Perfil $profile selecionado. Veja as recomendações abaixo."
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(13.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) Cyan else SurfaceLight,
                                        contentColor = if (active) Bg else MainText
                                    )
                                ) {
                                    Text(profile, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                SectionTitle("Recomendações")
                Recommendation("01", "Feche aplicativos que não está usando", "Isso pode liberar memória para o jogo.")
                Recommendation("02", "Confira as opções gráficas do jogo", "Use configurações estáveis para seu dispositivo.")
                Recommendation("03", "Cuide da conexão", "Prefira uma rede estável e evite downloads durante a partida.")
                Recommendation("04", "Evite aquecimento excessivo", "Faça pausas se o aparelho ficar muito quente.")

                Button(
                    onClick = {
                        if (Settings.canDrawOverlays(context)) {
                            context.startService(Intent(context, FloatingService::class.java))
                            notice = "Botão flutuante ativado. Toque no Z para abrir o painel."
                        } else {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                            notice = "Autorize a sobreposição nas configurações e volte ao app."
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg)
                ) {
                    Text("ATIVAR BOTÃO FLUTUANTE Z", fontWeight = FontWeight.Black)
                }

                Text(notice, color = Muted, fontSize = 12.sp)
                Text(
                    "O Booster não altera arquivos internos de jogos nem promete FPS ou ping específicos.",
                    color = Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 22.dp)
                )
            }
        }
    }
}

@Composable
private fun AnimatedLogo() {
    val context = LocalContext.current
    val gifBase64 = remember {
        runCatching {
            context.assets.open("zyphor-logo.gif.b64").bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }

    if (gifBase64.isNotBlank()) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    settings.javaScriptEnabled = false
                    webViewClient = WebViewClient()
                    val html = """
                        <html><head><meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <style>html,body{margin:0;padding:0;background:transparent;display:flex;align-items:center;justify-content:center;height:100%;overflow:hidden}
                        img{width:190px;height:190px;object-fit:contain}</style></head>
                        <body><img src="data:image/gif;base64,$gifBase64"></body></html>
                    """.trimIndent()
                    loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                }
            },
            update = {}
        )
    } else {
        Box(Modifier.fillMaxWidth().height(190.dp), contentAlignment = Alignment.Center) {
            Text("Z", color = Cyan, fontSize = 100.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = MainText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(17.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = Muted, fontSize = 11.sp)
            Text(value, color = Cyan, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Recommendation(number: String, title: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceDark, RoundedCornerShape(15.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(number, color = Cyan, fontWeight = FontWeight.Black)
        Column {
            Text(title, color = MainText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(detail, color = Muted, fontSize = 11.sp)
        }
    }
}

private fun readMemory(context: Context): String {
    return runCatching {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        val availableMb = info.availMem / (1024 * 1024)
        "${availableMb} MB"
    }.getOrDefault("Indisponível")
}

private fun readBattery(context: Context): String {
    return runCatching {
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        "${manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)}%"
    }.getOrDefault("Indisponível")
}
