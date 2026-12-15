package com.purehub.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import com.purehub.app.ui.LocalizedText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.purehub.app.BuildConfig
import com.purehub.app.R
import com.purehub.app.ui.LocalAppLanguage
import com.purehub.app.ui.LocalSnackbarHostState
import com.purehub.app.ui.appText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import org.json.JSONObject

private const val TELEGRAM_DEEP_LINK = "tg://resolve?domain=PureHubCom"
private const val TELEGRAM_WEB_LINK = "https://t.me/PureHubCom"
private const val GITHUB_LINK = "https://github.com/shoyrulove-dev/PureHub"
private const val PLAY_TEST_LINK = "https://play.google.com/apps/testing/net.nikifx.purehub"
private const val PLAY_TESTERS_GROUP = "https://groups.google.com/g/purehub-testers"
private const val PURE_EARN_LINK = "https://earn.blissbiovn.com/?utm_source=purehub_android&utm_medium=community&utm_campaign=pureearn_launch"
private const val PURE_STORE_LINK = "https://shop.blissbiovn.com/?utm_source=purehub_android&utm_medium=community&utm_campaign=purestore_link"
private const val MINIGAME_TICKET_URL = "https://hub.blissbiovn.com/public-api/minigame/ticket"
private const val MINIGAME_PAGE_URL = "https://hub.blissbiovn.com/vi/minigame"

