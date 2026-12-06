package com.atolye.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Atölye 2.0 — Özgün ikon ailesi (Canvas)
 * Geometrik, lacivert ana gövde, turuncu/bakır vurgu, tutarlı ağırlık.
 */

@Composable
fun AtolyeAppLogo(modifier: Modifier = Modifier, size: Dp = 52.dp) {
    Canvas(modifier = modifier.size(size)) {
        val s = min(this.size.width, this.size.height)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val navy = Color(0xFF203B56)
        val white = Color(0xFFFDFCF9)
        val orange = Color(0xFFF39220)

        // outer hex nut
        val outerR = s * 0.46f
        drawPath(hexPath(cx, cy, outerR), color = navy)
        // inner mechanical center (circle + hex hole feel)
        drawCircle(color = white, radius = s * 0.185f, center = Offset(cx, cy))
        drawPath(hexPath(cx, cy, s * 0.11f), color = navy)
        // small top-right orange geometric accent
        val ax = cx + outerR * 0.58f
        val ay = cy - outerR * 0.58f
        drawCircle(color = orange, radius = s * 0.085f, center = Offset(ax, ay))
    }
}

@Composable
fun SpeedMeterPluginIcon(modifier: Modifier = Modifier, size: Dp = 44.dp, accent: Color = Color(0xFFFF7900)) = PluginGlyph(modifier, size, accent, "speed")
@Composable
fun KeepAwakePluginIcon(modifier: Modifier = Modifier, size: Dp = 44.dp, accent: Color = Color(0xFFFF7900)) = PluginGlyph(modifier, size, accent, "awake")
@Composable
fun SleepTimerPluginIcon(modifier: Modifier = Modifier, size: Dp = 44.dp, accent: Color = Color(0xFFFF7900)) = PluginGlyph(modifier, size, accent, "sleep")
@Composable
fun AudioSelectorPluginIcon(modifier: Modifier = Modifier, size: Dp = 44.dp, accent: Color = Color(0xFFFF7900)) = PluginGlyph(modifier, size, accent, "audio")

