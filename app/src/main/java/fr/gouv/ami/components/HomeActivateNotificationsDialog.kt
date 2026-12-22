package fr.gouv.ami.components

import android.app.AlertDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import fr.gouv.ami.R
import fr.gouv.ami.ui.theme.AMITheme

@Composable
fun HomeActivateNotificationsDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
) {
    Dialog(
        onDismissRequest = {
            onDismissRequest()
        }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.img_notification),
                    contentDescription = null
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.activate_notifications_dialog_message),
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    PrimaryButton(
                        text = stringResource(R.string.activate_notifications_dialog_button_ok_title),
                        onClick = {
                            onConfirmation()
                        }
                    )
                    SecondaryButton(
                        text = stringResource(R.string.activate_notifications_dialog_button_cancel_title),
                        onClick = {
                            onDismissRequest()
                        }
                    )
                }
            }
        }
    }
}

@Composable
@Preview
fun PreviewHomeActivateNotificationsDialog() {
    AMITheme() {
        HomeActivateNotificationsDialog(onDismissRequest = {}, onConfirmation = {})
    }
}