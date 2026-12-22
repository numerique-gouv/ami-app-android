package fr.gouv.ami.home

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.gouv.ami.R
import fr.gouv.ami.global.BaseScreen
import fr.gouv.ami.ui.theme.AMITheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FranceConnectionScreen(onFcClick: () -> Unit, onHelpClick: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    BaseScreen(viewModel = viewModel()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_application),
                    contentDescription = "image d'application"
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    text = stringResource(R.string.home_title)
                )
                Text(
                    modifier = Modifier.padding(
                        bottom = 24.dp
                    ),
                    text = stringResource(R.string.franceConnexion_subtitle),
                    fontSize = 14.sp
                )
                Text(
                    buildAnnotatedString {
                        append("${stringResource(R.string.cgu_part1)} ")
                        withLink(
                            LinkAnnotation.Url(
                                "https://www.service-public.gouv.fr/P10426",
                                TextLinkStyles(
                                    style = SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                )
                            )
                        ) {
                            append(stringResource(R.string.cgu_link))
                        }
                        append(" ${stringResource(R.string.cgu_part2)}")
                    },
                    modifier = Modifier.padding(
                        bottom = 24.dp
                    ),
                    //text = stringResource(R.string.cgu_link),
                    fontSize = 14.sp
                )
                Button(
                    onClick = onFcClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Image(
                        painterResource(R.drawable.franceconnect_btn_principal),
                        contentDescription = "franceConnect button"
                    )
                }
                TextButton(
                    onClick = { uriHandler.openUri("https://franceconnect.gouv.fr/") }
                ) {
                    Text(
                        fontSize = 14.sp,
                        textDecoration = TextDecoration.Underline,
                        text = stringResource(R.string.FC_button_description)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                TextButton(
                    onClick = {
                        onHelpClick()
                    }
                ) {
                    Text(
                        fontSize = 16.sp,
                        textDecoration = TextDecoration.Underline,
                        text = stringResource(R.string.cannot_connect)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewFranceConnectionScreenLight() {
    AMITheme {
        FranceConnectionScreen(onFcClick = {}, onHelpClick = {})
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewFranceConnectionScreenDark() {
    AMITheme {
        FranceConnectionScreen(onFcClick = {}, onHelpClick = {})
    }
}