@Composable
fun CommunityScreen(
    innerPadding: PaddingValues,
    embedded: Boolean = false,
) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbarHostState.current
    var requestingTicket by remember { mutableStateOf(false) }

    var feedbackOpen by rememberSaveable { mutableStateOf(false) }
    var feedback by rememberSaveable { mutableStateOf("") }

    if (feedbackOpen) {
        AlertDialog(
            onDismissRequest = { feedbackOpen = false },
            title = { LocalizedText(appText(language, "Review feedback", "Xem lại góp ý", "检查反馈", "Revisar comentarios")) },
            text = {
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 5,
                    maxLines = 8,
                )
            },
            confirmButton = {
                Button(enabled = feedback.isNotBlank(), onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, feedback)
                    }
                    context.startActivity(Intent.createChooser(share, null))
                }) {
                    LocalizedText(appText(language, "Share", "Chia sẻ", "分享", "Compartir"))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { feedbackOpen = false }) {
                    LocalizedText(appText(language, "Close", "Đóng", "关闭", "Cerrar"))
                }
            },
        )
    }

    fun openUri(primary: String, fallback: String? = null) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(primary)))
        } catch (_: ActivityNotFoundException) {
            fallback?.let { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pureHubCanvas()
            .padding(innerPadding)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!embedded) {
            Column(
                modifier = Modifier.fillMaxWidth().background(PureHubHeroBrush, RoundedCornerShape(22.dp)).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = Color(0xFFFFD166))
                LocalizedText(appText(language, "Community", "Cộng đồng", "社区", "Comunidad"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = Color.White)
                LocalizedText(appText(language, "Connect and get support.", "Kết nối và nhận hỗ trợ.", "交流并获得支持。", "Conecta y recibe ayuda."), color = Color(0xFFE9DDFF))
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LocalizedText(
                    appText(language, "Google Play Closed Beta", "Thử nghiệm kín trên CH Play", "Google Play 封闭测试", "Beta cerrada en Google Play"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                LocalizedText(
                    appText(
                        language,
                        "Join PureHub Testers, then opt in with the same Google account to install or update PureHub from Google Play.",
                        "Vào nhóm PureHub Testers, rồi dùng cùng tài khoản Google để tham gia thử nghiệm và cài hoặc cập nhật PureHub từ CH Play.",
                        "先加入 PureHub Testers 群组，再用同一个 Google 账号报名，即可通过 Google Play 安装或更新 PureHub。",
                        "Únete a PureHub Testers y, con la misma cuenta de Google, inscríbete para instalar o actualizar PureHub desde Google Play.",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(modifier = Modifier.fillMaxWidth(), onClick = { openUri(PLAY_TEST_LINK) }) {
                    LocalizedText(appText(language, "Join on Google Play", "Tham gia trên CH Play", "在 Google Play 报名", "Participar en Google Play"))
                }
                LocalizedText("PureHub ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                    openUri("https://play.google.com/store/apps/details?id=net.nikifx.purehub")
                }) {
                    LocalizedText(appText(language, "Open Google Play", "Mở Google Play", "打开 Google Play", "Abrir Google Play"))
                }
                OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = { openUri(PLAY_TESTERS_GROUP) }) {
                    LocalizedText(appText(language, "Open tester group", "Mở nhóm kiểm thử", "打开测试群组", "Abrir grupo de testers"))
                }
            }
        }

        if (BuildConfig.MINIGAME_ENABLED) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                LocalizedText(appText(language, "PureHub Minigame · Vietnam", "Minigame PureHub · Việt Nam", "PureHub 小游戏 · 越南"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                LocalizedText(appText(language, "Pick two digits before 18:00. The first 5 correct players receive a 10,000 VND phone card.", "Dự đoán 2 số trước 18:00. 5 người đúng sớm nhất nhận thẻ điện thoại 10.000đ mỗi ngày.", "18:00 前预测两位数字。最早猜对的 5 位用户将获得 10,000 越南盾电话卡。"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(modifier = Modifier.fillMaxWidth(), enabled = !requestingTicket, onClick = {
                    scope.launch {
                        requestingTicket = true
                        val result = withContext(Dispatchers.IO) {
                            requestMinigameTicket(Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID).orEmpty())
                        }
                        requestingTicket = false
                        result.url?.let(::openUri) ?: snackbar.showSnackbar(result.error ?: "Không thể cấp vé tham gia. Hãy thử lại.")
                    }
                }) { LocalizedText(if (requestingTicket) appText(language, "Getting your ticket…", "Đang lấy vé tham gia…", "正在获取参与凭证…") else appText(language, "Pick a number", "Chọn số dự đoán", "选择预测号码")) }
                LocalizedText(appText(language, "For users in Vietnam. Gmail only identifies a beta entry and is not used for marketing.", "Dành cho người dùng Việt Nam. Gmail chỉ dùng nhận diện lượt beta, không dùng marketing.", "仅面向越南用户。Gmail 仅用于识别测试资格，不用于营销。"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF211A35), contentColor = Color(0xFFF7F2FF)),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(painterResource(R.drawable.ic_pure_earn), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(58.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        LocalizedText(appText(language, "Pure Earn", "Pure Earn", "Pure Earn", "Pure Earn"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                        LocalizedText(appText(language, "Rewards, offers & paid tasks", "Thưởng, ưu đãi & việc nhỏ kiếm tiền", "奖励、优惠与付费任务", "Recompensas, ofertas y minitareas"), color = Color(0xFFDCCBFF), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                LocalizedText(appText(language,
                    "Separate service. No PureHub data is shared.",
                    "Dịch vụ riêng. Không chia sẻ dữ liệu PureHub.",
                    "独立服务，不共享 PureHub 数据。",
                    "Servicio independiente. No comparte datos de PureHub."),
                    color = Color(0xFFBEB1D8), style = MaterialTheme.typography.bodySmall)
                Button(modifier = Modifier.fillMaxWidth(), onClick = { openUri(PURE_EARN_LINK) }) {
                    LocalizedText(appText(language, "Open Pure Earn", "Mở Pure Earn", "打开 Pure Earn", "Abrir Pure Earn"))
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF271C3D), contentColor = Color(0xFFF7F2FF)),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(
                        Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = Color(0xFFFFD166),
                        modifier = Modifier.size(44.dp),
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        LocalizedText("Pure Store", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                        LocalizedText(
                            appText(language, "Digital accounts, software & services", "Tài khoản số, phần mềm & dịch vụ", "数字账号、软件与在线服务", "Cuentas digitales, software y servicios"),
                            color = Color(0xFFE5D7FF),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                LocalizedText(
                    appText(
                        language,
                        "Separate store. No PureHub data is shared.",
                        "Cửa hàng riêng. Không chia sẻ dữ liệu PureHub.",
                        "独立商店，不共享 PureHub 数据。",
                        "Tienda independiente. No comparte datos de PureHub.",
                    ),
                    color = Color(0xFFC9BCDF),
                    style = MaterialTheme.typography.bodySmall,
                )
                Button(modifier = Modifier.fillMaxWidth(), onClick = { openUri(PURE_STORE_LINK) }) {
                    LocalizedText(appText(language, "Open Pure Store", "Mở Pure Store", "打开 Pure Store", "Abrir Pure Store"))
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                LocalizedText(appText(language, "Telegram community", "Cộng đồng Telegram", "Telegram 社区", "Comunidad de Telegram"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                LocalizedText(
                    appText(language, "Updates, discussion and support.", "Tin mới, trao đổi và hỗ trợ.", "更新、交流与支持。", "Novedades, debate y ayuda."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { openUri(TELEGRAM_DEEP_LINK, TELEGRAM_WEB_LINK) },
                ) {
                    LocalizedText(appText(language, "Open Telegram", "Mở Telegram", "打开 Telegram", "Abrir Telegram"))
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(Icons.Rounded.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                LocalizedText(appText(language, "Open source", "Mã nguồn mở", "开源项目", "Código abierto"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                LocalizedText(
                    appText(language, "Read the code, report bugs or suggest improvements.", "Xem mã nguồn, báo lỗi hoặc đề xuất cải tiến.", "查看代码、报告问题或提出改进建议。", "Consulta el código, informa errores o propone mejoras."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { openUri(GITHUB_LINK) },
                    colors = ButtonDefaults.buttonColors(),
                ) {
                    LocalizedText(appText(language, "Open GitHub", "Mở GitHub", "打开 GitHub", "Abrir GitHub"))
                }
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        feedback = appText(language,
                            "Tool:\nSteps to reproduce:",
                            "Công cụ:\nCác bước gặp lỗi:",
                            "工具：\n复现步骤：",
                            "Herramienta:\nPasos para reproducir:",
                        ) + "\n\nPureHub ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})" +
                            "\n${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}" +
                            "\nAndroid ${android.os.Build.VERSION.RELEASE}"
                        feedbackOpen = true
                    },
                    colors = ButtonDefaults.outlinedButtonColors(),
                ) {
                    LocalizedText(appText(language, "Send feedback", "Gửi góp ý", "发送反馈", "Enviar comentarios"))
                }
                LocalizedText(
                    appText(language, "For bugs, include the tool, Android version and steps. Never send private data.", "Khi báo lỗi, ghi tên công cụ, bản Android và các bước. Không gửi dữ liệu riêng tư.", "报告问题时请注明工具、Android 版本和操作步骤。请勿发送隐私数据。", "Para informar un error, indica la herramienta, versión de Android y pasos. No envíes datos privados."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    LocalizedText(appText(language, "Contribute", "Đóng góp", "参与贡献", "Contribuye"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LocalizedText(
                        appText(language, "Share ideas to improve PureHub.", "Chia sẻ ý tưởng cho PureHub.", "分享建议，改进 PureHub。", "Comparte ideas para mejorar PureHub."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private data class MinigameTicketResult(val url: String? = null, val error: String? = null)

private fun requestMinigameTicket(androidId: String): MinigameTicketResult {
    if (androidId.length !in 8..128) return MinigameTicketResult(error = "Không đọc được mã thiết bị Android.")
    return runCatching {
        val connection = URL(MINIGAME_TICKET_URL).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "PureHub-Android/${BuildConfig.VERSION_NAME}")
            val body = JSONObject().put("android_id", androidId).toString().toByteArray(Charsets.UTF_8)
            connection.outputStream.use { it.write(body) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val payload = runCatching { JSONObject(response) }.getOrNull()
            if (status !in 200..299) {
                return MinigameTicketResult(error = payload?.optString("detail")?.takeIf(String::isNotBlank) ?: "Máy chủ chưa cấp được vé tham gia ($status).")
            }
            val ticket = payload?.optString("ticket")?.takeIf(String::isNotBlank)
                ?: return MinigameTicketResult(error = "Phản hồi vé tham gia không hợp lệ.")
            val encodedTicket = URLEncoder.encode(ticket, Charsets.UTF_8.name())
            MinigameTicketResult(url = "$MINIGAME_PAGE_URL?ticket=$encodedTicket&source=android-app")
        } finally {
            connection.disconnect()
        }
    }.getOrElse { MinigameTicketResult(error = "Không kết nối được máy chủ minigame. Kiểm tra mạng và thử lại.") }
}
