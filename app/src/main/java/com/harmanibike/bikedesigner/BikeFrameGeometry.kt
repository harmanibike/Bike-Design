package com.harmanibike.bikedesigner

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Side-view bicycle geometry in millimetres: +X forward, +Y upward. */
data class BikePoint(val x: Float, val y: Float)

data class BikeFrameGeometryResult(
    val rearAxle: BikePoint,
    val frontAxle: BikePoint,
    val bottomBracket: BikePoint,
    val seatTop: BikePoint,
    val headTop: BikePoint,
    val headBottom: BikePoint,
    val forkBend: BikePoint,
    val chainstayMm: Float,
    val headTubeMm: Float,
    val bbDropMm: Float
)

object BikeFrameGeometry {
    private const val DEFAULT_CHAINSTAY_MM = 430f
    private const val DEFAULT_HEAD_TUBE_MM = 160f
    private const val DEFAULT_BB_DROP_MM = 70f

    fun solve(
        topTubeMm: Float,
        seatTubeMm: Float,
        wheelbaseMm: Float,
        seatAngleDeg: Float,
        headAngleDeg: Float,
        wheelDiameterMm: Float,
        forkRakeMm: Float,
        chainstayMm: Float = DEFAULT_CHAINSTAY_MM,
        headTubeMm: Float = DEFAULT_HEAD_TUBE_MM,
        bbDropMm: Float = DEFAULT_BB_DROP_MM
    ): BikeFrameGeometryResult {
        val wheelbase = wheelbaseMm.coerceAtLeast(500f)
        val chainstay = chainstayMm.coerceIn(350f, 500f)
        val bbDrop = bbDropMm.coerceIn(40f, 100f)
        val bbHorizontal = sqrt((chainstay * chainstay - bbDrop * bbDrop).coerceAtLeast(1f))
        val rear = BikePoint(0f, 0f)
        val front = BikePoint(wheelbase, 0f)
        val bb = BikePoint(bbHorizontal, -bbDrop)

        val seatRad = Math.toRadians(seatAngleDeg.coerceIn(55f, 85f).toDouble())
        val headRad = Math.toRadians(headAngleDeg.coerceIn(55f, 85f).toDouble())
        val seatLength = seatTubeMm.coerceAtLeast(100f)
        val seatTop = BikePoint(
            bb.x - seatLength * cos(seatRad).toFloat(),
            bb.y + seatLength * sin(seatRad).toFloat()
        )

        // Top-tube dimension is its horizontal projection; head-tube endpoints
        // are derived from the steering-axis angle and centreline length.
        val headTop = BikePoint(seatTop.x + topTubeMm.coerceAtLeast(100f), seatTop.y)
        val headLength = headTubeMm.coerceIn(80f, 240f)
        val headBottom = BikePoint(
            headTop.x + headLength * cos(headRad).toFloat(),
            headTop.y - headLength * sin(headRad).toFloat()
        )

        // Fork offset is perpendicular to the steering axis.
        val rake = forkRakeMm.coerceIn(20f, 80f)
        val forkBend = BikePoint(
            front.x - rake * sin(headRad).toFloat(),
            -rake * cos(headRad).toFloat()
        )
        // Wheel diameter is part of the shared input contract; renderers use
        // it to derive the wheel radius around these axle reference points.
        @Suppress("UNUSED_VARIABLE")
        val validatedWheelDiameter = wheelDiameterMm.coerceAtLeast(300f)

        return BikeFrameGeometryResult(
            rear, front, bb, seatTop, headTop, headBottom, forkBend,
            chainstay, headLength, bbDrop
        )
    }
}
