package com.nobby.dashboard.ui.widget

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.Division
import com.nobby.dashboard.ui.screen.SectionHeader
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MenuWidget(
    divisions: List<Division>,
    selectedDivision: Division?,
    onSelectDivision: (Division?) -> Unit,
    isLoadingMenu: Boolean,
    menuError: String?,
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SectionHeader(selectedDivision?.name ?: "Pilih Menu")

            AnimatedContent(
                targetState = selectedDivision,
                transitionSpec = {
                    val duration = 420

                    if (targetState != null) {
                        (slideInHorizontally(
                            initialOffsetX = { it / 2 },
                            animationSpec = tween(duration)
                        ) + fadeIn(tween(duration)) + scaleIn(
                            initialScale = 0.95f,
                            animationSpec = tween(duration)
                        )) with
                                (slideOutHorizontally(
                                    targetOffsetX = { -it / 2 },
                                    animationSpec = tween(duration)
                                ) + fadeOut(tween(duration)) + scaleOut(
                                    targetScale = 0.95f,
                                    animationSpec = tween(duration)
                                ))
                    } else {
                        (slideInHorizontally(
                            initialOffsetX = { -it / 2 },
                            animationSpec = tween(duration)
                        ) + fadeIn(tween(duration)) + scaleIn(
                            initialScale = 0.95f,
                            animationSpec = tween(duration)
                        )) with
                                (slideOutHorizontally(
                                    targetOffsetX = { it / 2 },
                                    animationSpec = tween(duration)
                                ) + fadeOut(tween(duration)) + scaleOut(
                                    targetScale = 0.95f,
                                    animationSpec = tween(duration)
                                ))
                    }
                },
                label = "DivisionMenuTransition"
            ) { divisionState ->

                when {

                    isLoadingMenu -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(20.dp)
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    ShimmerBox(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(60.dp)
                                    )
                                    ShimmerBox(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(60.dp)
                                    )
                                }
                            }
                        }
                    }

                    menuError != null -> {
                        Text(menuError, color = MaterialTheme.colorScheme.error)
                    }

                    divisionState == null -> {

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            modifier = Modifier.heightIn(min = 120.dp, max = 420.dp)
                        ) {
                            items(divisions.size) { index ->
                                val division = divisions[index]

                                ActionCard(
                                    title = division.name
                                ) {
                                    onSelectDivision(division)
                                }
                            }
                        }
                    }

                    else -> {

                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Button(
                                onClick = { onSelectDivision(null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Default.ArrowBack, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kembali ke Pilih Divisi")
                            }

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 12.dp),
                                modifier = Modifier.heightIn(min = 120.dp, max = 420.dp)
                            ) {
                                items(divisionState.menus.size) { index ->
                                    val menu = divisionState.menus[index]

                                    ActionCard(
                                        title = menu.title
                                    ) {
                                        val intent = Intent(context, WebViewActivity::class.java)
                                        intent.putExtra("url", menu.url)
                                        intent.putExtra("title", menu.title)
                                        context.startActivity(intent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionCard(
    title: String,
    icon: ImageVector? = Icons.Default.ArrowForward,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(150),
        label = "CardScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .scale(scale)
            .clickable {
                pressed = true
                onClick()
            },
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
