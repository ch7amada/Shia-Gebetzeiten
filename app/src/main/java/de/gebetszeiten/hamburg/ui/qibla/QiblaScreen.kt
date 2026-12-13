package de.gebetszeiten.hamburg.ui.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.gebetszeiten.hamburg.R
import de.gebetszeiten.hamburg.calculation.QiblaStatus
import de.gebetszeiten.hamburg.ui.theme.HeroShape
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class CompassReading(
    val trueHeadingDegrees: Float? = null,
    val sensorAvailable: Boolean = false,
    val needsCalibration: Boolean = false
)

@Composable
fun QiblaScreen(
    viewModel: QiblaViewModel,
    onOpenLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val location = state.location
    val compass = rememberCompassReading(
        context = context,
        lifecycleOwner = lifecycleOwner,
        latitude = location?.latitude,
        longitude = location?.longitude
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            location == null || state.result == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.empty_location_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onOpenLocation) {
                        Text(text = stringResource(R.string.action_choose_location))
                    }
                }
            }

            else -> {
                val result = state.result!!
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.nav_qibla),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = location.displayTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    when (result.status) {
                        QiblaStatus.AT_KAABA -> {
                            QiblaNoticeCard(
                                title = stringResource(R.string.qibla_at_kaaba_title),
                                body = stringResource(R.string.qibla_at_kaaba_desc),
                                isWarning = false
                            )
                        }

                        QiblaStatus.AT_ANTIPODE -> {
                            QiblaNoticeCard(
                                title = stringResource(R.string.qibla_antipode_title),
                                body = stringResource(R.string.qibla_antipode_desc),
                                isWarning = false
                            )
                        }

                        QiblaStatus.VALID -> {
                            val bearing = result.bearingDegrees!!
                            val heading = compass.trueHeadingDegrees
                            val relativeAngle = if (heading != null) {
                                ((bearing.toFloat() - heading) + 360f) % 360f
                            } else {
                                bearing.toFloat()
                            }
                            val isAligned = heading != null &&
                                (relativeAngle <= 5f || relativeAngle >= 355f)

                            // Hero numeric card
                            Surface(
                                shape = HeroShape,
                                color = if (isAligned) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                contentColor = if (isAligned) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.qibla_bearing_label),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = String.format(Locale.US, "%.1f°", bearing),
                                            style = MaterialTheme.typography.displayMedium
                                        )
                                    }
                                    Text(
                                        text = stringResource(
                                            R.string.qibla_distance_km,
                                            result.distanceKm.toInt()
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LocalContentColor.current.copy(alpha = 0.78f)
                                    )
                                    if (isAligned) {
                                        Text(
                                            text = stringResource(R.string.qibla_aligned_label),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Compass Dial
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    QiblaCompassDial(
                                        qiblaBearingDegrees = bearing.toFloat(),
                                        deviceHeadingDegrees = heading,
                                        isAligned = isAligned,
                                        modifier = Modifier.size(250.dp)
                                    )

                                    if (heading != null) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = stringResource(
                                                    R.string.qibla_device_heading,
                                                    heading.toInt()
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = stringResource(R.string.qibla_static_fallback_hint),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            if (!compass.sensorAvailable) {
                                QiblaNoticeCard(
                                    title = stringResource(R.string.qibla_no_sensor_title),
                                    body = stringResource(R.string.qibla_no_sensor_desc),
                                    isWarning = false
                                )
                            } else if (compass.needsCalibration) {
                                QiblaNoticeCard(
                                    title = stringResource(R.string.qibla_calibration_title),
                                    body = stringResource(R.string.qibla_calibration_desc),
                                    isWarning = true
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun QiblaNoticeCard(
    title: String,
    body: String,
    isWarning: Boolean
) {
    val containerColor = if (isWarning) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = if (isWarning) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (isWarning) Icons.Rounded.WarningAmber else Icons.Rounded.Info,
                contentDescription = null
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun QiblaCompassDial(
    qiblaBearingDegrees: Float,
    deviceHeadingDegrees: Float?,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    val ringColor = MaterialTheme.colorScheme.outlineVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val northColor = MaterialTheme.colorScheme.error
    val pointerColor = if (isAligned) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    val centerColor = MaterialTheme.colorScheme.onSurface

    val dialRotation = -(deviceHeadingDegrees ?: 0f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 10.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer ring
            drawCircle(
                color = ringColor,
                radius = radius,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )

            // Rotating compass rose (rotates with device heading if live sensor active)
            rotate(degrees = dialRotation, pivot = center) {
                for (deg in 0 until 360 step 15) {
                    val isCardinal = deg % 90 == 0
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val inner = radius - if (isCardinal) 18.dp.toPx() else 9.dp.toPx()
                    val start = Offset(
                        center.x + (inner * cos(rad)).toFloat(),
                        center.y + (inner * sin(rad)).toFloat()
                    )
                    val end = Offset(
                        center.x + (radius * cos(rad)).toFloat(),
                        center.y + (radius * sin(rad)).toFloat()
                    )
                    drawLine(
                        color = if (deg == 0) northColor else tickColor.copy(alpha = if (isCardinal) 0.9f else 0.45f),
                        start = start,
                        end = end,
                        strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Qibla needle pointing to bearing relative to Geographic North
                rotate(degrees = qiblaBearingDegrees, pivot = center) {
                    val needlePath = Path().apply {
                        moveTo(center.x, center.y - radius + 22.dp.toPx())
                        lineTo(center.x - 11.dp.toPx(), center.y + 12.dp.toPx())
                        lineTo(center.x, center.y + 2.dp.toPx())
                        lineTo(center.x + 11.dp.toPx(), center.y + 12.dp.toPx())
                        close()
                    }
                    drawPath(path = needlePath, color = pointerColor)
                }
            }

            // Center pivot
            drawCircle(
                color = centerColor,
                radius = 5.dp.toPx(),
                center = center
            )
        }
    }
}

@Composable
private fun rememberCompassReading(
    context: Context,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    latitude: Double?,
    longitude: Double?
): CompassReading {
    var heading by remember { mutableStateOf<Float?>(null) }
    var sensorAvailable by remember { mutableStateOf(false) }
    var accuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var smoothedSin by remember { mutableFloatStateOf(0f) }
    var smoothedCos by remember { mutableFloatStateOf(1f) }
    var hasSample by remember { mutableStateOf(false) }

    val declination = remember(latitude, longitude) {
        if (latitude != null && longitude != null) {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } else {
            0f
        }
    }

    DisposableEffect(context, lifecycleOwner, declination) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val useRotationVector = rotationSensor != null
        val useFallbackPair = !useRotationVector && accelSensor != null && magSensor != null
        sensorAvailable = useRotationVector || useFallbackPair

        val accelValues = FloatArray(3)
        val magValues = FloatArray(3)
        var hasAccel = false
        var hasMag = false
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        fun getDisplayRotation(): Int {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                runCatching { context.display.rotation }.getOrNull() ?: Surface.ROTATION_0
            } else {
                @Suppress("DEPRECATION")
                val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                @Suppress("DEPRECATION")
                wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
            }
        }

        fun updateHeadingFromMatrix(matrix: FloatArray) {
            val (axisX, axisY) = when (getDisplayRotation()) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(matrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            val magneticAzimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
            val trueAzimuthDeg = (magneticAzimuthDeg + declination + 360f) % 360f

            // Circular low-pass smoothing (avoids 359° -> 0° wrap-around jumps)
            val rad = Math.toRadians(trueAzimuthDeg.toDouble())
            val s = sin(rad).toFloat()
            val c = cos(rad).toFloat()
            if (!hasSample) {
                smoothedSin = s
                smoothedCos = c
                hasSample = true
            } else {
                val alpha = 0.18f
                smoothedSin = smoothedSin + alpha * (s - smoothedSin)
                smoothedCos = smoothedCos + alpha * (c - smoothedCos)
            }
            val smoothedDeg = ((Math.toDegrees(kotlin.math.atan2(smoothedSin.toDouble(), smoothedCos.toDouble())) + 360.0) % 360.0).toFloat()
            if (heading == null || abs(smoothedDeg - (heading ?: 0f)) >= 0.4f) {
                heading = smoothedDeg
            }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        updateHeadingFromMatrix(rotationMatrix)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, accelValues, 0, 3)
                        hasAccel = true
                        if (hasMag && SensorManager.getRotationMatrix(rotationMatrix, null, accelValues, magValues)) {
                            updateHeadingFromMatrix(rotationMatrix)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, magValues, 0, 3)
                        hasMag = true
                        if (hasAccel && SensorManager.getRotationMatrix(rotationMatrix, null, accelValues, magValues)) {
                            updateHeadingFromMatrix(rotationMatrix)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, newAccuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    accuracy = newAccuracy
                }
            }
        }

        fun register() {
            if (sensorManager == null) return
            if (useRotationVector) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else if (useFallbackPair) {
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        fun unregister() {
            sensorManager?.unregisterListener(listener)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> unregister()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            register()
        }

        onDispose {
            unregister()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return CompassReading(
        trueHeadingDegrees = heading,
        sensorAvailable = sensorAvailable,
        needsCalibration = sensorAvailable && accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
    )
}
