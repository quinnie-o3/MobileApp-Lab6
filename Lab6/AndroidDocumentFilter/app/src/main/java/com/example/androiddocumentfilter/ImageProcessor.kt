package com.example.androiddocumentfilter

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.CascadeClassifier

object ImageProcessor {

    fun removeShadow(input: Bitmap): Bitmap {
        val src = Mat()
        Utils.bitmapToMat(input, src)

        // Convert to BGR if necessary (OpenCV uses BGR)
        Imgproc.cvtColor(src, src, Imgproc.COLOR_RGBA2RGB)

        val channels = ArrayList<Mat>()
        Core.split(src, channels)

        val resultChannels = ArrayList<Mat>()
        for (channel in channels) {
            val background = Mat()
            // Dilate to capture the background/shadow pattern
            val kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(21.0, 21.0))
            Imgproc.dilate(channel, background, kernel)
            Imgproc.medianBlur(background, background, 21)

            // Result = (channel / background) * 255
            val diff = Mat()
            Core.divide(channel, background, diff, 255.0)
            resultChannels.add(diff)
            
            channel.release()
            background.release()
        }

        val resultMat = Mat()
        Core.merge(resultChannels, resultMat)
        
        // Convert back to RGBA for Bitmap
        Imgproc.cvtColor(resultMat, resultMat, Imgproc.COLOR_RGB2RGBA)

        val output = Bitmap.createBitmap(input.width, input.height, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(resultMat, output)

        // Cleanup
        src.release()
        resultMat.release()
        for (m in resultChannels) m.release()

        return output
    }

    fun detectFaces(input: Bitmap, faceCascade: CascadeClassifier): Bitmap {
        val src = Mat()
        Utils.bitmapToMat(input, src)

        val gray = Mat()
        Imgproc.cvtColor(src, gray, Imgproc.COLOR_RGBA2GRAY)
        Imgproc.equalizeHist(gray, gray)

        val faces = MatOfRect()
        faceCascade.detectMultiScale(
            gray, 
            faces, 
            1.1, 
            3, 
            0, 
            Size(30.0, 30.0), 
            Size()
        )

        val facesArray = faces.toArray()
        for (rect in facesArray) {
            Imgproc.rectangle(
                src, 
                rect.tl(), 
                rect.br(), 
                Scalar(0.0, 255.0, 0.0, 255.0), 
                3
            )
        }

        val output = Bitmap.createBitmap(input.width, input.height, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(src, output)

        // Cleanup
        src.release()
        gray.release()
        faces.release()

        return output
    }
}
