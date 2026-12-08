package com.harmanibike.bikedesigner

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.MotionEvent
import kotlin.math.cos
import kotlin.math.sin

class BikeGLSurfaceView(context: Context) : GLSurfaceView(context) {
    private val bikeRenderer = BikeRenderer()
    private var previousX = 0f
    private var previousY = 0f
    private var previousDistance = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(bikeRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun setDimensions(
        topTube: Float, seatTube: Float, wheelbase: Float,
        seatAngle: Float = 73f, headAngle: Float = 73f,
        tubeDiameter: Float = 32f, material: String = "Aluminum", wheelDiameter: Float = 700f, tireWidth: Float = 35f,
        forkRake: Float = 45f, handlebarWidth: Float = 720f, stemLength: Float = 90f,
        crankLength: Float = 170f, chainringTeeth: Float = 42f, brakeRotor: Float = 160f,
        chainstay: Float = 430f, headTube: Float = 160f, bbDrop: Float = 70f
    ) {
        bikeRenderer.setDimensions(topTube, seatTube, wheelbase, seatAngle, headAngle, tubeDiameter, material, wheelDiameter, tireWidth, forkRake, handlebarWidth, stemLength, crankLength, chainringTeeth, brakeRotor, chainstay, headTube, bbDrop)
    }

    fun setViewMode(mode: String) { bikeRenderer.setViewMode(mode) }
    fun resetCamera() { bikeRenderer.resetCamera() }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                previousX = event.x
                previousY = event.y
            }
            MotionEvent.ACTION_POINTER_DOWN -> previousDistance = spacing(event)
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 1) {
                    val dx = event.x - previousX
                    val dy = event.y - previousY
                    bikeRenderer.rotate(dx * 0.55f, dy * 0.55f)
                    previousX = event.x
                    previousY = event.y
                } else if (event.pointerCount >= 2) {
                    val distance = spacing(event)
                    if (previousDistance > 0f) bikeRenderer.zoom((previousDistance - distance) * 0.006f)
                    previousDistance = distance
                }
            }
            MotionEvent.ACTION_POINTER_UP -> previousDistance = 0f
        }
        return true
    }

    private fun spacing(e: MotionEvent): Float {
        val dx = e.getX(0) - e.getX(1)
        val dy = e.getY(0) - e.getY(1)
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}

private class BikeRenderer : GLSurfaceView.Renderer {
    @Volatile private var yaw = -12f
    @Volatile private var pitch = 8f
    @Volatile private var cameraDistance = 4.2f
    @Volatile private var topTubeMm = 560f
    @Volatile private var seatTubeMm = 480f
    @Volatile private var wheelbaseMm = 1050f
    @Volatile private var seatAngleDeg = 73f
    @Volatile private var headAngleDeg = 73f
    @Volatile private var tubeDiameterMm = 32f
    @Volatile private var materialName = "Aluminum"
    @Volatile private var wheelDiameterMm = 700f
    @Volatile private var tireWidthMm = 35f
    @Volatile private var forkRakeMm = 45f
    @Volatile private var handlebarWidthMm = 720f
    @Volatile private var stemLengthMm = 90f
    @Volatile private var crankLengthMm = 170f
    @Volatile private var chainringTeeth = 42f
    @Volatile private var brakeRotorMm = 160f
    @Volatile private var chainstayMm = 430f
    @Volatile private var headTubeMm = 160f
    @Volatile private var bbDropMm = 70f
    @Volatile private var viewMode = "3D"

    fun setViewMode(mode: String) { viewMode = mode }

    fun setDimensions(
        topTube: Float, seatTube: Float, wheelbase: Float,
        seatAngle: Float = 73f, headAngle: Float = 73f,
        tubeDiameter: Float = 32f, material: String = "Aluminum", wheelDiameter: Float = 700f, tireWidth: Float = 35f,
        forkRake: Float = 45f, handlebarWidth: Float = 720f, stemLength: Float = 90f,
        crankLength: Float = 170f, chainringTeeth: Float = 42f, brakeRotor: Float = 160f,
        chainstay: Float = 430f, headTube: Float = 160f, bbDrop: Float = 70f
    ) {
        topTubeMm = topTube
        seatTubeMm = seatTube
        wheelbaseMm = wheelbase
        seatAngleDeg = seatAngle
        headAngleDeg = headAngle
        tubeDiameterMm = tubeDiameter
        materialName = material
        wheelDiameterMm = wheelDiameter
        tireWidthMm = tireWidth
        forkRakeMm = forkRake
        handlebarWidthMm = handlebarWidth
        stemLengthMm = stemLength
        crankLengthMm = crankLength
        this.chainringTeeth = chainringTeeth
        brakeRotorMm = brakeRotor
        chainstayMm = chainstay
        headTubeMm = headTube
        bbDropMm = bbDrop
    }
    private var program = 0
    private var positionHandle = 0
    private var normalHandle = 0
    private var mvpHandle = 0
    private var colorHandle = 0
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val vp = FloatArray(16)
    private val mvp = FloatArray(16)
    @Volatile private var viewportRatio = 1f

