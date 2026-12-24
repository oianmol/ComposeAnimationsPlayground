package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.baseio.common.*
import dev.baseio.composeplayground.ui.animations.BackgroundImageGithub
import dev.baseio.composeplayground.ui.animations.GithubAvatar
import dev.baseio.composeplayground.ui.theme.Typography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/** Sheet height (dp) while a page is at rest, and how much it dips (dp) mid-swipe. */
private const val SheetBaseHeightDp = 400
private const val SheetHeightDeltaDp = 60

/**
 * A Compose port of a Flutter onboarding screen ("Find Trending GitHub repositories"):
 * the Octocat floats over a background while a [BottomSheetScaffold] hosts a two-page
 * [HorizontalPager]. As you swipe between pages the sheet height, the "Get Started" button
 * width/position and the "Sign in" hint alpha are all interpolated from the pager's
 * scroll offset, so the chrome morphs continuously with the gesture.
 *
 * Techniques: rememberInfiniteTransition (floating avatar), pager-offset-driven animation
 * via `PagerState.currentPageOffset`, programmatic `animateScrollToPage`/`scrollToPage`,
 * and expanding a bottom sheet from a [LaunchedEffect] on first composition.
 *
 * Interaction: swipe the sheet's pager, or tap "Get Started" / the back arrow.
 */
@OptIn(ExperimentalMaterialApi::class, ExperimentalPagerApi::class)
@Composable
fun RandomFlutterCopy() {

    val infiniteTransition = rememberInfiniteTransition()
    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState()

    val offY by infiniteTransition.animateFloat(
        initialValue = 150f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            repeatMode = RepeatMode.Reverse,
            animation = tween(durationMillis = 1500, easing = LinearOutSlowInEasing)
        )
    )

    val scope = rememberCoroutineScope()

    // Open the sheet once when the screen first appears.
    LaunchedEffect(key1 = true, block = {
        if (bottomSheetScaffoldState.bottomSheetState.isCollapsed) {
            bottomSheetScaffoldState.bottomSheetState.expand()
        } else {
            bottomSheetScaffoldState.bottomSheetState.collapse()
        }
    })
    val pagerState = rememberPagerState()

    // How "settled" the pager is: 1 when a page is at rest, 0.5 halfway through a swipe.
    // Everything below is derived from it, so the chrome morphs in step with the gesture.
    // (Previously every composed page wrote these values from its own offset; mid-swipe the
    // two visible pages wrote opposite values and the last writer won, which made them jitter.)
    val settled by remember {
        derivedStateOf { 1f - pagerState.currentPageOffset.absoluteValue }
    }
    val height = SheetBaseHeightDp - (1 - settled) * SheetHeightDeltaDp
    val buttonBottomOffset = 32 + settled * 48
    val getStartedWidth = 120 + settled * 12
    // Alpha of the "Sign in" hint: 1 when a page is settled, fading out mid-swipe.
    val signInAlpha = settled

    BottomSheetScaffold(
        sheetContent = {
            Box(modifier = Modifier) {
                HorizontalPager(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height.dp),
                    count = 2, state = pagerState,
                ) { page ->
                    when (page) {
                        0 -> {
                            IntroPage(
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .padding(top = 24.dp, start = 12.dp)
                            )
                        }

                        1 -> {
                            CreateAccountPage(
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .padding(top = 24.dp, start = 12.dp)
                            ) {
                                scope.launch {
                                    pagerState.scrollToPage(0)
                                }
                            }
                        }
                    }
                }

                GetStartedButton(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .width(getStartedWidth.dp)
                        .padding(
                            end = 16.dp,
                            bottom = buttonBottomOffset.dp
                        ),
                    pagerState,
                    scope
                )

                Text(
                    text = "Already have an account ? Sign in...",
                    style = Typography.subtitle1.copy(color = Color.Gray),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .alpha(signInAlpha)
                )
            }
        },
        sheetShape = RoundedCornerShape(topStartPercent = 15, topEndPercent = 15),
        sheetBackgroundColor = Color.White,
        scaffoldState = bottomSheetScaffoldState,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background)
        ) {
            BackgroundImageGithub(bgImageScaleFactor = 1f)
            GithubAvatar(githubAvatarX = 80f, githubAvatarY = offY)
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
private fun GetStartedButton(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    scope: CoroutineScope,
) {
    Box(
        modifier = modifier
            .clickable {
                scope.launch {
                    pagerState.animateScrollToPage(1)
                }
            }
            .background(
                Brush.linearGradient(
                    colorStops = arrayOf(
                        Pair(
                            0.4f,
                            Color(239, 104, 80)
                        ),
                        Pair(
                            0.8f,
                            Color(139, 33, 146)
                        )
                    )
                ), shape = RoundedCornerShape(42)
            ),
    ) {

        Text(
            text = "Get Started",
            style = TextStyle(color = Color.White),
            modifier = Modifier.padding(16.dp)
        )

    }
}

@Composable
private fun CreateAccountPage(modifier: Modifier = Modifier, backPressed: () -> Unit) {

    Column(modifier) {
        Row {
            IconButton({
                backPressed()
            }) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.Black)
            }
            Text(
                text = "Create an account",
                style = Typography.h4.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        EmailField()
        EmailField()
    }
}

@Composable
private fun EmailField() {

    var email by remember {
        mutableStateOf("")
    }

    TextField(
        value = email,
        onValueChange = {
            email = it
        },
        Modifier
            .fillMaxWidth(), label = {
            Text(
                text = "Email",
                style = MaterialTheme.typography.body2.copy(color = Color.Black)
            )
        },
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next, keyboardType = KeyboardType.Email
        ),
        keyboardActions = KeyboardActions(
            onNext = {
            },
        ),
        leadingIcon = {
            Image(
                imageVector = Icons.Default.Email,
                contentDescription = "Email"
            )
        },
        colors = TextFieldDefaults.textFieldColors(
            backgroundColor = Color.White,
        ),
        maxLines = 1,
        singleLine = true
    )
}

@Composable
private fun IntroPage(modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = "Find Trending\nGithub repositories",
            style = Typography.h4.copy(
                fontWeight = FontWeight.Bold,
                color = Color.Black
            ),
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Text(
            text = "Get Involved with open-source code.",
            style = Typography.h6.copy(color = Color.Gray),
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
fun RandomFlutterCopyPreview() {
    MaterialTheme() {
        RandomFlutterCopy()
    }
}