@Composable
private fun PluginGlyph(modifier: Modifier, size: Dp, accent: Color, kind: String) {
    Canvas(modifier = modifier.size(size)) {
        val s = min(this.size.width, this.size.height)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val ink = Color(0xFFF3F0E9)
        val orange = Color(0xFFFF7900)
        // Ortak koyu kare rozet, ince kontur ve aynı çizgi ağırlığı.
        drawRoundRect(Color(0xFF191919), topLeft = Offset(s*.04f,s*.04f), size=Size(s*.92f,s*.92f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(s*.18f))
        drawRoundRect(Color(0xFF343434), topLeft = Offset(s*.04f,s*.04f), size=Size(s*.92f,s*.92f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(s*.18f), style=Stroke(s*.025f))
        val sw=s*.065f
        when(kind) {
            "speed" -> {
                val r=s*.29f; val rect=Rect(cx-r,cy-r*.72f,cx+r,cy+r*1.28f)
                drawArc(ink,200f,140f,false,rect.topLeft,rect.size,style=Stroke(sw,cap=StrokeCap.Round))
                for(i in 0..4) { val a=Math.toRadians((200+i*35).toDouble()); drawLine(ink,Offset(cx+(r*.79f*cos(a)).toFloat(),cy+(r*.79f*sin(a)).toFloat()),Offset(cx+(r*cos(a)).toFloat(),cy+(r*sin(a)).toFloat()),sw*.55f,StrokeCap.Round) }
                drawLine(orange,Offset(cx,cy+s*.10f),Offset(cx+s*.19f,cy-s*.17f),sw,StrokeCap.Round); drawCircle(orange,s*.045f,Offset(cx,cy+s*.10f))
            }
            "awake" -> { drawCircle(orange,s*.12f,Offset(cx,cy)); for(i in 0..7){val a=Math.toRadians(i*45.0);drawLine(ink,Offset(cx+(s*.20f*cos(a)).toFloat(),cy+(s*.20f*sin(a)).toFloat()),Offset(cx+(s*.32f*cos(a)).toFloat(),cy+(s*.32f*sin(a)).toFloat()),sw,StrokeCap.Round)} }
            "sleep" -> { drawCircle(ink,s*.23f,Offset(cx-s*.02f,cy+s*.01f)); drawCircle(Color(0xFF191919),s*.20f,Offset(cx+s*.09f,cy-s*.09f)); drawLine(orange,Offset(cx+s*.17f,cy-s*.28f),Offset(cx+s*.27f,cy-s*.28f),sw,StrokeCap.Round); drawLine(orange,Offset(cx+s*.27f,cy-s*.28f),Offset(cx+s*.17f,cy-s*.18f),sw,StrokeCap.Round); drawLine(orange,Offset(cx+s*.17f,cy-s*.18f),Offset(cx+s*.27f,cy-s*.18f),sw,StrokeCap.Round) }
            "audio" -> { val x=cx-s*.18f; val y=cy-s*.10f; drawRect(orange,Offset(x,y),Size(s*.11f,s*.20f)); val p=Path().apply{moveTo(x+s*.11f,y);lineTo(x+s*.27f,y-s*.09f);lineTo(x+s*.27f,y+s*.29f);lineTo(x+s*.11f,y+s*.20f);close()};drawPath(p,orange); for(i in 1..2){val r=s*(.10f+i*.08f);drawArc(ink,-42f,84f,false,Offset(cx+s*.02f-r,cy-r),Size(2*r,2*r),style=Stroke(sw*.68f,cap=StrokeCap.Round))} }
            "scroll" -> { drawLine(ink,Offset(cx,cy-s*.27f),Offset(cx,cy+s*.27f),sw,StrokeCap.Round); drawLine(orange,Offset(cx-s*.13f,cy-s*.14f),Offset(cx,cy-s*.27f),sw,StrokeCap.Round); drawLine(orange,Offset(cx+s*.13f,cy-s*.14f),Offset(cx,cy-s*.27f),sw,StrokeCap.Round); drawLine(orange,Offset(cx-s*.13f,cy+s*.14f),Offset(cx,cy+s*.27f),sw,StrokeCap.Round); drawLine(orange,Offset(cx+s*.13f,cy+s*.14f),Offset(cx,cy+s*.27f),sw,StrokeCap.Round) }
            else -> { drawRoundRect(ink,Offset(cx-s*.19f,cy-s*.25f),Size(s*.38f,s*.50f),androidx.compose.ui.geometry.CornerRadius(s*.05f),style=Stroke(sw)); drawLine(orange,Offset(cx-s*.11f,cy-s*.08f),Offset(cx+s*.11f,cy-s*.08f),sw*.7f,StrokeCap.Round); drawLine(orange,Offset(cx-s*.11f,cy+s*.04f),Offset(cx+s*.11f,cy+s*.04f),sw*.7f,StrokeCap.Round) }
        }
    }
}

@Composable
fun AtolyePluginIcon(pluginId: String, modifier: Modifier = Modifier, size: Dp = 44.dp, speedColor: Color = Color(0xFFFF7900), keepAwakeColor: Color = Color(0xFFFF7900), audioColor: Color = Color(0xFFFF7900), sleepColor: Color = Color(0xFFFF7900), fallbackColor: Color = Color(0xFFFF7900)) {
    val kind = when(pluginId) {
        "com.toolbox.plugin.speedmeter" -> "speed"
        "com.toolbox.plugin.keepawake" -> "awake"
        "com.toolbox.plugin.sessecici" -> "audio"
        "com.toolbox.plugin.uykucu" -> "sleep"
        "com.toolbox.plugin.autoscroll" -> "scroll"
        else -> "settings"
    }
    PluginGlyph(modifier,size,Color(0xFFFF7900),kind)
}

private fun hexPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    for (i in 0..5) {
        val angle = Math.toRadians((i * 60 - 30).toDouble())
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.sizePxW() = size.width
private fun DrawScope.sizePxH() = size.height
