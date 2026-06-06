package com.example.androiddocumentfilter

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import java.util.ArrayList
import java.util.concurrent.Executors

class ShadowRemovalProcessor {
    private val TAG = "ShadowRemovalProcessor"
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun removeShadow(
        input: Bitmap,
        strength: Double = 0.85,
        onSuccess: (Bitmap) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        if (input.isRecycled) {
            onError(IllegalArgumentException("Input bitmap is recycled"))
            return
        }

        executor.execute {
            try {
                val result = processImprovedShadowRemoval(input, strength)
                mainHandler.post { onSuccess(result) }
            } catch (e: Exception) {
                Log.e(TAG, "Shadow removal failed: ${e.message}", e)
                mainHandler.post { onError(e) }
            }
        }
    }

    private fun processImprovedShadowRemoval(input: Bitmap, strength: Double): Bitmap {
        val src = Mat()
        Utils.bitmapToMat(input, src)
        
        val rgb = Mat()
        Imgproc.cvtColor(src, rgb, Imgproc.COLOR_RGBA2RGB)
        
        val lab = Mat()
        Imgproc.cvtColor(rgb, lab, Imgproc.COLOR_RGB2Lab)
        
        val labChannels = ArrayList<Mat>()
        Core.split(lab, labChannels)
        val originalL = labChannels[0]
        val originalA = labChannels[1]
        val originalB = labChannels[2]
        
        val maxDim = 800.0
        val cols = originalL.cols().toDouble()
        val rows = originalL.rows().toDouble()
        val scale = if (cols > maxDim || rows > maxDim) maxDim / Math.max(cols, rows) else 1.0
        
        val smallL = Mat()
        if (scale < 1.0) {
            Imgproc.resize(originalL, smallL, Size(), scale, scale, Imgproc.INTER_AREA)
        } else {
            originalL.copyTo(smallL)
        }
        
        val diag = Math.sqrt(smallL.cols().toDouble() * smallL.cols() + smallL.rows().toDouble() * smallL.rows())
        var kSize = (diag / 12).toInt() 
        if (kSize % 2 == 0) kSize++
        kSize = kSize.coerceIn(15, 75)
        
        val background = Mat()
        val kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(kSize.toDouble(), kSize.toDouble()))
        Imgproc.dilate(smallL, background, kernel)
        Imgproc.medianBlur(background, background, kSize)
        
        val backgroundFull = Mat()
        Imgproc.resize(background, backgroundFull, originalL.size(), 0.0, 0.0, Imgproc.INTER_CUBIC)
        
        val correctedL = Mat()
        Core.divide(originalL, backgroundFull, correctedL, 255.0)
        
        val clahe = Imgproc.createCLAHE(1.2, Size(8.0, 8.0))
        clahe.apply(correctedL, correctedL)
        
        val resultLab = Mat()
        val correctedChannels = ArrayList<Mat>()
        correctedChannels.add(correctedL)
        correctedChannels.add(originalA)
        correctedChannels.add(originalB)
        Core.merge(correctedChannels, resultLab)
        
        val correctedRgb = Mat()
        Imgproc.cvtColor(resultLab, correctedRgb, Imgproc.COLOR_Lab2RGB)
        
        val finalRgb = Mat()
        Core.addWeighted(correctedRgb, strength, rgb, 1.0 - strength, 0.0, finalRgb)
        
        val finalRgba = Mat()
        Imgproc.cvtColor(finalRgb, finalRgba, Imgproc.COLOR_RGB2RGBA)
        
        val output = Bitmap.createBitmap(input.width, input.height, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(finalRgba, output)
        
        src.release(); rgb.release(); lab.release()
        smallL.release(); background.release(); backgroundFull.release()
        correctedL.release(); resultLab.release(); correctedRgb.release()
        finalRgb.release(); finalRgba.release(); kernel.release()
        for (m in labChannels) m.release()
        // correctedChannels shared Mats with labChannels except correctedL
        // correctedL was released in the loop or is it? No, it's new.
        // Wait, correctedChannels[0] is correctedL.
        // originalA and originalB were in labChannels and are released there.
        // Let's release correctedL specifically to be safe.
        // Actually, just release everything that's not in labChannels but in correctedChannels.
        
        return output
    }
}
