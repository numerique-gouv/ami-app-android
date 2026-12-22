package fr.gouv.ami.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import fr.gouv.ami.R
import fr.gouv.ami.ui.theme.AMITheme

@Composable
fun TrustedUrlsRequestDialog(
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
                    painter = painterResource(R.drawable.img_information),
                    contentDescription = null
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.trusted_urls_request_dialog_title),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.trusted_urls_request_dialog_description),
                        fontSize = 16.sp
                    )
                    PrimaryButton(
                        text = stringResource(R.string.common_continue),
                        onClick = {
                            onConfirmation()
                        }
                    )
                    SecondaryButton(
                        text = stringResource(R.string.common_cancel),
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
fun PreviewTrustedUrlsRequestDialog() {
    AMITheme() {
        TrustedUrlsRequestDialog(onDismissRequest = {}, onConfirmation = {})
    }
}