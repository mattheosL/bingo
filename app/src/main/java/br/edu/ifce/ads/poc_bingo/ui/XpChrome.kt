package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import br.edu.ifce.ads.poc_bingo.ui.theme.XpBlack
import br.edu.ifce.ads.poc_bingo.ui.theme.XpDark
import br.edu.ifce.ads.poc_bingo.ui.theme.XpDefaultBorder
import br.edu.ifce.ads.poc_bingo.ui.theme.XpDisabled
import br.edu.ifce.ads.poc_bingo.ui.theme.XpEtched
import br.edu.ifce.ads.poc_bingo.ui.theme.XpFace
import br.edu.ifce.ads.poc_bingo.ui.theme.XpGray
import br.edu.ifce.ads.poc_bingo.ui.theme.XpSelection
import br.edu.ifce.ads.poc_bingo.ui.theme.XpTitleShadow
import br.edu.ifce.ads.poc_bingo.ui.theme.XpTitleTop
import br.edu.ifce.ads.poc_bingo.ui.theme.XpWhite
import br.edu.ifce.ads.poc_bingo.ui.theme.letterColor

val XpFont = FontFamily.SansSerif

private enum class CaptionKind { Minimize, Close }

@Composable
fun XpTitleBar(
    title: String,
    onClose: () -> Unit,
    onMinimize: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .drawBehind { drawTitleGradient() }
            .padding(start = 6.dp, end = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XpProgramIcon()
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp),
        ) {
            Text(
                text = title,
                color = XpTitleShadow,
                fontFamily = XpFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.offset(1.dp, 1.dp),
            )
            Text(
                text = title,
                color = XpWhite,
                fontFamily = XpFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onMinimize != null) {
            XpCaptionButton(CaptionKind.Minimize, onMinimize)
            Box(Modifier.width(2.dp))
        }
        XpCaptionButton(CaptionKind.Close, onClose)
    }
}

@Composable
fun XpMenuBar(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .background(XpFace)
            .drawBehind {
                val px = 1.dp.toPx()
                drawRect(
                    XpEtched,
                    topLeft = Offset(0f, size.height - px),
                    size = Size(size.width, px),
                )
            },
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun XpMenu(
    label: String,
    expanded: Boolean,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    items: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier.fillMaxHeight(),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            color = if (expanded) XpWhite else XpBlack,
            fontFamily = XpFont,
            fontSize = 14.sp,
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onExpand,
                )
                .background(if (expanded) XpSelection else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
        if (expanded) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(0, with(density) { 28.dp.roundToPx() }),
                onDismissRequest = onDismiss,
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .drawBehind { drawRaised(XpFace) }
                        .padding(2.dp),
                    content = items,
                )
            }
        }
    }
}

@Composable
fun XpMenuItem(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val highlight = pressed && enabled
    Text(
        text = label,
        color = when {
            !enabled -> XpDisabled
            highlight -> XpWhite
            else -> XpBlack
        },
        fontFamily = XpFont,
        fontSize = 14.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .background(if (highlight) XpSelection else Color.Transparent)
            .padding(horizontal = 22.dp, vertical = 7.dp),
    )
}

@Composable
fun XpMenuSeparator() {
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp, vertical = 3.dp)
            .fillMaxWidth()
            .height(2.dp)
            .drawBehind {
                val px = 1.dp.toPx()
                drawRect(XpEtched, size = Size(size.width, px))
                drawRect(XpWhite, topLeft = Offset(0f, px), size = Size(size.width, px))
            },
    )
}

@Composable
fun XpGroupBox(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind { drawEtched() }
                .padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
        Text(
            text = title,
            color = XpBlack,
            fontFamily = XpFont,
            fontSize = 13.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 10.dp, y = (-8).dp)
                .background(XpFace)
                .padding(horizontal = 4.dp),
        )
    }
}

@Composable
fun XpButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    primary: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val clickable = enabled && !loading
    val shift = if (pressed && clickable) 1.dp else 0.dp
    val shown = if (loading) "Aguarde…" else label
    Box(
        modifier = modifier
            .then(
                if (primary && enabled) {
                    Modifier.border(2.dp, XpDefaultBorder)
                } else {
                    Modifier.padding(2.dp)
                },
            )
            .height(36.dp)
            .drawBehind { drawRaised(XpFace, pressed = pressed && clickable) }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = clickable,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (!enabled) {
            Text(
                text = shown,
                color = XpWhite,
                fontFamily = XpFont,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(1.dp, 1.dp),
            )
        }
        Text(
            text = shown,
            color = if (enabled) XpBlack else XpDisabled,
            fontFamily = XpFont,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .offset(shift, shift),
        )
    }
}

@Composable
fun XpStatusBar(start: String, end: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .background(XpFace)
            .drawBehind {
                val px = 1.dp.toPx()
                drawRect(XpEtched, size = Size(size.width, px))
                drawRect(XpWhite, topLeft = Offset(0f, px), size = Size(size.width, px))
            }
            .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XpStatusField(start, Modifier.weight(1f))
        XpStatusField(end, Modifier.width(96.dp))
    }
}

@Composable
fun XpMessageBox(
    title: String,
    headline: String,
    message: String,
    confirmLabel: String = "OK",
    onConfirm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .drawBehind { drawRaised(XpFace) }
            .padding(3.dp),
    ) {
        XpTitleBar(title = title, onClose = onConfirm)
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                XpInfoIcon()
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = headline,
                        color = XpBlack,
                        fontFamily = XpFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                    Text(
                        text = message,
                        color = XpBlack,
                        fontFamily = XpFont,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                XpButton(
                    label = confirmLabel,
                    onClick = onConfirm,
                    modifier = Modifier.width(96.dp),
                    primary = true,
                )
            }
        }
    }
}