    fun resetCamera() {
        yaw = -12f
        pitch = 8f
        cameraDistance = 4.2f
    }

    fun rotate(dx: Float, dy: Float) {
        yaw = (yaw + dx) % 360f
        pitch = (pitch + dy).coerceIn(-75f, 75f)
    }

    fun zoom(amount: Float) {
        cameraDistance = (cameraDistance + amount).coerceIn(2.2f, 7.5f)
    }

    override fun onSurfaceCreated(gl: javax.microedition.khronos.opengles.GL10?, config: javax.microedition.khronos.egl.EGLConfig?) {
        GLES20.glClearColor(0.055f, 0.085f, 0.105f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        val vertex = """
            uniform mat4 uMvp;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying float vLight;
            void main() {
                vec3 n = normalize(aNormal);
                vec3 lightDirection = normalize(vec3(-0.45, 0.72, 0.85));
                float diffuse = max(dot(n, lightDirection), 0.0);
                vec3 viewDirection = normalize(vec3(0.0, 0.0, 1.0));
                vec3 halfDirection = normalize(lightDirection + viewDirection);
                float specular = pow(max(dot(n, halfDirection), 0.0), 28.0) * 0.24;
                float rim = pow(1.0 - abs(n.z), 2.0) * 0.12;
                vLight = clamp(0.42 + 0.62 * diffuse + specular + rim, 0.34, 1.28);
                gl_Position = uMvp * vec4(aPosition, 1.0);
            }
        """.trimIndent()
        val fragment = """
            precision mediump float;
            uniform vec4 uColor;
            varying float vLight;
            void main() {
                vec3 base = uColor.rgb * vLight;
                gl_FragColor = vec4(min(base, vec3(1.0)), uColor.a);
            }
        """.trimIndent()
        val vs = shader(GLES20.GL_VERTEX_SHADER, vertex)
        val fs = shader(GLES20.GL_FRAGMENT_SHADER, fragment)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        normalHandle = GLES20.glGetAttribLocation(program, "aNormal")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
    }

    override fun onSurfaceChanged(gl: javax.microedition.khronos.opengles.GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        viewportRatio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projection, 0, 42f, viewportRatio, 0.1f, 30f)
    }

