
package com.example.spot.spot.ui.items

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.spot.AppContainer
import com.example.spot.core.PhotoStorage
import com.example.spot.spot.data.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SpotList(
    spots: List<Spot>,
    onItem: (String) -> Unit
) {

    val session by AppContainer.authRepository.state.collectAsStateWithLifecycle()
    val owner = session?.owner

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {

        itemsIndexed(
            items = spots,
            key = { _, spot -> spot._id }
        ) { index, spot ->

            AnimatedSpotCard(
                spot = spot,
                owner = owner,
                index = index,
                onClick = {
                    onItem(spot._id)
                }
            )
        }
    }
}

@Composable
private fun AnimatedSpotCard(
    spot: Spot,
    owner: String?,
    index: Int,
    onClick: () -> Unit
) {

    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    // Incarcam fotografia locala inclusiv la revenirea din editare
    val photo by produceState<Bitmap?>(
        initialValue = null,
        key1 = owner,
        key2 = spot._id,
        key3 = lifecycle
    ) {

        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {

            value = withContext(Dispatchers.IO) {

                owner?.let {
                    PhotoStorage.load(
                        context,
                        it,
                        spot._id
                    )
                }
            }
        }
    }

    // Animatie progresiva la aparitia cardurilor
    var visible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        delay(
            index.coerceAtMost(6) * 90L
        )

        visible = true
    }

    // Detectam apasarea cardului
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val pressed by interactionSource
        .collectIsPressedAsState()

    // Animatie elastica la apasare
    val cardScale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "cardScale"
    )

    AnimatedVisibility(
        visible = visible,

        enter = fadeIn(
            animationSpec = tween(450)
        ) + slideInVertically(
            animationSpec = tween(450),
            initialOffsetY = { it / 3 }
        ) + scaleIn(
            initialScale = 0.90f,
            animationSpec = tween(450)
        ),

        exit = fadeOut(
            animationSpec = tween(200)
        ) + shrinkVertically()
    ) {

        Card(
            onClick = onClick,

            interactionSource = interactionSource,

            modifier = Modifier
                .fillMaxWidth()
                .scale(cardScale)
                .animateContentSize(),

            shape = RoundedCornerShape(20.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),

            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {

                // Tranzitie intre placeholder si fotografie
                Crossfade(
                    targetState = photo,
                    animationSpec = tween(500),
                    label = "photoCrossfade"
                ) { bitmap ->

                    if (bitmap != null) {

                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = spot.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                    } else {

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFFE1DEFF),
                                            Color(0xFFC0D8FF)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "⌖",
                                style = MaterialTheme
                                    .typography.displayMedium,

                                color = MaterialTheme
                                    .colorScheme.primary
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = spot.name +
                            if (spot.isFavorite) "  ★" else "",

                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                if (spot.pending != 0) {
                    Text("Pending sync", color = Color(0xFFB45309), style = MaterialTheme.typography.labelMedium)
                }

                Text(
                    text = spot.category,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = spot.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
