package rigatoni534.apps.PastaPlayer.presentation.components

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import rigatoni534.apps.PastaPlayer.R
import rigatoni534.apps.PastaPlayer.ui.theme.GoogleSansRounded
import racra.compose.smooth_corner_rect_library.AbsoluteSmoothCornerShape

data class SignOffNoticeUiModel(
    val enabled: Boolean,
    val title: String,
    val body: String,
    val caption: String,
    val downloadUrl: String?,
    val downloadActionLabel: String,
    val closeActionLabel: String,
)

object SignOffNoticeDefaults {
    const val LOCAL_PREVIEW_ENABLED = false
    const val DOWNLOAD_URL = "https://rigatoni534.github.io/PastaPlayer-Redux/#download"

    fun localizedTemplate(context: Context): SignOffNoticeUiModel =
        SignOffNoticeUiModel(
            enabled = false,
            title = context.getString(R.string.sign_off_notice_title),
            body = context.getString(R.string.sign_off_notice_body),
            caption = context.getString(R.string.sign_off_notice_caption),
            downloadUrl = DOWNLOAD_URL,
            downloadActionLabel = context.getString(R.string.sign_off_notice_download),
            closeActionLabel = context.getString(R.string.sign_off_notice_close),
        )
}

private val SignOffCardShape = AbsoluteSmoothCornerShape(
    cornerRadiusTL = 30.dp,
    cornerRadiusTR = 30.dp,
    cornerRadiusBL = 30.dp,
    cornerRadiusBR = 30.dp,
    smoothnessAsPercentTL = 60,
    smoothnessAsPercentTR = 60,
    smoothnessAsPercentBL = 60,
    smoothnessAsPercentBR = 60,
)

private val SignOffActionShape = AbsoluteSmoothCornerShape(18.dp, 60)

private val SignOffImageShape = AbsoluteSmoothCornerShape(16.dp, 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignOffNoticeDialog(
    notice: SignOffNoticeUiModel,
    onDismiss: () -> Unit,
    onDownload: (String) -> Unit,
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = SignOffCardShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
        ) {
            SignOffNoticeContent(
                notice = notice,
                showClose = true,
                onClose = onDismiss,
                onDownload = onDownload,
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        }
    }
}

/** Permanent section used at the top of the changelog sheet. */
@Composable
fun SignOffNoticeSection(
    notice: SignOffNoticeUiModel,
    onDownload: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SignOffCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 8.dp,
    ) {
        SignOffNoticeContent(
            notice = notice,
            showClose = false,
            onClose = {},
            onDownload = onDownload,
        )
    }
}

@Composable
private fun SignOffNoticeContent(
    notice: SignOffNoticeUiModel,
    showClose: Boolean,
    onClose: () -> Unit,
    onDownload: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasDownloadLink = !notice.downloadUrl.isNullOrBlank()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.20f),
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                ),
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.pastaplay_base_monochrome),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(26.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.playstore_dialog_app_name),
                    fontFamily = GoogleSansRounded,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.sign_off_notice_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = notice.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        Text(
            text = notice.body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Image(
                painter = painterResource(id = R.drawable.sign_off),
                contentDescription = stringResource(R.string.sign_off_notice_image_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(96.dp)
                    .size(96.dp)
                    .clip(SignOffImageShape),
            )
            Text(
                text = notice.caption,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (showClose) {
                FilledTonalButton(
                    onClick = onClose,
                    shape = SignOffActionShape,
                ) {
                    Text(
                        text = notice.closeActionLabel,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Button(
                onClick = {
                    notice.downloadUrl?.takeIf { it.isNotBlank() }?.let(onDownload)
                },
                enabled = hasDownloadLink,
                shape = SignOffActionShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.rounded_arrow_forward_24),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = notice.downloadActionLabel,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
