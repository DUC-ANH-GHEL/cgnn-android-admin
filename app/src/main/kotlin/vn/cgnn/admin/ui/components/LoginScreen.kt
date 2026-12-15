package vn.cgnn.admin.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.cgnn.admin.ui.TwoFactorLoginState
import vn.cgnn.admin.ui.TwoFactorLoginStep
import vn.cgnn.admin.ui.theme.NfcColors
import vn.cgnn.admin.ui.theme.SoftActionButton
import vn.cgnn.admin.util.AdminUtils

@Composable
fun LoginScreen(
    initialEmail: String,
    loading: Boolean,
    error: String?,
    twoFactorState: TwoFactorLoginState? = null,
    onLogin: (email: String, password: String) -> Unit,
    onVerify2fa: (code: String) -> Unit = {},
    onConfirm2faSetup: (code: String, revokeOtherSessions: Boolean) -> Unit = { _, _ -> },
    onCompleteRecoveryCodes: () -> Unit = {},
    onCancel2fa: () -> Unit = {},
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var otpCode by remember(twoFactorState?.step, twoFactorState?.challengeToken) { mutableStateOf("") }
    var useRecoveryMode by remember(twoFactorState?.step) { mutableStateOf(false) }
    var revokeOtherSessions by remember(twoFactorState?.step) { mutableStateOf(true) }
    var copiedNotice by remember(twoFactorState?.step) { mutableStateOf<String?>(null) }
    var savedAcknowledged by remember(twoFactorState?.step) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NfcColors.PearlBackgroundBrush)
            .imePadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "CGNN Admin",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NfcColors.TextMuted,
                )

                when (twoFactorState?.step) {
                    null -> {
                        Text(
                            text = "Thẻ kích hoạt máy NFC",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = NfcColors.TextPrimary,
                        )
                        Text(
                            text = "Đăng nhập tài khoản quản trị cgnn.vn để quản lý và nạp thẻ NFC.",
                            fontSize = 15.sp,
                            color = NfcColors.TextMuted,
                        )

                        if (!error.isNullOrBlank()) {
                            ErrorBanner(error)
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email quản trị") },
                            singleLine = true,
                            enabled = !loading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Mật khẩu") },
                            singleLine = true,
                            enabled = !loading,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Text(
                                        text = if (passwordVisible) "Ẩn" else "Hiện",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!loading && email.isNotBlank() && password.isNotBlank()) {
                                        onLogin(email, password)
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(Modifier.height(4.dp))

                        SoftActionButton(
                            onClick = { onLogin(email, password) },
                            enabled = !loading && email.isNotBlank() && password.isNotBlank(),
                            minHeightDp = 54,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = if (loading) "Đang kiểm tra..." else "Tiếp tục",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    TwoFactorLoginStep.Verify -> {
                        Text(
                            text = if (useRecoveryMode) "Nhập mã dự phòng" else "Xác thực 2 lớp",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = NfcColors.TextPrimary,
                        )
                        Text(
                            text = if (useRecoveryMode) {
                                "Nhập 1 mã dự phòng dạng XXXX-XXXX (mỗi mã dùng 1 lần)."
                            } else {
                                "Mở app Authenticator và nhập mã 6 số cho ${twoFactorState.accountName}."
                            },
                            fontSize = 14.sp,
                            color = NfcColors.TextMuted,
                        )

                        if (!error.isNullOrBlank()) {
                            ErrorBanner(error)
                        }

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { otpCode = it },
                            label = { Text(if (useRecoveryMode) "Mã dự phòng" else "Mã 6 số Authenticator") },
                            placeholder = { Text(if (useRecoveryMode) "ABCD-EFGH" else "123456") },
                            singleLine = true,
                            enabled = !loading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (useRecoveryMode) KeyboardType.Ascii else KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!loading && otpCode.isNotBlank()) {
                                        onVerify2fa(otpCode)
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        SoftActionButton(
                            onClick = { onVerify2fa(otpCode) },
                            enabled = !loading && otpCode.isNotBlank(),
                            minHeightDp = 54,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = if (loading) "Đang xác thực..." else "Xác nhận đăng nhập",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TextButton(onClick = onCancel2fa, enabled = !loading) {
                                Text("Đổi tài khoản", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = {
                                    useRecoveryMode = !useRecoveryMode
                                    otpCode = ""
                                },
                                enabled = !loading,
                            ) {
                                Text(
                                    text = if (useRecoveryMode) "Dùng mã 6 số" else "Dùng mã dự phòng",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    TwoFactorLoginStep.Setup -> {
                        Text(
                            text = "Cài đặt bảo mật 2 lớp",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = NfcColors.TextPrimary,
                        )
                        Text(
                            text = "Bắt buộc thêm tài khoản quản trị vào Google / Microsoft Authenticator rồi nhập mã 6 số bên dưới.",
                            fontSize = 14.sp,
                            color = NfcColors.TextMuted,
                        )

                        if (!error.isNullOrBlank()) {
                            ErrorBanner(error)
                        }

                        if (!copiedNotice.isNullOrBlank()) {
                            Text(
                                text = copiedNotice.orEmpty(),
                                color = NfcColors.DarkBarStart,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        if (twoFactorState.otpauthUri.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val opened = runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(twoFactorState.otpauthUri))
                                        context.startActivity(intent)
                                    }.isSuccess
                                    if (!opened) {
                                        AdminUtils.copyToClipboard(
                                            context,
                                            "Khóa 2FA",
                                            twoFactorState.manualKey.replace(" ", ""),
                                        )
                                        copiedNotice = "Máy chưa có app nhận liên kết tự động — đã sao chép khóa thủ công."
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Mở app Authenticator", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (twoFactorState.manualKey.isNotBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Hoặc nhập khóa thủ công",
                                        fontSize = 12.sp,
                                        color = NfcColors.TextMuted,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    TextButton(
                                        onClick = {
                                            AdminUtils.copyToClipboard(
                                                context,
                                                "Khóa 2FA",
                                                twoFactorState.manualKey.replace(" ", ""),
                                            )
                                            copiedNotice = "Đã sao chép khóa thiết lập 2FA."
                                        },
                                    ) {
                                        Text("Sao chép khóa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                SelectionContainer {
                                    Text(
                                        text = twoFactorState.manualKey,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NfcColors.TextPrimary,
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { otpCode = it },
                            label = { Text("Mã 6 số từ app Authenticator") },
                            placeholder = { Text("123456") },
                            singleLine = true,
                            enabled = !loading,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!loading && otpCode.trim().length >= 6) {
                                        onConfirm2faSetup(otpCode, revokeOtherSessions)
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !loading) { revokeOtherSessions = !revokeOtherSessions },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = revokeOtherSessions,
                                onCheckedChange = { revokeOtherSessions = it },
                                enabled = !loading,
                            )
                            Text(
                                text = "Đăng xuất tất cả thiết bị khác sau khi kích hoạt",
                                fontSize = 13.sp,
                                color = NfcColors.TextPrimary,
                            )
                        }

                        SoftActionButton(
                            onClick = { onConfirm2faSetup(otpCode, revokeOtherSessions) },
                            enabled = !loading && otpCode.trim().length >= 6,
                            minHeightDp = 54,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = if (loading) "Đang kích hoạt..." else "Kích hoạt & Đăng nhập",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        TextButton(
                            onClick = onCancel2fa,
                            enabled = !loading,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) {
                            Text("Quay lại đăng nhập", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    TwoFactorLoginStep.Recovery -> {
                        Text(
                            text = "Lưu lại 8 mã dự phòng",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = NfcColors.TextPrimary,
                        )
                        Text(
                            text = "Chỉ hiển thị 1 lần duy nhất. Hãy sao chép và cất giữ cẩn thận phòng khi mất điện thoại (mỗi mã dùng 1 lần).",
                            fontSize = 13.sp,
                            color = NfcColors.TextMuted,
                        )

                        if (!copiedNotice.isNullOrBlank()) {
                            Text(
                                text = copiedNotice.orEmpty(),
                                color = NfcColors.DarkBarStart,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SelectionContainer {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    twoFactorState.recoveryCodes.forEach { code ->
                                        Text(
                                            text = code,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NfcColors.TextPrimary,
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                AdminUtils.copyToClipboard(
                                    context,
                                    "Mã dự phòng 2FA",
                                    twoFactorState.recoveryCodes.joinToString("\n"),
                                )
                                copiedNotice = "Đã sao chép toàn bộ 8 mã dự phòng."
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Sao chép tất cả mã dự phòng", fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { savedAcknowledged = !savedAcknowledged },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = savedAcknowledged,
                                onCheckedChange = { savedAcknowledged = it },
                            )
                            Text(
                                text = "Tôi đã lưu bộ mã dự phòng ở nơi an toàn",
                                fontSize = 13.sp,
                                color = NfcColors.TextPrimary,
                            )
                        }

                        SoftActionButton(
                            onClick = onCompleteRecoveryCodes,
                            enabled = savedAcknowledged,
                            minHeightDp = 54,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Tôi đã lưu, vào ứng dụng",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(error: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(NfcColors.DangerBg, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Text(
            text = error,
            color = NfcColors.DangerText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
