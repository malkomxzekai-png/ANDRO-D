// ===================================
// AndroidManifest.xml
// ===================================
/*
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.example.tetris">

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="Tetris"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:screenOrientation="portrait"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
*/

// ===================================
// build.gradle (Module: app)
// ===================================
/*
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
}

android {
    namespace 'com.example.tetris'
    compileSdk 34

    defaultConfig {
        applicationId "com.example.tetris"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
    
    kotlinOptions {
        jvmTarget = '1.8'
    }
}

dependencies {
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
}
*/

// ===================================
// MainActivity.kt
// ===================================
package com.example.tetris

import android.content.Context
import android.graphics.*
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*
import kotlin.math.abs

class MainActivity : AppCompatActivity() {
    private lateinit var gameView: TetrisView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameView = TetrisView(this)
        setContentView(gameView)
    }
    
    override fun onPause() {
        super.onPause()
        gameView.pause()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        gameView.release()
    }
}

class TetrisView(context: Context) : View(context) {
    private val cols = 10
    private val rows = 20
    private var blockSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f
    
    private val board = Array(rows) { IntArray(cols) }
    private var currentPiece: Piece? = null
    private var nextPiece: Piece? = null
    
    private var score = 0
    private var lines = 0
    private var level = 1
    private var gameRunning = false
    private var gamePaused = false
    
    private var gameJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private var dropInterval = 1000L
    private var lastDropTime = 0L
    
    // Ses efektleri
    private lateinit var soundPool: SoundPool
    private var soundMove = 0
    private var soundRotate = 0
    private var soundLand = 0
    private var soundLine = 0
    private var soundGameOver = 0
    private var soundEnabled = true
    
