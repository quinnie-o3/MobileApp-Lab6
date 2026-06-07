package com.example.androiddocumentfilter

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgcodecs.Imgcodecs
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.CascadeClassifier
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

class FaceRecognitionProcessor(private val context: Context) {
    private val TAG = "FaceRecognition"
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var faceCascade: CascadeClassifier? = null
    
    private val templateSize = Size(160.0, 160.0)
    private val templateFileName = "registered_face.png"
    private val recognitionThreshold = 80.0 // Ngưỡng khoảng cách L2 (tùy chỉnh sau thực tế)

    init {
        loadCascadeModel()
    }

    private fun loadCascadeModel() {
        try {
            val cascadeDir = context.getDir("cascade", Context.MODE_PRIVATE)
            val cascadeFile = File(cascadeDir, "haarcascade_frontalface_default.xml")
            if (!cascadeFile.exists()) {
                val cascadeId = context.resources.getIdentifier(
                    "haarcascade_frontalface_default",
                    "raw",
                    context.packageName
                )
                if (cascadeId == 0) {
                    Log.e(TAG, "Missing haarcascade_frontalface_default.xml in res/raw")
                    return
                }

                context.resources.openRawResource(cascadeId).use { input ->
                    FileOutputStream(cascadeFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            faceCascade = CascadeClassifier(cascadeFile.absolutePath)
            if (faceCascade?.empty() == true) {
                faceCascade = null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading cascade: ${e.message}")
        }
    }

    fun hasRegisteredFace(): Boolean {
        return File(context.filesDir, templateFileName).exists()
    }

    fun clearRegisteredFace() {
        val file = File(context.filesDir, templateFileName)
        if (file.exists()) file.delete()
    }

    fun registerFace(
        input: Bitmap,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (faceCascade == null) {
            onError("Face model is missing. Add haarcascade_frontalface_default.xml to res/raw.")
            return
        }

        executor.execute {
            try {
                val faceMat = detectAndExtractFace(input)
                if (faceMat == null) {
                    mainHandler.post { onError("No face detected or multiple faces found. Please use a clear selfie.") }
                    return@execute
                }

                // Lưu face template
                val file = File(context.filesDir, templateFileName)
                Imgcodecs.imwrite(file.absolutePath, faceMat)
                faceMat.release()
                
                mainHandler.post { onSuccess() }
            } catch (e: Exception) {
                mainHandler.post { onError("Registration failed: ${e.message}") }
            }
        }
    }

    fun recognizeFace(
        input: Bitmap,
        onResult: (Bitmap, String, Double) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!hasRegisteredFace()) {
            onError("No face registered yet.")
            return
        }
        if (faceCascade == null) {
            onError("Face model is missing. Add haarcascade_frontalface_default.xml to res/raw.")
            return
        }

        executor.execute {
            try {
                val src = Mat()
                Utils.bitmapToMat(input, src)
                
                // Detect faces
                val gray = Mat()
                Imgproc.cvtColor(src, gray, Imgproc.COLOR_RGBA2GRAY)
                Imgproc.equalizeHist(gray, gray)

                val faces = MatOfRect()
                faceCascade?.detectMultiScale(gray, faces, 1.1, 3, 0, Size(50.0, 50.0), Size())
                
                val facesArray = faces.toArray()
                var label = "Unknown"
                var minDistance = Double.MAX_VALUE

                if (facesArray.isNotEmpty()) {
                    // Load template
                    val templateFile = File(context.filesDir, templateFileName)
                    val template = Imgcodecs.imread(templateFile.absolutePath, Imgcodecs.IMREAD_GRAYSCALE)

                    for (rect in facesArray) {
                        // Extract current face
                        val faceROI = gray.submat(rect)
                        val resizedFace = Mat()
                        Imgproc.resize(faceROI, resizedFace, templateSize)
                        Imgproc.equalizeHist(resizedFace, resizedFace)

                        // So sánh bằng L2 Norm (Euclidean Distance)
                        val dist = Core.norm(template, resizedFace, Core.NORM_L2) / (templateSize.width * templateSize.height) * 100
                        
                        val currentLabel = if (dist < recognitionThreshold) "Me" else "Unknown"
                        if (dist < minDistance) {
                            minDistance = dist
                            label = currentLabel
                        }

                        // Vẽ rectangle và label
                        val color = if (currentLabel == "Me") Scalar(0.0, 255.0, 0.0, 255.0) else Scalar(255.0, 0.0, 0.0, 255.0)
                        Imgproc.rectangle(src, rect.tl(), rect.br(), color, 4)
                        Imgproc.putText(src, currentLabel, Point(rect.x.toDouble(), rect.y.toDouble() - 10), 
                            Imgproc.FONT_HERSHEY_SIMPLEX, 1.0, color, 2)
                        
                        faceROI.release()
                        resizedFace.release()
                    }
                    template.release()
                }

                val resultBitmap = Bitmap.createBitmap(input.width, input.height, Bitmap.Config.ARGB_8888)
                Utils.matToBitmap(src, resultBitmap)
                
                src.release()
                gray.release()
                faces.release()

                mainHandler.post { onResult(resultBitmap, label, minDistance) }
            } catch (e: Exception) {
                mainHandler.post { onError("Recognition error: ${e.message}") }
            }
        }
    }

    private fun detectAndExtractFace(input: Bitmap): Mat? {
        val src = Mat()
        Utils.bitmapToMat(input, src)
        val gray = Mat()
        Imgproc.cvtColor(src, gray, Imgproc.COLOR_RGBA2GRAY)
        Imgproc.equalizeHist(gray, gray)

        val faces = MatOfRect()
        faceCascade?.detectMultiScale(gray, faces, 1.1, 5, 0, Size(50.0, 50.0), Size())
        
        val facesArray = faces.toArray()
        if (facesArray.size != 1) {
            src.release(); gray.release(); faces.release()
            return null 
        }

        val rect = facesArray[0]
        val faceROI = gray.submat(rect)
        val faceTemplate = Mat()
        Imgproc.resize(faceROI, faceTemplate, templateSize)
        Imgproc.equalizeHist(faceTemplate, faceTemplate)

        src.release(); gray.release(); faces.release(); faceROI.release()
        return faceTemplate
    }
}