@Composable
private fun XpStatusField(text: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .drawBehind { drawSunken(XpFace) }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            color = XpBlack,
            fontFamily = XpFont,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun XpProgramIcon() {
    androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
        drawRect(XpWhite)
        drawRect(XpTitleShadow, style = Stroke(1.dp.toPx()))
        val inset = 2.dp.toPx()
        val gap = 1.dp.toPx()
        val cell = (size.width - inset * 2 - gap * 4) / 5f
        val top = inset
        listOf("B", "I", "N", "G", "O").forEachIndexed { index, letter ->
            drawRect(
                color = letterColor(letter),
                topLeft = Offset(inset + index * (cell + gap), top),
                size = Size(cell, size.height - inset * 2),
            )
        }
    }
}

@Composable
private fun XpInfoIcon() {
    Box(
        modifier = Modifier
            .size(32.dp)
            .drawBehind {
                drawCircle(Color(0xFF0054E3))
                drawCircle(
                    color = Color(0xFF7EB6FF),
                    radius = size.minDimension * 0.28f,
                    center = Offset(size.width * 0.38f, size.height * 0.34f),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "i",
            color = XpWhite,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )
    }
}

@Composable
private fun XpCaptionButton(kind: CaptionKind, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = Modifier
            .size(width = 24.dp, height = 22.dp)
            .drawBehind {
                val gradient = when (kind) {
                    CaptionKind.Close -> Brush.verticalGradient(
                        listOf(Color(0xFFF0A090), Color(0xFFD84A32), Color(0xFFC42B1C), Color(0xFF9A1A0C)),
                    )
                    CaptionKind.Minimize -> Brush.verticalGradient(
                        listOf(Color(0xFF6AADFF), Color(0xFF1F6FE5), Color(0xFF0C4FCB)),
                    )
                }
                drawRect(gradient)
                val px = 1.dp.toPx()
                drawRect(Color.White.copy(alpha = 0.85f), size = Size(size.width, px))
                drawRect(Color.White.copy(alpha = 0.55f), size = Size(px, size.height))
                if (pressed) drawRect(Color.Black.copy(alpha = 0.22f))
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = 1.7.dp.toPx()
            when (kind) {
                CaptionKind.Minimize -> drawLine(
                    XpWhite,
                    Offset(0f, size.height * 0.8f),
                    Offset(size.width, size.height * 0.8f),
                    stroke,
                )
                CaptionKind.Close -> {
                    drawLine(XpWhite, Offset(0f, 0f), Offset(size.width, size.height), stroke)
                    drawLine(XpWhite, Offset(size.width, 0f), Offset(0f, size.height), stroke)
                }
            }
        }
    }
}

private fun DrawScope.drawTitleGradient() {
    drawRect(
        Brush.verticalGradient(
            0f to XpTitleTop,
            0.08f to Color(0xFF0053EE),
            0.45f to Color(0xFF0050EE),
            0.88f to Color(0xFF0066FF),
            0.95f to Color(0xFF005BFF),
            1f to Color(0xFF003DD7),
        ),
    )
    drawRect(Color.White.copy(alpha = 0.35f), size = Size(size.width, 1.dp.toPx()))
}

internal fun DrawScope.drawRaised(fill: Color, pressed: Boolean = false) {
    val px = 1.dp.toPx()
    val width = size.width
    val height = size.height
    drawRect(fill)
    val outerLight = if (pressed) XpDark else XpWhite
    val outerDark = if (pressed) XpWhite else XpDark
    val innerLight = if (pressed) XpGray else Color(0xFFF4F2EA)
    val innerDark = if (pressed) Color(0xFFF4F2EA) else XpGray
    drawRect(outerLight, size = Size(width, px))
    drawRect(outerLight, size = Size(px, height))
    drawRect(outerDark, topLeft = Offset(0f, height - px), size = Size(width, px))
    drawRect(outerDark, topLeft = Offset(width - px, 0f), size = Size(px, height))
    if (width > px * 4 && height > px * 4) {
        drawRect(innerLight, topLeft = Offset(px, px), size = Size(width - px * 2, px))
        drawRect(innerLight, topLeft = Offset(px, px), size = Size(px, height - px * 2))
        drawRect(innerDark, topLeft = Offset(px, height - px * 2), size = Size(width - px * 2, px))
        drawRect(innerDark, topLeft = Offset(width - px * 2, px), size = Size(px, height - px * 2))
    }
}

internal fun DrawScope.drawSunken(fill: Color) {
    val px = 1.dp.toPx()
    val width = size.width
    val height = size.height
    drawRect(fill)
    drawRect(XpGray, size = Size(width, px))
    drawRect(XpGray, size = Size(px, height))
    drawRect(XpWhite, topLeft = Offset(0f, height - px), size = Size(width, px))
    drawRect(XpWhite, topLeft = Offset(width - px, 0f), size = Size(px, height))
    if (width > px * 4 && height > px * 4) {
        drawRect(XpDark, topLeft = Offset(px, px), size = Size(width - px * 2, px))
        drawRect(XpDark, topLeft = Offset(px, px), size = Size(px, height - px * 2))
    }
}

private fun DrawScope.drawEtched() {
    val px = 1.dp.toPx()
    val width = size.width
    val height = size.height
    drawRect(XpEtched, size = Size(width - px, px))
    drawRect(XpEtched, size = Size(px, height - px))
    drawRect(XpWhite, topLeft = Offset(px, height - px), size = Size(width - px, px))
    drawRect(XpWhite, topLeft = Offset(width - px, px), size = Size(px, height - px))
}