    // Paint nesneleri
    private val boardPaint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }
    
    private val gridPaint = Paint().apply {
        color = Color.argb(30, 255, 255, 255)
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    
    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 48f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
    }
    
    private val buttonPaint = Paint().apply {
        color = Color.argb(200, 100, 100, 255)
        style = Paint.Style.FILL
    }
    
    private val buttonTextPaint = Paint().apply {
        color = Color.WHITE
        textSize = 40f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    
    // Tetromino şekilleri ve renkleri
    private val shapes = arrayOf(
        arrayOf(intArrayOf(1, 1, 1, 1)), // I
        arrayOf(intArrayOf(1, 1), intArrayOf(1, 1)), // O
        arrayOf(intArrayOf(0, 1, 0), intArrayOf(1, 1, 1)), // T
        arrayOf(intArrayOf(1, 0, 0), intArrayOf(1, 1, 1)), // L
        arrayOf(intArrayOf(0, 0, 1), intArrayOf(1, 1, 1)), // J
        arrayOf(intArrayOf(0, 1, 1), intArrayOf(1, 1, 0)), // S
        arrayOf(intArrayOf(1, 1, 0), intArrayOf(0, 1, 1))  // Z
    )
    
    private val colors = intArrayOf(
        Color.rgb(0, 240, 240),    // Cyan
        Color.rgb(240, 240, 0),    // Yellow
        Color.rgb(160, 0, 240),    // Purple
        Color.rgb(240, 160, 0),    // Orange
        Color.rgb(0, 0, 240),      // Blue
        Color.rgb(0, 240, 0),      // Green
        Color.rgb(240, 0, 0)       // Red
    )
    
    // Dokunmatik kontroller
    private var touchStartX = 0f
    private var touchStartY = 0f
    private var touchStartTime = 0L
    
    private val startButton = RectF()
    private val soundButton = RectF()
    
    init {
        initSoundPool()
        generateSounds()
    }
    
    private fun initSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()
    }
    
    private fun generateSounds() {
        // Android'de basit ses efektleri için ToneGenerator kullanılabilir
        // Ancak daha iyi bir deneyim için gerçek ses dosyaları önerilir
        // Bu implementasyonda ses ID'lerini 0 olarak bırakıyoruz
        // Gerçek uygulamada res/raw/ klasörüne ses dosyaları eklenmelidir
    }
    
    fun playSound(type: String) {
        if (!soundEnabled) return
        
        when (type) {
            "move" -> if (soundMove != 0) soundPool.play(soundMove, 0.3f, 0.3f, 1, 0, 1f)
            "rotate" -> if (soundRotate != 0) soundPool.play(soundRotate, 0.4f, 0.4f, 1, 0, 1f)
            "land" -> if (soundLand != 0) soundPool.play(soundLand, 0.5f, 0.5f, 1, 0, 1f)
            "line" -> if (soundLine != 0) soundPool.play(soundLine, 0.6f, 0.6f, 1, 0, 1f)
            "gameover" -> if (soundGameOver != 0) soundPool.play(soundGameOver, 0.7f, 0.7f, 1, 0, 1f)
        }
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        
        val gameAreaHeight = h * 0.75f
        blockSize = (gameAreaHeight / rows).coerceAtMost(w / cols.toFloat())
        
        offsetX = (w - blockSize * cols) / 2f
        offsetY = 50f
        
        // Buton konumları
        val buttonWidth = w * 0.4f
        val buttonHeight = 80f
        val buttonY = h - 150f
        
        startButton.set(
            w * 0.05f,
            buttonY,
            w * 0.05f + buttonWidth,
            buttonY + buttonHeight
        )
        
        soundButton.set(
            w * 0.55f,
            buttonY,
            w * 0.55f + buttonWidth,
            buttonY + buttonHeight
        )
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // Arka plan
        canvas.drawColor(Color.rgb(50, 50, 80))
        
        // Oyun tahtası arka planı
        canvas.drawRect(
            offsetX,
            offsetY,
            offsetX + blockSize * cols,
            offsetY + blockSize * rows,
            boardPaint
        )
        
        // Grid çizgileri
        for (i in 0..rows) {
            canvas.drawLine(
                offsetX,
                offsetY + i * blockSize,
                offsetX + blockSize * cols,
                offsetY + i * blockSize,
                gridPaint
            )
        }
        for (i in 0..cols) {
            canvas.drawLine(
                offsetX + i * blockSize,
                offsetY,
                offsetX + i * blockSize,
                offsetY + blockSize * rows,
                gridPaint
            )
        }
        
        // Tahta üzerindeki blokları çiz
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                if (board[y][x] != 0) {
                    drawBlock(canvas, x, y, board[y][x])
                }
            }
        }
        
        // Mevcut parçayı çiz
        currentPiece?.draw(canvas)
        
        // Bilgi paneli
        val infoX = 30f
        var infoY = offsetY + blockSize * rows + 80f
        
        textPaint.textSize = 40f
        canvas.drawText("SKOR: $score", infoX, infoY, textPaint)
        infoY += 60f
        canvas.drawText("SEVİYE: $level", infoX, infoY, textPaint)
        infoY += 60f
        canvas.drawText("SATIRLAR: $lines", infoX, infoY, textPaint)
        
        // Sonraki parça
        val nextX = width * 0.6f
        var nextY = offsetY + blockSize * rows + 50f
        textPaint.textSize = 35f
        canvas.drawText("SONRAKİ:", nextX, nextY, textPaint)
        nextY += 50f
        nextPiece?.drawPreview(canvas, nextX, nextY)
        
        // Butonlar
        canvas.drawRoundRect(startButton, 20f, 20f, buttonPaint)
        canvas.drawRoundRect(soundButton, 20f, 20f, buttonPaint)
        
        val startText = when {
            !gameRunning -> "BAŞLAT"
            gamePaused -> "DEVAM"
            else -> "DURAKLAT"
        }
        
        canvas.drawText(
            startText,
            startButton.centerX(),
            startButton.centerY() + 15f,
            buttonTextPaint
        )
        
        canvas.drawText(
            if (soundEnabled) "SES: AÇIK" else "SES: KAPALI",
            soundButton.centerX(),
            soundButton.centerY() + 15f,
            buttonTextPaint
        )
        
        if (gamePaused) {
            textPaint.textSize = 80f
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(
                "DURAKLATILDI",
                width / 2f,
                height / 2f,
                textPaint
            )
            textPaint.textAlign = Paint.Align.LEFT
        }
    }
    
    private fun drawBlock(canvas: Canvas, x: Int, y: Int, color: Int) {
        val paint = Paint().apply {
            this.color = color
            style = Paint.Style.FILL
        }
        
        val left = offsetX + x * blockSize + 1
        val top = offsetY + y * blockSize + 1
        val right = left + blockSize - 2
        val bottom = top + blockSize - 2
        
        canvas.drawRect(left, top, right, bottom, paint)
        
        // Parlaklık efekti
        paint.color = Color.argb(80, 255, 255, 255)
        canvas.drawRect(left, top, right, top + blockSize / 3, paint)
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                touchStartX = event.x
                touchStartY = event.y
                touchStartTime = System.currentTimeMillis()
                
                // Buton kontrolleri
                if (startButton.contains(event.x, event.y)) {
                    toggleGame()
                    return true
                }
                
                if (soundButton.contains(event.x, event.y)) {
                    soundEnabled = !soundEnabled
                    invalidate()
                    return true
                }
            }
            
            MotionEvent.ACTION_UP -> {
                if (!gameRunning || gamePaused) return true
                
                val deltaX = event.x - touchStartX
                val deltaY = event.y - touchStartY
                val deltaTime = System.currentTimeMillis() - touchStartTime
                
                // Dokunma bölgesi kontrolü
                if (event.y < offsetY || event.y > offsetY + blockSize * rows) {
                    return true
                }
                
                when {
                    deltaTime < 200 && abs(deltaX) < 50 && abs(deltaY) < 50 -> {
                        // Tap - döndür
                        currentPiece?.rotate()
                        invalidate()
                    }
                    abs(deltaX) > abs(deltaY) && abs(deltaX) > 100 -> {
                        // Yatay kaydırma
                        if (deltaX > 0) {
                            currentPiece?.move(1)
                        } else {
                            currentPiece?.move(-1)
                        }
                        invalidate()
                    }
                    deltaY > 200 -> {
                        // Aşağı kaydırma - hard drop
                        currentPiece?.hardDrop()
                        invalidate()
                    }
                }
            }
        }
        return true
    }
    
    private fun toggleGame() {
        if (!gameRunning) {
            startGame()
        } else {
            gamePaused = !gamePaused
            if (!gamePaused) {
                startGameLoop()
            }
            invalidate()
        }
    }
    
    private fun startGame() {
        // Tahtayı temizle
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                board[y][x] = 0
            }
        }
        
        score = 0
        lines = 0
        level = 1
        dropInterval = 1000L
        
        currentPiece = createPiece()
        nextPiece = createPiece()
        
        gameRunning = true
        gamePaused = false
        lastDropTime = System.currentTimeMillis()
        
        startGameLoop()
    }
    
    private fun startGameLoop() {
        gameJob?.cancel()
        gameJob = scope.launch {
            while (gameRunning && !gamePaused) {
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastDropTime >= dropInterval) {
                    if (!currentPiece!!.moveDown()) {
                        merge()
                        clearLines()
                        currentPiece = nextPiece
                        nextPiece = createPiece()
                        
                        if (currentPiece!!.collides()) {
                            gameOver()
                            break
                        }
                    }
                    lastDropTime = currentTime
                }
                
                invalidate()
                delay(16) // ~60 FPS
            }
        }
    }
    
    fun pause() {
        if (gameRunning) {
            gamePaused = true
            gameJob?.cancel()
        }
    }
    
    fun release() {
        gameJob?.cancel()
        scope.cancel()
        soundPool.release()
    }
    
    private fun createPiece(): Piece {
        val index = (0 until shapes.size).random()
        return Piece(shapes[index], colors[index])
    }
    
    private fun merge() {
        currentPiece?.let { piece ->
            piece.shape.forEachIndexed { dy, row ->
                row.forEachIndexed { dx, value ->
                    if (value == 1) {
                        val boardY = piece.y + dy
                        val boardX = piece.x + dx
                        if (boardY >= 0 && boardY < rows && boardX >= 0 && boardX < cols) {
                            board[boardY][boardX] = piece.color
                        }
                    }
                }
            }
        }
        playSound("land")
    }
    
    private fun clearLines() {
        var linesCleared = 0
        
        for (y in rows - 1 downTo 0) {
            if (board[y].all { it != 0 }) {
                for (yy in y downTo 1) {
                    board[yy] = board[yy - 1].clone()
                }
                board[0] = IntArray(cols)
                linesCleared++
            }
        }
        
        if (linesCleared > 0) {
            playSound("line")
            lines += linesCleared
            score += listOf(0, 100, 300, 500, 800)[linesCleared] * level
            level = lines / 10 + 1
            dropInterval = (1000L - (level - 1) * 100L).coerceAtLeast(100L)
        }
    }
    
    private fun gameOver() {
        gameRunning = false
        gamePaused = false
        playSound("gameover")
        
        post {
            AlertDialog.Builder(context)
                .setTitle("OYUN BİTTİ!")
                .setMessage("Skorunuz: $score\nSeviye: $level\nSatırlar: $lines")
                .setPositiveButton("YENİDEN BAŞLAT") { _, _ ->
                    startGame()
                }
                .setNegativeButton("ÇIKIŞ") { _, _ ->
                    (context as? MainActivity)?.finish()
                }
                .setCancelable(false)
                .show()
        }
    }
    
    inner class Piece(
        var shape: Array<IntArray>,
        val color: Int
    ) {
        var x = cols / 2 - shape[0].size / 2
        var y = 0
        
        fun draw(canvas: Canvas) {
            shape.forEachIndexed { dy, row ->
                row.forEachIndexed { dx, value ->
                    if (value == 1) {
                        drawBlock(canvas, x + dx, y + dy, color)
                    }
                }
            }
        }
        
        fun drawPreview(canvas: Canvas, startX: Float, startY: Float) {
            val previewBlockSize = 25f
            shape.forEachIndexed { dy, row ->
                row.forEachIndexed { dx, value ->
                    if (value == 1) {
                        val paint = Paint().apply {
                            this.color = this@Piece.color
                            style = Paint.Style.FILL
                        }
                        canvas.drawRect(
                            startX + dx * previewBlockSize,
                            startY + dy * previewBlockSize,
                            startX + (dx + 1) * previewBlockSize - 2,
                            startY + (dy + 1) * previewBlockSize - 2,
                            paint
                        )
                    }
                }
            }
        }
        
        fun rotate() {
            val newShape = Array(shape[0].size) { IntArray(shape.size) }
            for (y in shape.indices) {
                for (x in shape[0].indices) {
                    newShape[x][shape.size - 1 - y] = shape[y][x]
                }
            }
            
            val oldShape = shape
            shape = newShape
            
            if (collides()) {
                shape = oldShape
            } else {
                playSound("rotate")
            }
        }
        
        fun move(dir: Int) {
            x += dir
            if (collides()) {
                x -= dir
            } else {
                playSound("move")
            }
        }
        
        fun moveDown(): Boolean {
            y++
            if (collides()) {
                y--
                return false
            }
            return true
        }
        
        fun hardDrop() {
            while (moveDown()) {}
        }
        
        fun collides(): Boolean {
            shape.forEachIndexed { dy, row ->
                row.forEachIndexed { dx, value ->
                    if (value == 1) {
                        val newX = x + dx
                        val newY = y + dy
                        if (newX < 0 || newX >= cols || newY >= rows ||
                            (newY >= 0 && board[newY][newX] != 0)) {
                            return true
                        }
                    }
                }
            }
            return false
        }
    }
}