package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.admin.AdminNotifications
import com.example.admin.FcmSender
import com.example.admin.OWNER_EMAIL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private data class AdminDevice(
    val id: String,
    val model: String,
    val appVersion: String,
    val lastSeenMs: Long,
    val fcmToken: String
)

/**
 * Owner-only admin panel. Entry is a subtle settings row; content is
 * shown only when the signed-in Firebase user's email is the owner.
 * Any other account is signed out immediately.
 */
@Composable
fun AdminPanelScreen(onClose: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    var signedInEmail by remember { mutableStateOf(auth.currentUser?.email) }
    val isOwner = signedInEmail.equals(OWNER_EMAIL, ignoreCase = true)

    // A leftover non-owner session never sees panel content.
    LaunchedEffect(Unit) {
        if (signedInEmail != null && !isOwner) {
            auth.signOut()
            signedInEmail = null
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (isOwner) {
            AdminPanelContent(
                onClose = onClose,
                onSignOut = {
                    auth.signOut()
                    signedInEmail = null
                }
            )
        } else {
            AdminLoginContent(
                onClose = onClose,
                onSignedIn = { email -> signedInEmail = email }
            )
        }
    }
}

@Composable
private fun AdminLoginContent(
    onClose: () -> Unit,
    onSignedIn: (String?) -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "لوحة الإدارة",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "الدخول لمالك التطبيق فقط",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("البريد الإلكتروني") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("كلمة المرور") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        error?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(20.dp))
        Button(
            enabled = !busy && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            onClick = {
                busy = true
                error = null
                auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener { task ->
                        busy = false
                        if (task.isSuccessful) {
                            val userEmail = auth.currentUser?.email
                            if (userEmail.equals(OWNER_EMAIL, ignoreCase = true)) {
                                onSignedIn(userEmail)
                            } else {
                                auth.signOut()
                                error = "هذا الحساب غير مصرّح له بالدخول."
                            }
                        } else {
                            error = "تعذّر تسجيل الدخول. تحقق من البريد وكلمة المرور."
                        }
                    }
            }
        ) {
            if (busy) CircularProgressIndicator(modifier = Modifier.height(20.dp))
            else Text("دخول", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
            Text("رجوع")
        }
    }
}