    override fun onDrawFrame(gl: javax.microedition.khronos.opengles.GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        Matrix.setLookAtM(view, 0, 0f, 0f, cameraDistance, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.setIdentityM(model, 0)
        if (viewMode == "3D") {
            Matrix.perspectiveM(projection, 0, 42f, viewportRatio, 0.1f, 30f)
            Matrix.rotateM(model, 0, pitch, 1f, 0f, 0f)
            Matrix.rotateM(model, 0, yaw, 0f, 1f, 0f)
        } else {
            val halfHeight = 1.55f
            val halfWidth = halfHeight * viewportRatio.coerceAtLeast(0.5f)
            Matrix.orthoM(projection, 0, -halfWidth, halfWidth, -halfHeight, halfHeight, 0.1f, 30f)
            when (viewMode) {
                "Front" -> Matrix.rotateM(model, 0, 90f, 0f, 1f, 0f)
                "Top" -> Matrix.rotateM(model, 0, 90f, 1f, 0f, 0f)
            }
        }
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
        Matrix.multiplyMM(mvp, 0, vp, 0, model, 0)
        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)

        val frame = ArrayList<Float>()
        val solidFrame = ArrayList<Float>()
        val wheels = ArrayList<Float>()
        val tires = ArrayList<Float>()
        val tireDetails = ArrayList<Float>()
        val rims = ArrayList<Float>()
        val details = ArrayList<Float>()
        val rotors = ArrayList<Float>()
        val brakeParts = ArrayList<Float>()
        val brakeLines = ArrayList<Float>()
        val dimensions = ArrayList<Float>()
        val wheelbaseSafe = wheelbaseMm.coerceAtLeast(500f)
        val mmToModel = 1.8f / wheelbaseSafe
        val wheelY = -0.28f
        val frameGeometry = BikeFrameGeometry.solve(
            topTubeMm = topTubeMm,
            seatTubeMm = seatTubeMm,
            wheelbaseMm = wheelbaseSafe,
            seatAngleDeg = seatAngleDeg,
            headAngleDeg = headAngleDeg,
            wheelDiameterMm = wheelDiameterMm,
            forkRakeMm = forkRakeMm,
            chainstayMm = chainstayMm,
            headTubeMm = headTubeMm,
            bbDropMm = bbDropMm
        )
        fun modelX(point: BikePoint) = -0.9f + point.x * mmToModel
        fun modelY(point: BikePoint) = wheelY + point.y * mmToModel
        val rear = modelX(frameGeometry.rearAxle)
        val front = modelX(frameGeometry.frontAxle)
        val radius = (wheelDiameterMm.coerceAtLeast(300f) * 0.5f * mmToModel).coerceIn(0.48f, 0.72f)
        val bbX = modelX(frameGeometry.bottomBracket)
        val bbY = modelY(frameGeometry.bottomBracket)
        val seatX = modelX(frameGeometry.seatTop)
        val seatY = modelY(frameGeometry.seatTop)
        val headTopX = modelX(frameGeometry.headTop)
        val headTopY = modelY(frameGeometry.headTop)
        val headX = modelX(frameGeometry.headBottom)
        val headY = modelY(frameGeometry.headBottom)
        val forkBendX = modelX(frameGeometry.forkBend)
        val forkBendY = modelY(frameGeometry.forkBend)

        // Parametric bicycle frame tubes.
        frameSegment(frame, solidFrame, rear, wheelY, 0f, bbX, bbY, 0f, 0.78f, 0.72f)
        frameSegment(frame, solidFrame, bbX, bbY, 0f, seatX, seatY, 0f, 1.0f, 0.92f)
        frameSegment(frame, solidFrame, seatX, seatY, 0f, rear, wheelY, 0f, 0.66f, 0.72f)
        frameSegment(frame, solidFrame, seatX, seatY, 0f, headTopX, headTopY, 0f, 0.94f, 0.88f)
        frameSegment(frame, solidFrame, headX, headY, 0f, bbX, bbY, 0f, 1.08f, 0.82f)
        frameSegment(frame, solidFrame, seatX, seatY, 0f, seatX - 0.05f, seatY + 0.34f, 0f)
        // Oversized head tube and integrated headset lips.
        frameSegment(frame, solidFrame, headX, headY, 0f, headTopX, headTopY, 0f, 1.38f, 1.38f)
        frameSegment(frame, solidFrame, headTopX, headTopY, 0f, headTopX + 0.26f, headTopY + 0.03f, 0f, 0.82f, 0.82f)
        frameSegment(frame, solidFrame, headTopX, headTopY, 0f, headTopX - 0.24f, headTopY + 0.01f, 0f, 0.82f, 0.82f)
        // Twin fork blades with a small crown bridge and rake offset.
        val forkX = forkBendX
        val forkY = forkBendY
        val forkHalfWidth = 0.075f
        frameSegment(frame, solidFrame, headX, headY, 0f, forkX, forkY, -forkHalfWidth, 0.78f, 0.68f)
        frameSegment(frame, solidFrame, headX, headY, 0f, forkX, forkY, forkHalfWidth, 0.78f, 0.68f)
        frameSegment(frame, solidFrame, forkX, forkY, -forkHalfWidth, forkX, forkY, forkHalfWidth, 1.35f, 1.35f)
        frameSegment(frame, solidFrame, forkX, forkY, -forkHalfWidth, front, wheelY, -forkHalfWidth, 0.68f, 0.56f)
        frameSegment(frame, solidFrame, forkX, forkY, forkHalfWidth, front, wheelY, forkHalfWidth, 0.68f, 0.56f)

        // Sculpted junctions: reinforced bottom-bracket shell, seat cluster,
        // headset cups, fork crown and compact axle dropouts.
        addEllipsoid(solidFrame, bbX, bbY, 0f, 0.105f, 0.085f, 0.105f)
        addEllipsoid(solidFrame, seatX, seatY, 0f, 0.075f, 0.070f, 0.070f)
        addEllipsoid(solidFrame, headTopX, headTopY, 0f, 0.072f, 0.060f, 0.075f)
        addEllipsoid(solidFrame, headX, headY, 0f, 0.078f, 0.065f, 0.080f)
        addEllipsoid(solidFrame, forkX, forkY, 0f, 0.095f, 0.055f, 0.115f)
        addEllipsoid(solidFrame, rear, wheelY, 0f, 0.065f, 0.052f, 0.095f)
        addEllipsoid(solidFrame, front, wheelY, 0f, 0.060f, 0.050f, 0.090f)

        val stemReach = (stemLengthMm / 90f * 0.18f).coerceIn(0.08f, 0.28f)
        val stemEndX = headTopX + stemReach
        frameSegment(frame, solidFrame, headTopX, headTopY, 0f, stemEndX, headTopY + 0.025f, 0f)
        val barHalf = (handlebarWidthMm / 720f * 0.42f).coerceIn(0.34f, 0.49f)
        frameSegment(frame, solidFrame, stemEndX - barHalf, headTopY + 0.025f, 0f, stemEndX + barHalf, headTopY + 0.025f, 0f)
        frameSegment(frame, solidFrame, bbX, bbY, 0f, bbX + 0.10f, -0.48f, 0f)
        // Seatpost and sculpted saddle: flattened ellipsoid plus support rails.
        frameSegment(frame, solidFrame, seatX, seatY, 0f, seatX + 0.015f, seatY - 0.20f, 0f, 0.72f, 0.72f)
        frameSegment(frame, solidFrame, seatX + 0.015f, seatY - 0.18f, -0.035f,
            seatX + 0.015f, seatY - 0.18f, 0.035f, 0.42f, 0.42f)
        addEllipsoid(solidFrame, seatX + 0.045f, seatY - 0.145f, 0f, 0.19f, 0.055f, 0.075f)
        // Crankset, pedals and chainring.
        val crankArm = (crankLengthMm / 170f * 0.19f).coerceIn(0.16f, 0.21f)
        frameSegment(frame, solidFrame, bbX - crankArm, bbY, 0.035f, bbX + crankArm, bbY, 0.035f, 0.52f, 0.52f)
        frameSegment(frame, solidFrame, bbX + crankArm, bbY, 0.035f, bbX + crankArm + 0.075f, bbY - 0.025f, 0.035f, 1.8f, 1.8f)
        frameSegment(frame, solidFrame, bbX - crankArm, bbY, 0.035f, bbX - crankArm - 0.075f, bbY + 0.025f, 0.035f, 1.8f, 1.8f)
        val ringRadius = (chainringTeeth / 42f * 0.13f).coerceIn(0.09f, 0.17f)
        circle(details, bbX, bbY, ringRadius)
        // Rear cassette, chain pair and chainring teeth detail.
        val cassetteRadius = 0.052f
        circle(details, rear + 0.025f, wheelY, cassetteRadius)
        val chainZ = 0.055f
        segment(details, bbX + ringRadius * 0.88f, bbY + ringRadius * 0.48f, chainZ,
            rear + 0.025f, wheelY + cassetteRadius, chainZ)
        segment(details, bbX + ringRadius * 0.88f, bbY - ringRadius * 0.48f, chainZ,
            rear + 0.025f, wheelY - cassetteRadius, chainZ)
        // Handlebar grips and stem cap details.
        frameSegment(frame, solidFrame, stemEndX - barHalf, headTopY + 0.025f, 0f,
            stemEndX - barHalf - 0.075f, headTopY + 0.025f, 0f, 1.45f, 1.45f)
        frameSegment(frame, solidFrame, stemEndX + barHalf, headTopY + 0.025f, 0f,
            stemEndX + barHalf + 0.075f, headTopY + 0.025f, 0f, 1.45f, 1.45f)
        // Solid axle hubs and end caps on both wheels.
        for (hubX in listOf(rear, front)) {
            frameSegment(frame, solidFrame, hubX, wheelY, -0.095f, hubX, wheelY, 0.095f, 1.25f, 1.25f)
            circle(details, hubX, wheelY, 0.035f)
        }
        val rotorRadius = (brakeRotorMm / 160f * 0.16f).coerceIn(0.13f, 0.21f)
        val rotorInner = rotorRadius * 0.42f
        // Ventilated disc rotors: solid annular faces on both wheel hubs.
        for (centerX in listOf(rear, front)) {
            addRingBand(rotors, centerX, wheelY, rotorRadius, rotorInner, -0.052f)
            addRingBand(rotors, centerX, wheelY, rotorRadius, rotorInner, 0.052f)
            // Compact disc-brake caliper body and mounting bridge.
            val caliperX = centerX + rotorRadius * 0.72f
            val caliperY = wheelY + rotorRadius * 0.48f
            frameSegment(brakeLines, brakeParts, caliperX, caliperY, 0.085f,
                caliperX + 0.085f, caliperY + 0.035f, 0.085f, 1.15f, 0.95f)
            segment(brakeLines, caliperX + 0.025f, caliperY - 0.015f, 0.09f,
                caliperX + 0.06f, caliperY - 0.075f, 0.09f)
            circle(details, centerX, wheelY, rotorInner)
            for (i in 0 until 6) {
                val a = (i * 2.0 * Math.PI / 6.0).toFloat()
                val boltX = centerX + rotorInner * 0.72f * cos(a)
                val boltY = wheelY + rotorInner * 0.72f * sin(a)
                circle(details, boltX, boltY, 0.012f)
            }
        }

        // Tire sidewalls and rim lips are generated as filled annular meshes.
        val tireHalfWidth = (tireWidthMm / 35f * 0.028f).coerceIn(0.014f, 0.052f)
        for (centerX in listOf(rear, front)) {
            // Rounded pneumatic tire: a 3D torus with an elliptical rubber cross-section.
            addTireMesh(tires, centerX, wheelY, radius - 0.035f, 0.047f, tireHalfWidth)
            // Fine transverse tread grooves on the crown of the tire.
            for (i in 0 until 72) {
                val a = (i * 2.0 * Math.PI / 72.0).toFloat()
                val treadRadius = radius - 0.035f + 0.047f * 0.985f
                val gx = centerX + treadRadius * cos(a)
                val gy = wheelY + treadRadius * sin(a)
                val halfGroove = tireHalfWidth * 0.72f
                segment(tireDetails, gx, gy, -halfGroove, gx, gy, halfGroove)
            }
            // Small valve stem on each rim.
            val valveAngle = -0.72f
            val valveRadius = radius - 0.092f
            val vx = centerX + valveRadius * cos(valveAngle)
            val vy = wheelY + valveRadius * sin(valveAngle)
            segment(tireDetails, vx, vy, -tireHalfWidth * 0.7f, vx + 0.025f, vy + 0.035f, tireHalfWidth * 0.7f)
            // Rounded alloy rim profile nested inside the tire.
            addTireMesh(rims, centerX, wheelY, radius - 0.095f, 0.012f, tireHalfWidth * 0.62f)
            for (i in 0 until 48) {
                val a = (i * 2.0 * Math.PI / 48.0).toFloat()
                val b = ((i + 1) * 2.0 * Math.PI / 48.0).toFloat()
                segment(wheels, centerX + (radius - 0.075f) * cos(a), wheelY + (radius - 0.075f) * sin(a), 0f,
                    centerX + (radius - 0.075f) * cos(b), wheelY + (radius - 0.075f) * sin(b), 0f)
            }
            for (i in 0 until 12) {
                val a = (i * 2.0 * Math.PI / 12.0).toFloat()
                segment(details, centerX, wheelY, 0f,
                    centerX + (radius - 0.09f) * cos(a), wheelY + (radius - 0.09f) * sin(a), 0f)
            }
            circle(details, centerX, wheelY, 0.07f)
        }
        // Dimension guides for the side-elevation technical view.
        if (viewMode == "Side") {
            val dimY = -1.12f
            segment(dimensions, rear, wheelY - 0.04f, 0.05f, rear, dimY - 0.06f, 0.05f)
            segment(dimensions, front, wheelY - 0.04f, 0.05f, front, dimY - 0.06f, 0.05f)
            dimensionLine(dimensions, rear, dimY, front, dimY)
            val tubeDimY = maxOf(seatY, headY) + 0.18f
            segment(dimensions, seatX, seatY + 0.04f, 0.05f, seatX, tubeDimY + 0.05f, 0.05f)
            segment(dimensions, headX, headY + 0.04f, 0.05f, headX, tubeDimY + 0.05f, 0.05f)
            dimensionLine(dimensions, seatX, tubeDimY, headX, tubeDimY)
            // Wheel diameter dimension beside the rear wheel.
            val wheelDimX = rear - 0.18f
            segment(dimensions, wheelDimX - 0.04f, wheelY - radius, 0.05f,
                wheelDimX + 0.06f, wheelY - radius, 0.05f)
            segment(dimensions, wheelDimX - 0.04f, wheelY + radius, 0.05f,
                wheelDimX + 0.06f, wheelY + radius, 0.05f)
            dimensionLine(dimensions, wheelDimX, wheelY - radius, wheelDimX, wheelY + radius)
        }

        val materialColor = when (materialName) {
            "Hi-ten steel" -> floatArrayOf(0.62f, 0.66f, 0.70f)
            "Chromoly" -> floatArrayOf(0.70f, 0.43f, 0.25f)
            "Carbon fiber" -> floatArrayOf(0.18f, 0.20f, 0.23f)
            "Titanium" -> floatArrayOf(0.72f, 0.75f, 0.68f)
            else -> floatArrayOf(0.18f, 0.53f, 0.36f)
        }
        if (viewMode == "3D") {
            draw(solidFrame, materialColor[0], materialColor[1], materialColor[2], 1f, GLES20.GL_TRIANGLES, 1f)
            draw(tires, 0.055f, 0.065f, 0.075f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(tireDetails, 0.025f, 0.03f, 0.035f, 1f, GLES20.GL_LINES, 1f)
            draw(rims, 0.58f, 0.64f, 0.69f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(rotors, 0.48f, 0.52f, 0.56f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(brakeParts, 0.10f, 0.12f, 0.14f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(brakeLines, 0.10f, 0.12f, 0.14f, 1f, GLES20.GL_LINES, 2f)
            draw(wheels, 0.72f, 0.79f, 0.84f, 1f, GLES20.GL_LINES, 2.4f)
            draw(details, 0.92f, 0.65f, 0.28f, 1f, GLES20.GL_LINES, 2f)
        } else {
            draw(frame, 0.32f, 0.92f, 0.62f, 1f, GLES20.GL_LINES, 2.6f)
            draw(tires, 0.12f, 0.14f, 0.15f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(tireDetails, 0.08f, 0.09f, 0.10f, 1f, GLES20.GL_LINES, 1f)
            draw(rims, 0.65f, 0.70f, 0.74f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(rotors, 0.48f, 0.52f, 0.56f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(brakeParts, 0.10f, 0.12f, 0.14f, 1f, GLES20.GL_TRIANGLES, 1f)
            draw(wheels, 0.86f, 0.90f, 0.82f, 1f, GLES20.GL_LINES, 2.2f)
            draw(details, 0.95f, 0.72f, 0.35f, 1f, GLES20.GL_LINES, 2f)
            draw(dimensions, 0.96f, 0.78f, 0.36f, 1f, GLES20.GL_LINES, 1.8f)
        }
    }

    private fun addEllipsoid(out: MutableList<Float>, cx: Float, cy: Float, cz: Float, rx: Float, ry: Float, rz: Float) {
        val rings = 18
        val sides = 32
        for (i in 0 until rings) {
            val p0 = (-Math.PI / 2.0 + i * Math.PI / rings).toFloat()
            val p1 = (-Math.PI / 2.0 + (i + 1) * Math.PI / rings).toFloat()
            for (j in 0 until sides) {
                val a0 = (j * 2.0 * Math.PI / sides).toFloat()
                val a1 = ((j + 1) * 2.0 * Math.PI / sides).toFloat()
                fun v(p: Float, a: Float): FloatArray {
                    val cp = cos(p)
                    return floatArrayOf(cx + rx * cp * cos(a), cy + ry * sin(p), cz + rz * cp * sin(a))
                }
                val a = v(p0, a0); val b = v(p1, a0); val d = v(p1, a1); val e = v(p0, a1)
                out.addAll(listOf(a[0],a[1],a[2], b[0],b[1],b[2], d[0],d[1],d[2],
                    a[0],a[1],a[2], d[0],d[1],d[2], e[0],e[1],e[2]))
            }
        }
    }

    private fun addTireMesh(out: MutableList<Float>, cx: Float, cy: Float, majorRadius: Float, sectionRadius: Float, halfWidth: Float) {
        val around = 96
        val cross = 24
        for (i in 0 until around) {
            val a0 = (i * 2.0 * Math.PI / around).toFloat()
            val a1 = ((i + 1) * 2.0 * Math.PI / around).toFloat()
            for (j in 0 until cross) {
                val b0 = (j * 2.0 * Math.PI / cross).toFloat()
                val b1 = ((j + 1) * 2.0 * Math.PI / cross).toFloat()
                fun vertex(a: Float, b: Float): FloatArray {
                    val section = sectionRadius * cos(b)
                    val z = halfWidth * sin(b)
                    val radial = majorRadius + section
                    return floatArrayOf(cx + radial * cos(a), cy + radial * sin(a), z)
                }
                val p0 = vertex(a0, b0)
                val p1 = vertex(a1, b0)
                val p2 = vertex(a1, b1)
                val p3 = vertex(a0, b1)
                out.addAll(listOf(
                    p0[0],p0[1],p0[2], p1[0],p1[1],p1[2], p2[0],p2[1],p2[2],
                    p0[0],p0[1],p0[2], p2[0],p2[1],p2[2], p3[0],p3[1],p3[2]
                ))
            }
        }
    }

    private fun addRingBand(out: MutableList<Float>, cx: Float, cy: Float, outer: Float, inner: Float, z: Float) {
        val steps = 64
        for (i in 0 until steps) {
            val a = (i * 2.0 * Math.PI / steps).toFloat()
            val b = ((i + 1) * 2.0 * Math.PI / steps).toFloat()
            val ox1 = cx + outer * cos(a); val oy1 = cy + outer * sin(a)
            val ox2 = cx + outer * cos(b); val oy2 = cy + outer * sin(b)
            val ix1 = cx + inner * cos(a); val iy1 = cy + inner * sin(a)
            val ix2 = cx + inner * cos(b); val iy2 = cy + inner * sin(b)
            out.addAll(listOf(ox1, oy1, z, ix1, iy1, z, ix2, iy2, z))
            out.addAll(listOf(ox1, oy1, z, ix2, iy2, z, ox2, oy2, z))
        }
    }

    private fun dimensionLine(out: MutableList<Float>, x1: Float, y1: Float, x2: Float, y2: Float) {
        segment(out, x1, y1, 0.05f, x2, y2, 0.05f)
        val tick = 0.045f
        segment(out, x1 - tick, y1 - tick, 0.05f, x1 + tick, y1 + tick, 0.05f)
        segment(out, x2 - tick, y2 - tick, 0.05f, x2 + tick, y2 + tick, 0.05f)
    }

    private fun shader(type: Int, source: String): Int {
        val id = GLES20.glCreateShader(type)
        GLES20.glShaderSource(id, source)
        GLES20.glCompileShader(id)
        return id
    }

    private fun frameSegment(
        lines: MutableList<Float>, triangles: MutableList<Float>,
        ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float,
        radiusScale: Float = 1f, endRadiusScale: Float = radiusScale
    ) {
        segment(lines, ax, ay, az, bx, by, bz)
        val dx = bx - ax
        val dy = by - ay
        val dz = bz - az
        val length = kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
        if (length < 0.0001f) return
        val ux = dx / length
        val uy = dy / length
        val uz = dz / length
        var rx = uy
        var ry = -ux
        var rz = 0f
        var rl = kotlin.math.sqrt(rx * rx + ry * ry + rz * rz)
        if (rl < 0.0001f) {
            rx = 1f; ry = 0f; rz = 0f; rl = 1f
        }
        rx /= rl; ry /= rl; rz /= rl
        val sx = uy * rz - uz * ry
        val sy = uz * rx - ux * rz
        val sz = ux * ry - uy * rx
        val baseRadius = (tubeDiameterMm / 32f * 0.027f).coerceIn(0.018f, 0.04f)
        val radiusA = baseRadius * radiusScale
        val radiusB = baseRadius * endRadiusScale
        val sides = 32
        for (i in 0 until sides) {
            val a = (i * 2.0 * Math.PI / sides).toFloat()
            val b = ((i + 1) * 2.0 * Math.PI / sides).toFloat()
            val ax1 = ax + radiusA * (rx * cos(a) + sx * sin(a))
            val ay1 = ay + radiusA * (ry * cos(a) + sy * sin(a))
            val az1 = az + radiusA * (rz * cos(a) + sz * sin(a))
            val bx1 = ax + radiusA * (rx * cos(b) + sx * sin(b))
            val by1 = ay + radiusA * (ry * cos(b) + sy * sin(b))
            val bz1 = az + radiusA * (rz * cos(b) + sz * sin(b))
            val ax2 = bx + radiusB * (rx * cos(a) + sx * sin(a))
            val ay2 = by + radiusB * (ry * cos(a) + sy * sin(a))
            val az2 = bz + radiusB * (rz * cos(a) + sz * sin(a))
            val bx2 = bx + radiusB * (rx * cos(b) + sx * sin(b))
            val by2 = by + radiusB * (ry * cos(b) + sy * sin(b))
            val bz2 = bz + radiusB * (rz * cos(b) + sz * sin(b))
            triangles.addAll(listOf(
                ax1, ay1, az1, ax2, ay2, az2, bx2, by2, bz2,
                ax1, ay1, az1, bx2, by2, bz2, bx1, by1, bz1
            ))
        }
    }

    private fun segment(out: MutableList<Float>, ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float) {
        out.add(ax); out.add(ay); out.add(az)
        out.add(bx); out.add(by); out.add(bz)
    }

    private fun circle(out: MutableList<Float>, cx: Float, cy: Float, r: Float) {
        for (i in 0 until 24) {
            val a = (i * 2.0 * Math.PI / 24.0).toFloat()
            val b = ((i + 1) * 2.0 * Math.PI / 24.0).toFloat()
            segment(out, cx + r * cos(a), cy + r * sin(a), 0.04f,
                cx + r * cos(b), cy + r * sin(b), 0.04f)
        }
    }

    private fun draw(data: List<Float>, r: Float, g: Float, b: Float, a: Float, mode: Int, lineWidth: Float) {
        if (data.isEmpty()) return
        val buffer = java.nio.ByteBuffer.allocateDirect(data.size * 4)
            .order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer()
        data.forEach { buffer.put(it) }
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, buffer)

        if (mode == GLES20.GL_TRIANGLES) {
            // Average normals at matching mesh vertices to remove the faceted, polygonal look.
            // Positions are quantized only for lookup; the original vertex coordinates stay unchanged.
            val accumulated = HashMap<String, FloatArray>()
            var i = 0
            while (i + 8 < data.size) {
                val abx = data[i + 3] - data[i]
                val aby = data[i + 4] - data[i + 1]
                val abz = data[i + 5] - data[i + 2]
                val acx = data[i + 6] - data[i]
                val acy = data[i + 7] - data[i + 1]
                val acz = data[i + 8] - data[i + 2]
                val nx = aby * acz - abz * acy
                val ny = abz * acx - abx * acz
                val nz = abx * acy - aby * acx
                val length = kotlin.math.sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.000001f)
                val fx = nx / length
                val fy = ny / length
                val fz = nz / length
                repeat(3) { vertex ->
                    val p = i + vertex * 3
                    val key = "${(data[p] * 10000f).toInt()}:${(data[p + 1] * 10000f).toInt()}:${(data[p + 2] * 10000f).toInt()}"
                    val sum = accumulated.getOrPut(key) { floatArrayOf(0f, 0f, 0f) }
                    sum[0] += fx; sum[1] += fy; sum[2] += fz
                }
                i += 9
            }
            val normals = java.nio.ByteBuffer.allocateDirect(data.size * 4)
                .order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer()
            i = 0
            while (i + 2 < data.size) {
                val key = "${(data[i] * 10000f).toInt()}:${(data[i + 1] * 10000f).toInt()}:${(data[i + 2] * 10000f).toInt()}"
                val sum = accumulated[key] ?: floatArrayOf(0f, 0f, 1f)
                val length = kotlin.math.sqrt(sum[0] * sum[0] + sum[1] * sum[1] + sum[2] * sum[2]).coerceAtLeast(0.000001f)
                normals.put(sum[0] / length); normals.put(sum[1] / length); normals.put(sum[2] / length)
                i += 3
            }
            normals.position(0)
            GLES20.glEnableVertexAttribArray(normalHandle)
            GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT, false, 0, normals)
        } else {
            GLES20.glDisableVertexAttribArray(normalHandle)
            GLES20.glVertexAttrib3f(normalHandle, 0f, 0f, 1f)
        }

        GLES20.glUniform4f(colorHandle, r, g, b, a)
        GLES20.glLineWidth(lineWidth)
        GLES20.glDrawArrays(mode, 0, data.size / 3)
        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(normalHandle)
    }
}