@Composable
private fun AdminPanelContent(
    onClose: () -> Unit,
    onSignOut: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()

    // Notification form
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }
    var notifLink by remember { mutableStateOf("") }
    var sendToAll by remember { mutableStateOf(true) }
    var devices by remember { mutableStateOf<List<AdminDevice>>(emptyList()) }
    var devicesLoading by remember { mutableStateOf(true) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sending by remember { mutableStateOf(false) }
    var notifStatus by remember { mutableStateOf<String?>(null) }

    // FCM sender key (service-account JSON, owner-only Firestore doc)
    var fcmKeyConfigured by remember { mutableStateOf<Boolean?>(null) }
    var fcmKeyInput by remember { mutableStateOf("") }
    var savingFcmKey by remember { mutableStateOf(false) }
    var fcmKeyStatus by remember { mutableStateOf<String?>(null) }

    // Remote config form
    var cfgTitle by remember { mutableStateOf("") }
    var cfgSubtitle by remember { mutableStateOf("") }
    var cfgAnnouncement by remember { mutableStateOf("") }
    var cfgAnnouncementOn by remember { mutableStateOf(false) }
    var cfgColorHex by remember { mutableStateOf("") }
    var cfgUpdateMessage by remember { mutableStateOf("") }
    var cfgUpdateLink by remember { mutableStateOf("") }
    var cfgUpdateVersionCode by remember { mutableStateOf("") }
    var cfgUpdateVersionName by remember { mutableStateOf("") }
    var cfgUpdateApkUrl by remember { mutableStateOf("") }
    var cfgUpdateMandatory by remember { mutableStateOf(false) }
    var savingConfig by remember { mutableStateOf(false) }
    var configStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        db.collection("devices")
            .orderBy("lastSeen", Query.Direction.DESCENDING)
            .limit(200)
            .get()
            .addOnSuccessListener { snapshot ->
                devices = snapshot.documents.map { doc ->
                    AdminDevice(
                        id = doc.id,
                        model = doc.getString("model").orEmpty().ifBlank { "جهاز" },
                        appVersion = doc.getString("appVersion").orEmpty(),
                        lastSeenMs = doc.getTimestamp("lastSeen")?.toDate()?.time ?: 0L,
                        fcmToken = doc.getString("fcmToken").orEmpty()
                    )
                }
                devicesLoading = false
            }
            .addOnFailureListener { devicesLoading = false }

        db.collection("config").document("fcm_sender").get()
            .addOnSuccessListener { doc ->
                fcmKeyConfigured = doc.exists() &&
                    !doc.getString("serviceAccountJson").isNullOrBlank()
            }
            .addOnFailureListener { fcmKeyConfigured = false }

        db.collection("config").document("app").get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    cfgTitle = doc.getString("appTitle").orEmpty()
                    cfgSubtitle = doc.getString("appSubtitle").orEmpty()
                    cfgAnnouncement = doc.getString("announcement").orEmpty()
                    cfgAnnouncementOn = doc.getBoolean("announcementEnabled") ?: false
                    cfgColorHex = doc.getString("primaryColorHex").orEmpty()
                    cfgUpdateMessage = doc.getString("updateMessage").orEmpty()
                    cfgUpdateLink = doc.getString("updateLink").orEmpty()
                    cfgUpdateVersionCode =
                        (doc.getLong("updateVersionCode") ?: 0L).takeIf { it > 0L }?.toString() ?: ""
                    cfgUpdateVersionName = doc.getString("updateVersionName").orEmpty()
                    cfgUpdateApkUrl = doc.getString("updateApkUrl").orEmpty()
                    cfgUpdateMandatory = doc.getBoolean("updateMandatory") ?: false
                }
            }
    }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "لوحة الإدارة",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onClose) { Text("إغلاق") }
            }
        }

        item {
            Text(
                "إرسال إشعار",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        item {
            OutlinedTextField(
                value = notifTitle,
                onValueChange = { notifTitle = it },
                label = { Text("عنوان الإشعار") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = notifBody,
                onValueChange = { notifBody = it },
                label = { Text("نص الإشعار") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = notifLink,
                onValueChange = { notifLink = it },
                label = { Text("رابط عند الضغط (اختياري)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("إرسال إلى الكل", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = sendToAll, onCheckedChange = { sendToAll = it })
            }
        }

        if (!sendToAll) {
            item {
                Text(
                    when {
                        devicesLoading -> "جارٍ تحميل الأجهزة…"
                        devices.isEmpty() -> "لا توجد أجهزة مسجلة بعد."
                        else -> "اختر الأجهزة (${selectedIds.size} محدد من ${devices.size}):"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(devices, key = { it.id }) { device ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = device.id in selectedIds,
                        onCheckedChange = { checked ->
                            selectedIds = if (checked) selectedIds + device.id
                            else selectedIds - device.id
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(device.model, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "آخر ظهور: " +
                                (if (device.lastSeenMs > 0) dateFormat.format(Date(device.lastSeenMs)) else "—") +
                                " • ${device.id.take(8)}" +
                                (if (device.appVersion.isNotBlank()) " • v${device.appVersion}" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
          Column {
            Text(
                "إعداد الإشعارات الفورية (FCM)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                when (fcmKeyConfigured) {
                    true -> "مفتاح الإرسال محفوظ ✅ الإشعارات تصل حتى والتطبيق مغلق تمامًا."
                    false -> "مفتاح الإرسال غير محفوظ بعد. بدونه يصل الإشعار فقط عند فتح التطبيق. " +
                        "للحصول عليه: افتح Firebase Console ثم إعدادات المشروع (⚙️) ثم " +
                        "حسابات الخدمة Service accounts ثم «إنشاء مفتاح خاص جديد» " +
                        "Generate new private key، وافتح الملف المحمّل وانسخ محتواه كاملًا والصقه هنا."
                    null -> "جارٍ التحقق من مفتاح الإرسال…"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = fcmKeyInput,
                onValueChange = { fcmKeyInput = it },
                label = {
                    Text(
                        if (fcmKeyConfigured == true) "استبدال مفتاح الإرسال (الصق JSON هنا)"
                        else "الصق محتوى ملف المفتاح JSON هنا"
                    )
                },
                modifier = Modifier.fillMaxWidth().height(110.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                enabled = !savingFcmKey && fcmKeyInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val pasted = fcmKeyInput.trim()
                    if (!FcmSender.isValidServiceAccount(pasted)) {
                        fcmKeyStatus = "المحتوى الملصق ليس ملف مفتاح صالحًا. انسخ محتوى الملف كاملًا كما هو."
                    } else {
                        savingFcmKey = true
                        fcmKeyStatus = null
                        db.collection("config").document("fcm_sender")
                            .set(
                                mapOf<String, Any>(
                                    "serviceAccountJson" to pasted,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                ),
                                SetOptions.merge()
                            )
                            .addOnSuccessListener {
                                savingFcmKey = false
                                fcmKeyConfigured = true
                                fcmKeyInput = ""
                                fcmKeyStatus = "تم حفظ مفتاح الإرسال ✅"
                            }
                            .addOnFailureListener {
                                savingFcmKey = false
                                fcmKeyStatus = "فشل الحفظ. تحقق من الاتصال وقواعد Firestore."
                            }
                    }
                }
            ) {
                Text(if (savingFcmKey) "جارٍ الحفظ…" else "حفظ مفتاح الإرسال")
            }
            fcmKeyStatus?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }

        item {
            Button(
                enabled = !sending && notifTitle.isNotBlank() && notifBody.isNotBlank() &&
                    (sendToAll || selectedIds.isNotEmpty()),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                onClick = {
                    sending = true
                    notifStatus = null
                    val title = notifTitle.trim()
                    val body = notifBody.trim()
                    val link = notifLink.trim()
                    val toAll = sendToAll
                    val selected = devices.filter { it.id in selectedIds }
                    // Pre-create the doc so its id can ride in the FCM
                    // payload for dedupe against the Firestore listener.
                    val docRef = db.collection("notifications").document()
                    val data = mapOf<String, Any>(
                        "title" to title,
                        "body" to body,
                        "link" to link,
                        "target" to if (toAll) "all" else selectedIds.toList(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "sentBy" to OWNER_EMAIL
                    )
                    docRef.set(data)
                        .addOnSuccessListener {
                            // Firestore doc is the fallback/history;
                            // now the real FCM push that arrives with
                            // the app process killed.
                            db.collection("config").document("fcm_sender").get()
                                .addOnSuccessListener { keyDoc ->
                                    val keyJson = keyDoc.getString("serviceAccountJson")
                                    if (keyJson.isNullOrBlank()) {
                                        sending = false
                                        notifStatus = "حُفظ الإشعار لكن مفتاح الإرسال FCM غير محفوظ، " +
                                            "فسيصل فقط عند فتح التطبيق. احفظ المفتاح في قسم الإعداد أعلاه."
                                    } else {
                                        scope.launch {
                                            val tokens = if (toAll) emptyList()
                                            else selected.map { it.fcmToken }
                                                .filter { it.isNotBlank() }
                                            val missing = if (toAll) 0
                                            else selected.size - tokens.size
                                            val result = FcmSender.send(
                                                serviceAccountJson = keyJson,
                                                title = title,
                                                body = body,
                                                link = link,
                                                notificationId = docRef.id,
                                                topic = if (toAll)
                                                    AdminNotifications.ALL_USERS_TOPIC
                                                else null,
                                                tokens = tokens
                                            )
                                            sending = false
                                            notifStatus = buildString {
                                                if (result.success > 0) {
                                                    append(
                                                        if (toAll) "تم الإرسال الفوري إلى كل المستخدمين ✅"
                                                        else "تم الإرسال الفوري إلى ${result.success} جهاز ✅"
                                                    )
                                                }
                                                if (result.failure > 0) {
                                                    append(" فشل الإرسال إلى ${result.failure}.")
                                                }
                                                if (missing > 0) {
                                                    append(" $missing جهاز بلا رمز إشعارات بعد، سيصله عند فتح التطبيق.")
                                                }
                                                if (result.errors.isNotEmpty()) {
                                                    append(" ")
                                                    append(result.errors.joinToString(" | "))
                                                }
                                            }
                                            if (result.success > 0) {
                                                notifTitle = ""
                                                notifBody = ""
                                                notifLink = ""
                                            }
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    sending = false
                                    notifStatus = "حُفظ الإشعار لكن تعذّرت قراءة مفتاح الإرسال FCM."
                                }
                        }
                        .addOnFailureListener {
                            sending = false
                            notifStatus = "فشل الإرسال. تحقق من الاتصال وقواعد Firestore."
                        }
                }
            ) {
                Text(if (sending) "جارٍ الإرسال…" else "إرسال الإشعار", fontWeight = FontWeight.Bold)
            }
            notifStatus?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }

        item { HorizontalDivider() }

        item {
            Text(
                "التحكم في محتوى التطبيق",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "اترك الحقل فارغًا لاستعمال النص الأصلي في التطبيق.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            OutlinedTextField(
                value = cfgTitle,
                onValueChange = { cfgTitle = it },
                label = { Text("اسم التطبيق في الشاشة الرئيسية") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = cfgSubtitle,
                onValueChange = { cfgSubtitle = it },
                label = { Text("النص تحت الاسم") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = cfgAnnouncement,
                onValueChange = { cfgAnnouncement = it },
                label = { Text("شريط إعلان في الشاشة الرئيسية") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("إظهار شريط الإعلان", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = cfgAnnouncementOn, onCheckedChange = { cfgAnnouncementOn = it })
            }
        }
        item {
            OutlinedTextField(
                value = cfgColorHex,
                onValueChange = { cfgColorHex = it },
                label = { Text("اللون الأساسي بصيغة HEX مثال: 0E5A47") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item { HorizontalDivider() }
        item {
            val ctx = LocalContext.current
            Text(
                "التحديثات",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "عند إدخال رقم إصدار أكبر من إصدار المستخدم مع رابط APK، تظهر له نافذة " +
                    "«يتوفر تحديث جديد» عند فتح التطبيق ويحمّل التحديث من داخله. " +
                    "إصدار هذا التطبيق الحالي: " +
                    "${com.example.update.AppUpdateChecker.currentVersionName(ctx)} " +
                    "(رقم ${com.example.update.AppUpdateChecker.currentVersionCode(ctx)}). " +
                    "اترك رقم الإصدار فارغًا لإيقاف نافذة التحديث.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            OutlinedTextField(
                value = cfgUpdateVersionCode,
                onValueChange = { cfgUpdateVersionCode = it.filter { c -> c.isDigit() } },
                label = { Text("رقم إصدار التحديث (versionCode)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = cfgUpdateVersionName,
                onValueChange = { cfgUpdateVersionName = it },
                label = { Text("اسم إصدار التحديث مثال: 1.19") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = cfgUpdateApkUrl,
                onValueChange = { cfgUpdateApkUrl = it },
                label = { Text("رابط تحميل APK") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = cfgUpdateMessage,
                onValueChange = { cfgUpdateMessage = it },
                label = { Text("ما الجديد في هذا التحديث (سطر لكل نقطة)") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تحديث إجباري (لا يمكن تأجيله)", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = cfgUpdateMandatory, onCheckedChange = { cfgUpdateMandatory = it })
            }
        }
        item {
            OutlinedTextField(
                value = cfgUpdateLink,
                onValueChange = { cfgUpdateLink = it },
                label = { Text("رابط إضافي في الإعدادات (اختياري)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Button(
                enabled = !savingConfig,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                onClick = {
                    savingConfig = true
                    configStatus = null
                    val data = mapOf<String, Any>(
                        "appTitle" to cfgTitle.trim(),
                        "appSubtitle" to cfgSubtitle.trim(),
                        "announcement" to cfgAnnouncement.trim(),
                        "announcementEnabled" to cfgAnnouncementOn,
                        "primaryColorHex" to cfgColorHex.trim().removePrefix("#"),
                        "updateMessage" to cfgUpdateMessage.trim(),
                        "updateLink" to cfgUpdateLink.trim(),
                        "updateVersionCode" to (cfgUpdateVersionCode.trim().toLongOrNull() ?: 0L),
                        "updateVersionName" to cfgUpdateVersionName.trim(),
                        "updateApkUrl" to cfgUpdateApkUrl.trim(),
                        "updateMandatory" to cfgUpdateMandatory
                    )
                    db.collection("config").document("app")
                        .set(data, SetOptions.merge())
                        .addOnSuccessListener {
                            savingConfig = false
                            configStatus = "تم الحفظ ✅ يصل التغيير للمستخدمين مباشرة."
                        }
                        .addOnFailureListener {
                            savingConfig = false
                            configStatus = "فشل الحفظ. تحقق من الاتصال وقواعد Firestore."
                        }
                }
            ) {
                Text(if (savingConfig) "جارٍ الحفظ…" else "حفظ التغييرات", fontWeight = FontWeight.Bold)
            }
            configStatus?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }

        item { HorizontalDivider() }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تسجيل الخروج")
            }
        }
    }
}
